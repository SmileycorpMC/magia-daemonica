package net.smileycorp.magiadaemonica.common;

import net.minecraft.block.Block;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.ai.attributes.AbstractAttributeMap;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityEndermite;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.FoodStats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameType;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.item.ItemExpireEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.Clone;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.ChunkWatchEvent;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.smileycorp.magiadaemonica.common.blocks.RitualBlock;
import net.smileycorp.magiadaemonica.common.capabilities.*;
import net.smileycorp.magiadaemonica.common.damage.DaemonicaDamageSources;
import net.smileycorp.magiadaemonica.common.demons.contracts.BoonRegistry;
import net.smileycorp.magiadaemonica.common.demons.contracts.CursesRegistry;
import net.smileycorp.magiadaemonica.common.invocations.InvocationsRegistry;
import net.smileycorp.magiadaemonica.common.items.DaemonicaItems;
import net.smileycorp.magiadaemonica.common.network.SyncBoonsMessage;
import net.smileycorp.magiadaemonica.common.network.SyncCursesMessage;
import net.smileycorp.magiadaemonica.common.network.SyncSoulMessage;
import net.smileycorp.magiadaemonica.common.potions.DaemonicaPotions;
import net.smileycorp.magiadaemonica.common.potions.PotionSin;
import net.smileycorp.magiadaemonica.common.recipes.PlantHybridizationRegistry;
import net.smileycorp.magiadaemonica.common.rituals.Ritual;
import net.smileycorp.magiadaemonica.common.rituals.Rituals;
import net.smileycorp.magiadaemonica.common.rituals.RitualsRegistry;
import net.smileycorp.magiadaemonica.common.rituals.RitualsServer;
import net.smileycorp.magiadaemonica.common.util.Effect;
import net.smileycorp.magiadaemonica.common.util.FoodStatsPlayer;
import net.smileycorp.magiadaemonica.config.ItemsConfig;

import java.util.Locale;

public class DaemonicaEventHandler {

	@SubscribeEvent
	public void attachEntityCapabilities(AttachCapabilitiesEvent<Entity> event) {
		Entity entity = event.getObject();
		if (entity instanceof EntityItem) event.addCapability(Constants.loc("moon_charging"), new MoonCharging.Provider());
		if (!(entity instanceof EntityPlayer)) return;
		if (!entity.hasCapability(DaemonicaCapabilities.SOUL, null)) event.addCapability(Constants.loc("soul"), new Soul.Provider());
		if (!entity.hasCapability(DaemonicaCapabilities.CONTRACTS, null)) event.addCapability(Constants.loc("contracts"), new Contracts.Provider());
		if (!entity.hasCapability(DaemonicaCapabilities.AFFILIATION, null)) event.addCapability(Constants.loc("affiliation"), new Affiliation.Provider());
		if (!entity.hasCapability(DaemonicaCapabilities.CURSES, null)) event.addCapability(Constants.loc("curses"), new Curses.Provider());
		if (!entity.hasCapability(DaemonicaCapabilities.BOONS, null)) event.addCapability(Constants.loc("boons"), new Boons.Provider());
		if (!entity.hasCapability(DaemonicaCapabilities.COMPONENT_TRACKER, null)) event.addCapability(Constants.loc("component_tracker"), new ComponentTracker.Provider((EntityPlayer) entity));
		if (!entity.hasCapability(DaemonicaCapabilities.EFFECTS, null)) event.addCapability(Constants.loc("effects"), new Effects.Provider());
	}

	@SubscribeEvent
	public void logIn(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.player == null) return;
		if (!(event.player instanceof EntityPlayerMP)) return;
		EntityPlayerMP player = (EntityPlayerMP) event.player;
		SyncSoulMessage.send(player);
		SyncCursesMessage.send(player);
		SyncBoonsMessage.send(player);
	}

	@SubscribeEvent
	public void construct(EntityEvent.EntityConstructing event) {
		if (!(event.getEntity() instanceof EntityPlayerMP)) return;
		AbstractAttributeMap map = ((EntityPlayerMP)event.getEntity()).getAttributeMap();
		IAttributeInstance attributes = map.getAttributeInstance(DaemonicaAttributes.INFERNAL_AFFINITY);
		if (attributes == null) map.registerAttribute(DaemonicaAttributes.INFERNAL_AFFINITY);
	}

	@SubscribeEvent
	public void clone(Clone event) {
		EntityPlayer original = event.getOriginal();
		EntityPlayer player = event.getEntityPlayer();
		if (original.hasCapability(DaemonicaCapabilities.SOUL, null) &&
				player.hasCapability(DaemonicaCapabilities.SOUL, null)) {
			player.getCapability(DaemonicaCapabilities.SOUL, null).setSoul(
					original.getCapability(DaemonicaCapabilities.SOUL, null).getSoul());
			if (player instanceof EntityPlayerMP) SyncSoulMessage.send((EntityPlayerMP) player);
		}
		if (original.hasCapability(DaemonicaCapabilities.CONTRACTS, null) &&
				player.hasCapability(DaemonicaCapabilities.CONTRACTS, null)) {
			player.getCapability(DaemonicaCapabilities.CONTRACTS, null).readFromNBT(
					original.getCapability(DaemonicaCapabilities.CONTRACTS, null).writeToNBT());
		}
		if (original.hasCapability(DaemonicaCapabilities.CURSES, null) &&
				player.hasCapability(DaemonicaCapabilities.CURSES, null)) {
			player.getCapability(DaemonicaCapabilities.CURSES, null).readFromNBT(
					original.getCapability(DaemonicaCapabilities.CURSES, null).writeToNBT());
			if (player instanceof EntityPlayerMP) SyncCursesMessage.send((EntityPlayerMP) player);
		}
		if (original.hasCapability(DaemonicaCapabilities.BOONS, null) &&
				player.hasCapability(DaemonicaCapabilities.BOONS, null)) {
			player.getCapability(DaemonicaCapabilities.BOONS, null).readFromNBT(
					original.getCapability(DaemonicaCapabilities.BOONS, null).writeToNBT());
			if (player instanceof EntityPlayerMP) SyncBoonsMessage.send((EntityPlayerMP) player);
		}
	}

	@SubscribeEvent
	public void respawn(PlayerEvent.PlayerRespawnEvent event) {
		EntityPlayer player = event.player;
		if (!player.hasCapability(DaemonicaCapabilities.SOUL, null)) return;
		if (player.getCapability(DaemonicaCapabilities.SOUL, null).getSoul() > 0) return;
		player.setGameType(GameType.SPECTATOR);
	}

	@SubscribeEvent
	public void startTrackingChunk(ChunkWatchEvent.Watch event) {
		Chunk chunk = event.getChunkInstance();
		if (chunk == null) return;
		World world = chunk.getWorld();
		if (!(world instanceof WorldServer)) return;
		RitualsServer.get((WorldServer) world).syncRituals(chunk);
	}

	@SubscribeEvent
	public void worldTick(TickEvent.WorldTickEvent event) {
		if (event.phase != TickEvent.Phase.START) return;
		Rituals.get(event.world).tick();
	}

	@SubscribeEvent
	public void tick(TickEvent.PlayerTickEvent event) {
		if (event.phase != TickEvent.Phase.START) return;
		EntityPlayer player = event.player;
		if (!(player instanceof EntityPlayerMP)) return;
		if (!player.hasCapability(DaemonicaCapabilities.EFFECTS, null)) return;
		player.getCapability(DaemonicaCapabilities.EFFECTS, null).tick((EntityPlayerMP) player);
	}

	//lowest priority so other events can cancel the event if they need to
	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void death(LivingDeathEvent event) {
		EntityLivingBase entity = event.getEntityLiving();
		if (entity == null) return;
		if (entity.world.isRemote) return;
		if (entity.world.isDaytime()) return;
		if (entity instanceof IMob || entity instanceof EntityPlayer) return;
		if (entity instanceof IEntityOwnable) if (((IEntityOwnable) entity).getOwner() != null) return;
		if (!(event.getSource().getTrueSource() instanceof EntityPlayer)) return;
		Ritual ritual = Rituals.get(entity.world).getRitual(entity.posX, entity.posY, entity.posZ, 2);
		if (ritual == null) return;
		if (!ritual.canPower()) return;
		ritual.addPower((int) (entity.getMaxHealth() * 100));
	}

	@SubscribeEvent
	public void playerChat(ServerChatEvent event) {
		InvocationsRegistry.processInvocation(event.getPlayer(), event.getMessage().toLowerCase(Locale.US));
	}

	@SubscribeEvent
	public void placeBlock(BlockEvent.PlaceEvent event) {
		IBlockState state = event.getPlacedBlock();
		if (!(state.getBlock() instanceof RitualBlock)) return;
		RitualsRegistry.tryPlace(event.getWorld(), event.getPos(), state);
	}

	@SubscribeEvent(priority = EventPriority.LOW)
	public void onDamage(LivingHurtEvent event) {
		DamageSource source = event.getSource();
		EntityLivingBase entity = event.getEntityLiving();
		Entity attacker = source.getImmediateSource();
		if (attacker instanceof EntityArrow) {
			EntityArrow arrow = (EntityArrow) attacker;
			if (arrow.getIsCritical() && source.getTrueSource() instanceof EntityPlayer) {
				int hemorrhage = Boons.getLevel((EntityPlayer) source.getTrueSource(), BoonRegistry.HEMORRHAGE);
				if (hemorrhage > 0) entity.addPotionEffect(new PotionEffect(DaemonicaPotions.BLEED, 60, hemorrhage));
			}
		}
		if (entity instanceof EntityPlayer) {
			ComponentTracker.addDamage((EntityPlayer) entity, event.getAmount());
			EntityPlayer player = (EntityPlayer) entity;
			if (source.isFireDamage() && Boons.has(player, BoonRegistry.FLAREFOOT)) {
				Effect effect = Effects.get(player, BoonRegistry.FLAREFOOT);
				Effects.addEffect((EntityPlayer) entity, BoonRegistry.FLAREFOOT, new Effect(effect == null ? 1 : effect.getLevel() + 1, 20));
			}
		}
		//hemophilia bleeding
		if (source.isDamageAbsolute()) return;
		if (entity instanceof EntityPlayer) {
			int hemophiliac = Curses.getLevel((EntityPlayer) entity, CursesRegistry.HEMOPHILIA);
			if (hemophiliac > 0) entity.addPotionEffect(new PotionEffect(DaemonicaPotions.BLEED, 60, hemophiliac));
		}
		//lorica aculeta damage reflectiom
		if (entity.getItemStackFromSlot(EntityEquipmentSlot.CHEST).getItem() != DaemonicaItems.LORICA_ACULEATA) return;
		float reflected = (float) Math.ceil(event.getAmount() * ItemsConfig.loricaAculetaDamageReflection);
		event.setAmount(event.getAmount() - reflected);
		entity.addPotionEffect(new PotionEffect(DaemonicaPotions.BLEED, ItemsConfig.loricaAculetaBleedTime, 1, false, false));
		if (attacker == null) return;
		attacker.attackEntityFrom(DaemonicaDamageSources.BLEED, reflected);
	}

	@SubscribeEvent
	public void potionRemoved(PotionEvent.PotionRemoveEvent event) {
		EntityLivingBase entity = event.getEntityLiving();
		if (entity instanceof EntityPlayer && Curses.has((EntityPlayer) entity, CursesRegistry.BLASPHEMY)) {
			event.setCanceled(true);
			return;
		}
		if (event.getPotion() == DaemonicaPotions.SIN && PotionSin.REMOVABLE) return;
		if (entity.isPotionActive(DaemonicaPotions.SIN)) event.setCanceled(true);
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void enderTeleport(EnderTeleportEvent event) {
		EntityLivingBase entity = event.getEntityLiving();
		if (!(entity instanceof EntityPlayer)) return;
		if (!Curses.has((EntityPlayer) entity, CursesRegistry.WARPWORMS)) return;
		World world = entity.world;
		EntityEndermite endermite = new EntityEndermite(world);
		endermite.setSpawnedByPlayer(true);
		endermite.setLocationAndAngles(entity.posX, entity.posY, entity.posZ, entity.rotationYaw, entity.rotationPitch);
		world.spawnEntity(endermite);
	}

	@SubscribeEvent
	public void entityJoinWorld(EntityJoinWorldEvent event) {
		Entity entity = event.getEntity();
		if (!(entity instanceof EntityPlayer)) return;
		EntityPlayer player = (EntityPlayer) entity;
		FoodStats foodStats = player.getFoodStats();
		((FoodStatsPlayer)foodStats).setPlayer(player);
	}

	@SubscribeEvent
	public void playerVisibility(net.minecraftforge.event.entity.player.PlayerEvent.Visibility event) {
		EntityPlayer player = event.getEntityPlayer();
		int conspicuous = Curses.getLevel(player, CursesRegistry.CONSPICUOUS);
		if (conspicuous == 0) return;
		event.modifyVisibility(Math.pow(1.1, conspicuous));
	}

	@SubscribeEvent
	public void leftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
		EntityPlayer player = event.getEntityPlayer();
		World world = player.world;
		if (world.isRemote) return;
		if (!player.getHeldItem(event.getHand()).isEmpty()) return;
		int shatterfist = Boons.getLevel(player, BoonRegistry.SHATTERFIST);
		if (shatterfist == 0) return;
		BlockPos pos = event.getPos();
		Vec3d hit = event.getHitVec();
		if (hit == null) hit = new Vec3d(pos.getX() + 0.5f, pos.getY() + 0.5f, pos.getZ() + 0.5f);
		world.createExplosion(null, hit.x, hit.y, hit.z, 1 + shatterfist, true);
		event.setCanceled(true);
	}

	@SubscribeEvent
	public void leftClickEntity(AttackEntityEvent event) {
		EntityPlayer player = event.getEntityPlayer();
		World world = player.world;
		if (world.isRemote) return;
		if (!player.getHeldItemMainhand().isEmpty()) return;
		int shatterfist = Boons.getLevel(player, BoonRegistry.SHATTERFIST);
		if (shatterfist == 0) return;
		Entity target = event.getTarget();
		world.createExplosion(null, target.posX, target.posY + 0.5 * target.height, target.posZ, 1 + shatterfist, true);
		event.setCanceled(true);
	}

	@SubscribeEvent
	public void cropGrow(BlockEvent.CropGrowEvent.Pre event) {
		BlockPos pos = event.getPos();
		IBlockState state = event.getState();
		Block block = state.getBlock();
		if (!(block instanceof BlockCrops)) return;
		int age = ((BlockCrops)block).getAge(state);
		if (age > 0) return;
		World world = event.getWorld();
		for (EnumFacing facing : EnumFacing.HORIZONTALS) {
			PlantHybridizationRegistry.HybridizationRecipe recipe = PlantHybridizationRegistry.getInstance()
					.getRecipe(state, world.getBlockState(pos.offset(facing)));
			if (recipe == null) continue;
			if (!recipe.canGrow(world.rand)) continue;
			world.setBlockState(pos, recipe.getState(age + 1), 2);
			event.setResult(Event.Result.DENY);
		}
	}

	@SubscribeEvent
	public void itemConsume(LivingEntityUseItemEvent.Finish event) {
		EntityLivingBase entity = event.getEntityLiving();
		if (!(entity instanceof EntityPlayer)) return;
		ItemStack stack = event.getItem();
		if (stack.getItemUseAction() != EnumAction.EAT && stack.getItemUseAction() != EnumAction.DRINK) return;
		ComponentTracker.addConsumed((EntityPlayer) entity, stack);
	}

	@SubscribeEvent
	public void itemExpire(ItemExpireEvent event) {
		EntityItem entity = event.getEntityItem();
		if (!entity.hasCapability(DaemonicaCapabilities.MOON_CHARGING, null)) return;
		if (!entity.getCapability(DaemonicaCapabilities.MOON_CHARGING, null).isCharging()) return;
		event.setExtraLife(1200);
		event.setCanceled(true);
	}

}

package net.smileycorp.magiadaemonica.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;
import net.smileycorp.magiadaemonica.common.EnumParticle;
import net.smileycorp.magiadaemonica.common.capabilities.DaemonicaCapabilities;
import net.smileycorp.magiadaemonica.common.capabilities.MoonCharging;
import net.smileycorp.magiadaemonica.common.items.relics.InfernalRelic;
import net.smileycorp.magiadaemonica.common.recipes.MoonChargingRegistry;
import net.smileycorp.magiadaemonica.common.util.MoonPhase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityItem.class)
public abstract class MixinEntityItem extends Entity {

    public MixinEntityItem(World worldIn) {
        super(worldIn);
    }

    @Shadow public abstract ItemStack getItem();

    //moon charging
    @Inject(at = @At("HEAD"), method = "onUpdate")
    public void magiadaemonica$onUpdate(CallbackInfo callback) {
        if (!hasCapability(DaemonicaCapabilities.MOON_CHARGING, null)) return;
        if (world.provider.getDimension() != 0) return;
        MoonCharging capability = getCapability(DaemonicaCapabilities.MOON_CHARGING, null);
        if (world.isRemote) return;
        if (capability.isCharging()) {
            if (!world.isDaytime()) return;
            MoonChargingRegistry.MoonChargingRecipe recipe = MoonChargingRegistry.getInstance().getRecipe(getItem(), capability.getPhase());
            capability.stopCharging();
            if (recipe == null) return;
            world.spawnEntity(new EntityItem(world, posX, posY, posZ, recipe.getResult()));
            setDead();
            return;
        }
        if (ticksExisted % 5 != 0 || world.isDaytime() || world.getTotalWorldTime() % 24000 > 18100) return;
        MoonPhase phase = MoonPhase.get(world);
        if (!MoonChargingRegistry.getInstance().hasRecipe(getItem(), phase)) return;
        capability.startCharging(phase);
    }

    @Inject(at = @At("HEAD"), method = "attackEntityFrom", cancellable = true)
    public void magiadaemonica$attackEntityFrom(DamageSource source, float amount, CallbackInfoReturnable<Boolean> callback) {
        ItemStack stack = getItem();
        if (stack.getItem().getForgeRarity(stack) == InfernalRelic.RARITY) callback.setReturnValue(false);
    }

}

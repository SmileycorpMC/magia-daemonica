package net.smileycorp.magiadaemonica.common.capabilities;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagByte;
import net.minecraft.nbt.NBTTagEnd;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.smileycorp.magiadaemonica.common.util.MoonPhase;

import javax.annotation.Nullable;

public interface MoonCharging {

    void startCharging(MoonPhase phase);

    boolean isCharging();

    void stopCharging();

    MoonPhase getPhase();

    class Impl implements MoonCharging {

        private MoonPhase phase = null;
        
        @Override
        public void startCharging(MoonPhase phase) {
            this.phase = phase;
        }

        @Override
        public boolean isCharging() {
            return phase != null;
        }

        @Override
        public void stopCharging() {
            phase = null;
        }

        @Override
        public MoonPhase getPhase() {
            return phase;
        }

    }

    class Storage implements Capability.IStorage<MoonCharging> {

        @Nullable
        @Override
        public NBTBase writeNBT(Capability<MoonCharging> capability, MoonCharging impl, EnumFacing enumFacing) {
            return impl.isCharging() ? new NBTTagByte((byte) impl.getPhase().ordinal()) : new NBTTagEnd();
        }

        @Override
        public void readNBT(Capability<MoonCharging> capability, MoonCharging impl, EnumFacing enumFacing, NBTBase nbtBase) {
            if (nbtBase instanceof NBTTagByte) impl.startCharging(MoonPhase.get(((NBTTagByte) nbtBase).getByte()));
        }

    }

    class Provider implements ICapabilitySerializable<NBTBase> {

        protected MoonCharging instance = DaemonicaCapabilities.MOON_CHARGING.getDefaultInstance();

        @Override
        public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
            return capability == DaemonicaCapabilities.MOON_CHARGING;
        }

        @Override
        public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
            return capability == DaemonicaCapabilities.MOON_CHARGING ? DaemonicaCapabilities.MOON_CHARGING.cast(instance) : null;
        }

        @Override
        public NBTBase serializeNBT() {
            return DaemonicaCapabilities.MOON_CHARGING.getStorage().writeNBT(DaemonicaCapabilities.MOON_CHARGING, instance, null);
        }

        @Override
        public void deserializeNBT(NBTBase nbt) {
            DaemonicaCapabilities.MOON_CHARGING.getStorage().readNBT(DaemonicaCapabilities.MOON_CHARGING, instance, null, nbt);
        }

    }

}

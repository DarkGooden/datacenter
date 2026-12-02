package com.gitgaming.datacenter.registry;

import com.gitgaming.datacenter.Config;
import com.gitgaming.datacenter.Datacenter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The mod's sounds (files made by tools/gen_sounds.py); silenced by the {@code sounds} option. */
public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, Datacenter.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> NETWORK_ONLINE = sound("network_online");
    public static final DeferredHolder<SoundEvent, SoundEvent> NETWORK_OFFLINE = sound("network_offline");
    public static final DeferredHolder<SoundEvent, SoundEvent> JOB_DONE = sound("job_done");
    public static final DeferredHolder<SoundEvent, SoundEvent> TASK_DONE = sound("task_done");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALARM = sound("alarm");

    private ModSounds() {
    }

    private static DeferredHolder<SoundEvent, SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(Datacenter.MODID, name)));
    }

    /** Plays a network sound at a block for everyone nearby, unless the sounds are turned off. */
    public static void play(Level level, BlockPos pos, DeferredHolder<SoundEvent, SoundEvent> sound, float volume) {
        if (level == null || level.isClientSide || !Config.SOUNDS.get()) return;
        level.playSound(null, pos, sound.get(), SoundSource.BLOCKS, volume, 1.0f);
    }
}

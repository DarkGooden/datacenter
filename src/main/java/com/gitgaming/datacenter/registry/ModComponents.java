package com.gitgaming.datacenter.registry;

import com.gitgaming.datacenter.Datacenter;
import com.gitgaming.datacenter.storage.ArrayMember;
import com.gitgaming.datacenter.storage.DriveContents;
import com.gitgaming.datacenter.storage.ServerParts;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModComponents {
    public static final DeferredRegister<DataComponentType<?>> REGISTER =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, Datacenter.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<DriveContents>> DRIVE_CONTENTS =
            REGISTER.register("drive_contents", () -> DataComponentType.<DriveContents>builder()
                    .persistent(DriveContents.CODEC)
                    .networkSynchronized(DriveContents.STREAM_CODEC)
                    .build());

    /** The fluid a fluid drop stands for. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<net.neoforged.neoforge.fluids.SimpleFluidContent>> FLUID =
            REGISTER.register("fluid", () -> DataComponentType.<net.neoforged.neoforge.fluids.SimpleFluidContent>builder()
                    .persistent(net.neoforged.neoforge.fluids.SimpleFluidContent.CODEC)
                    .networkSynchronized(net.neoforged.neoforge.fluids.SimpleFluidContent.STREAM_CODEC)
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ServerParts>> SERVER_PARTS =
            REGISTER.register("server_parts", () -> DataComponentType.<ServerParts>builder()
                    .persistent(ServerParts.CODEC)
                    .networkSynchronized(ServerParts.STREAM_CODEC)
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ArrayMember>> ARRAY_MEMBER =
            REGISTER.register("array_member", () -> DataComponentType.<ArrayMember>builder()
                    .persistent(ArrayMember.CODEC)
                    .networkSynchronized(ArrayMember.STREAM_CODEC)
                    .build());

    /** Operating system installed on a boot drive. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<com.gitgaming.datacenter.storage.OsRole>> INSTALLED_OS =
            REGISTER.register("installed_os", () -> DataComponentType.<com.gitgaming.datacenter.storage.OsRole>builder()
                    .persistent(com.gitgaming.datacenter.storage.OsRole.CODEC)
                    .networkSynchronized(com.gitgaming.datacenter.storage.OsRole.STREAM_CODEC)
                    .build());

    /** Lithography quality of wafers, dies and chip packages (0-100). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> CHIP_QUALITY =
            REGISTER.register("chip_quality", () -> DataComponentType.<Integer>builder()
                    .persistent(com.mojang.serialization.Codec.intRange(0, 100))
                    .networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.VAR_INT)
                    .build());

    /** Where a customer contract stands (see {@link com.gitgaming.datacenter.billing.ContractState}). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<com.gitgaming.datacenter.billing.ContractState>> CONTRACT =
            REGISTER.register("contract", () -> DataComponentType.<com.gitgaming.datacenter.billing.ContractState>builder()
                    .persistent(com.gitgaming.datacenter.billing.ContractState.CODEC)
                    .networkSynchronized(com.gitgaming.datacenter.billing.ContractState.STREAM_CODEC)
                    .build());

    /** A Processing Pattern's inputs and outputs. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<com.gitgaming.datacenter.crafting.Pattern>> PATTERN =
            REGISTER.register("pattern", () -> DataComponentType.<com.gitgaming.datacenter.crafting.Pattern>builder()
                    .persistent(com.gitgaming.datacenter.crafting.Pattern.CODEC)
                    .networkSynchronized(com.gitgaming.datacenter.crafting.Pattern.STREAM_CODEC)
                    .build());

    /** A wallet's owner and DataCoin balance. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<com.gitgaming.datacenter.crypto.Wallet>> WALLET =
            REGISTER.register("wallet", () -> DataComponentType.<com.gitgaming.datacenter.crypto.Wallet>builder()
                    .persistent(com.gitgaming.datacenter.crypto.Wallet.CODEC)
                    .networkSynchronized(com.gitgaming.datacenter.crypto.Wallet.STREAM_CODEC)
                    .build());

    private ModComponents() {}
}

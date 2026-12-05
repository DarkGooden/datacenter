package com.gitgaming.datacenter.registry;

import com.gitgaming.datacenter.Datacenter;
import com.gitgaming.datacenter.menu.IoBusMenu;
import com.gitgaming.datacenter.menu.RackMenu;
import com.gitgaming.datacenter.menu.ServerMenu;
import com.gitgaming.datacenter.menu.StorageArrayMenu;
import com.gitgaming.datacenter.menu.TapeLibraryMenu;
import com.gitgaming.datacenter.menu.TerminalMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, Datacenter.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<TerminalMenu>> TERMINAL =
            MENUS.register("terminal", () -> IMenuTypeExtension.create(TerminalMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<RackMenu>> RACK =
            MENUS.register("server_rack", () -> IMenuTypeExtension.create(RackMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<ServerMenu>> SERVER =
            MENUS.register("server", () -> IMenuTypeExtension.create(ServerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<IoBusMenu>> IO_BUS =
            MENUS.register("io_bus", () -> IMenuTypeExtension.create(IoBusMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<TapeLibraryMenu>> TAPE_LIBRARY =
            MENUS.register("tape_library", () -> IMenuTypeExtension.create(TapeLibraryMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<StorageArrayMenu>> STORAGE_ARRAY =
            MENUS.register("storage_array", () -> IMenuTypeExtension.create(StorageArrayMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<com.gitgaming.datacenter.machine.MachineMenu>> MACHINE =
            MENUS.register("machine", () -> IMenuTypeExtension.create(com.gitgaming.datacenter.machine.MachineMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<com.gitgaming.datacenter.power.PowerMenu>> POWER =
            MENUS.register("power", () -> IMenuTypeExtension.create(com.gitgaming.datacenter.power.PowerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<com.gitgaming.datacenter.san.SanMenu>> SAN =
            MENUS.register("san_console", () -> IMenuTypeExtension.create(com.gitgaming.datacenter.san.SanMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<com.gitgaming.datacenter.menu.PatternMenu>> PATTERN =
            MENUS.register("processing_pattern", () -> IMenuTypeExtension.create(com.gitgaming.datacenter.menu.PatternMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<com.gitgaming.datacenter.crypto.CryptoMenu>> CRYPTO =
            MENUS.register("crypto_console", () -> IMenuTypeExtension.create(com.gitgaming.datacenter.crypto.CryptoMenu::new));

    private ModMenus() {}
}

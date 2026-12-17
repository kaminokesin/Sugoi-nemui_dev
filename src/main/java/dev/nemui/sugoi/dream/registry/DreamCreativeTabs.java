package dev.nemui.sugoi.dream.registry;

import dev.nemui.sugoi.sugoinemui;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 【夢用】クリエイティブタブのレジスタ。表示名は lang の "itemGroup.sugoinemui.タブID" に書く。
 */
public final class DreamCreativeTabs {
    private DreamCreativeTabs() {
    }

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, sugoinemui.MODID);

    // =====================================================================
    //  === タブ一覧(ここに足す) ===
    // =====================================================================

    // 例:
    // public static final DeferredHolder<CreativeModeTab, CreativeModeTab> DREAM_TAB =
    //         CREATIVE_TABS.register("dream_tab", () -> CreativeModeTab.builder()
    //                 .title(Component.translatable("itemGroup.sugoinemui.dream_tab"))
    //                 .icon(() -> new ItemStack(DreamItems.DREAM_SHARD.get()))
    //                 .displayItems((params, output) -> output.accept(DreamItems.DREAM_SHARD))
    //                 .build());

    public static void register(IEventBus modEventBus) {
        CREATIVE_TABS.register(modEventBus);
    }
}

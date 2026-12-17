package dev.nemui.sugoi.registry;

import dev.nemui.sugoi.sugoinemui;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 【汎用】クリエイティブタブのレジスタ。夢専用のタブは DreamCreativeTabs に書く。
 * タブの表示名は lang(assets/sugoinemui/lang/ja_jp.json など)の "itemGroup.sugoinemui.タブID" に書く。
 */
public final class ModCreativeTabs {
    private ModCreativeTabs() {
    }

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, sugoinemui.MODID);

    // =====================================================================
    //  === タブ一覧(ここに足す) ===
    // =====================================================================

    // 例:
    // public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN_TAB =
    //         CREATIVE_TABS.register("main_tab", () -> CreativeModeTab.builder()
    //                 .title(Component.translatable("itemGroup.sugoinemui.main_tab"))
    //                 .icon(() -> new ItemStack(ModItems.SAMPLE_ITEM.get()))
    //                 .displayItems((params, output) -> {
    //                     output.accept(ModItems.SAMPLE_ITEM);
    //                     output.accept(ModBlocks.SAMPLE_BLOCK);
    //                 }).build());

    public static void register(IEventBus modEventBus) {
        CREATIVE_TABS.register(modEventBus);
    }
}

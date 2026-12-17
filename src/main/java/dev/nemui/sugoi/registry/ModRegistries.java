package dev.nemui.sugoi.registry;

import dev.nemui.sugoi.block.ModBlocks;
import dev.nemui.sugoi.item.ModItems;
import net.neoforged.bus.api.IEventBus;

/**
 * 【汎用】レジスタ群をまとめてイベントバスへ登録する窓口。メインModクラスから1回だけ呼ばれる。
 * <p>
 * 新しい種類のレジスタ(例: サウンド、BlockEntityType)を足したときだけ、ここに1行足す。
 * 夢専用の登録は {@code DreamRegistries#register} が別に担当する。
 */
public final class ModRegistries {
    private ModRegistries() {}

    public static void register(IEventBus modEventBus) {
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
    }
}

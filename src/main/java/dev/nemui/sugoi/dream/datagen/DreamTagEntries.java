package dev.nemui.sugoi.dream.datagen;

import dev.nemui.sugoi.base.TagCollector;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/**
 * 【夢用】タグの内容を書く場所。汎用側(ModTagEntries)と同じタグプロバイダーに合流して出力される。
 */
public final class DreamTagEntries {
    private DreamTagEntries() {}

    public static void addBlockTags(TagCollector<Block> tags) {
        // 例: tags.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(DreamBlocks.DREAM_STONE.get());
    }

    public static void addItemTags(TagCollector<Item> tags) {
        // 例: tags.tag(ItemTags.BEACON_PAYMENT_ITEMS).add(DreamItems.DREAM_SHARD.get());
    }
}

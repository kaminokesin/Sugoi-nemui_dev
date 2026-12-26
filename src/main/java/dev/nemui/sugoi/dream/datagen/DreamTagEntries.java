package dev.nemui.sugoi.dream.datagen;

import dev.nemui.sugoi.base.TagCollector;
import dev.nemui.sugoi.dream.block.DreamBlocks;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/**
 * 【夢用】タグの内容を書く場所。汎用側(ModTagEntries)と同じタグプロバイダーに合流して出力される。
 */
public final class DreamTagEntries {
    private DreamTagEntries() {
    }

    public static void addBlockTags(TagCollector<Block> tags) {
        // 例: tags.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(DreamBlocks.DREAM_STONE.get());
        tags.tag(BlockTags.STAIRS)
                .add(DreamBlocks.DREAM_MUSHROOM_STAIRS.get());
        tags.tag(BlockTags.SLABS)
                .add(DreamBlocks.DREAM_MUSHROOM_SLAB.get());
        tags.tag(BlockTags.MINEABLE_WITH_AXE)
                .add(DreamBlocks.DREAM_MUSHROOM_BLOCK.get())
                .add(DreamBlocks.DREAM_MUSHROOM_STAIRS.get())
                .add(DreamBlocks.DREAM_MUSHROOM_SLAB.get())
                .add(DreamBlocks.DREAM_MUSHROOM_STEM.get());
    }

    public static void addItemTags(TagCollector<Item> tags) {
        // 例: tags.tag(ItemTags.BEACON_PAYMENT_ITEMS).add(DreamItems.DREAM_SHARD.get());
    }
}

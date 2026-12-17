package dev.nemui.sugoi.datagen;

import dev.nemui.sugoi.base.TagCollector;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/**
 * 【汎用】タグの内容を書く場所。夢用は {@code DreamTagEntries} に書く(ファイルを分けて衝突を防ぐ)。
 */
public final class ModTagEntries {
    private ModTagEntries() {}

    public static void addBlockTags(TagCollector<Block> tags) {
        // 例: tags.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.SAMPLE_BLOCK.get());
        //     tags.tag(BlockTags.NEEDS_IRON_TOOL).add(ModBlocks.SAMPLE_BLOCK.get());
    }

    public static void addItemTags(TagCollector<Item> tags) {
        // 例: tags.tag(ItemTags.TRIMMABLE_ARMOR).add(ModItems.SAMPLE_ARMOR.get());
    }
}

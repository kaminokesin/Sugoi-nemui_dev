package dev.nemui.sugoi.dream.datagen;

import dev.nemui.sugoi.base.BaseModBlockLootTableProvider;
import dev.nemui.sugoi.dream.block.DreamBlocks;
import net.minecraft.core.HolderLookup;

/**
 * 【夢用】ブロックのドロップ定義。対象は DreamBlocks に登録されたブロックだけ。
 */
public class DreamBlockLootTableProvider extends BaseModBlockLootTableProvider {

    public DreamBlockLootTableProvider(HolderLookup.Provider registries) {
        super(registries, DreamBlocks.BLOCKS);
    }

    @Override
    protected void generate() {
        // 例: dropSelf(DreamBlocks.DREAM_STONE.get());
        dropSelf(DreamBlocks.DREAM_MUSHROOM_BLOCK.get());
        dropSelf(DreamBlocks.DREAM_MUSHROOM_STAIRS.get());
        add(DreamBlocks.DREAM_MUSHROOM_SLAB.get(), block -> createSlabItemTable(block));
        add(DreamBlocks.DREAM_MUSHROOM_STEM.get(),
                block -> createDoorTable(DreamBlocks.DREAM_MUSHROOM_STEM.get()));
        dropSelf(DreamBlocks.DREAM_MUSHROOM.get());
    }
}

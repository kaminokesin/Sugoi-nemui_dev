package dev.nemui.sugoi.datagen;

import dev.nemui.sugoi.base.BaseModBlockStateProvider;
import dev.nemui.sugoi.sugoinemui;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * 【汎用】ブロックの見た目。ブロックを足したら registerStatesAndModels() に1行足す。
 */
public class ModBlockStateProvider extends BaseModBlockStateProvider {

    public ModBlockStateProvider(PackOutput output, ExistingFileHelper helper) {
        super(output, sugoinemui.MODID, "general", helper);
    }

    @Override
    protected void registerStatesAndModels() {
        // 例: cubeAllWithItem(ModBlocks.SAMPLE_BLOCK);   // textures/block/sample_block.png を6面に貼る
    }
}

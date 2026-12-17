package dev.nemui.sugoi.dream.datagen;

import dev.nemui.sugoi.base.BaseModBlockStateProvider;
import dev.nemui.sugoi.sugoinemui;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * 【夢用】ブロックの見た目。夢用ブロックを足したら registerStatesAndModels() に1行足す。
 */
public class DreamBlockStateProvider extends BaseModBlockStateProvider {

    public DreamBlockStateProvider(PackOutput output, ExistingFileHelper helper) {
        super(output, sugoinemui.MODID, "dream", helper);
    }

    @Override
    protected void registerStatesAndModels() {
        // 例: cubeAllWithItem(DreamBlocks.DREAM_STONE);
    }
}

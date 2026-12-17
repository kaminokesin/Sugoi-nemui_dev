package dev.nemui.sugoi.dream.datagen;

import dev.nemui.sugoi.base.BaseModItemModelProvider;
import dev.nemui.sugoi.sugoinemui;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * 【夢用】アイテムの見た目。夢用アイテムを足したら registerModels() に1行足す。
 */
public class DreamItemModelProvider extends BaseModItemModelProvider {

    public DreamItemModelProvider(PackOutput output, ExistingFileHelper helper) {
        super(output, sugoinemui.MODID, "dream", helper);
    }

    @Override
    protected void registerModels() {
        // 例: simpleItem(DreamItems.DREAM_SHARD);
    }
}

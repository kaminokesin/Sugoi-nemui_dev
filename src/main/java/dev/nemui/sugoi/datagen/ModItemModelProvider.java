package dev.nemui.sugoi.datagen;

import dev.nemui.sugoi.base.BaseModItemModelProvider;
import dev.nemui.sugoi.sugoinemui;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * 【汎用】アイテムの見た目。アイテムを足したら registerModels() に1行足す。
 */
public class ModItemModelProvider extends BaseModItemModelProvider {

    public ModItemModelProvider(PackOutput output, ExistingFileHelper helper) {
        super(output, sugoinemui.MODID, "general", helper);
    }

    @Override
    protected void registerModels() {
        // 例: simpleItem(ModItems.SAMPLE_ITEM);      // textures/item/sample_item.png
        //     handheldItem(ModItems.SAMPLE_TOOL);    // ツール型
    }
}

package dev.nemui.sugoi.datagen;

import dev.nemui.sugoi.base.BaseModBlockLootTableProvider;
import dev.nemui.sugoi.block.ModBlocks;
import net.minecraft.core.HolderLookup;

/**
 * 【汎用】ブロックのドロップ定義(ModLootTableProvider から呼ばれるサブプロバイダー)。対象は ModBlocks に登録されたブロックだけ。
 * ブロックを足したら、generate() に1行足す(足し忘れると runData が検証エラーで教えてくれる)。
 */
public class ModBlockLootTableProvider extends BaseModBlockLootTableProvider {

    public ModBlockLootTableProvider(HolderLookup.Provider registries) {
        super(registries, ModBlocks.BLOCKS);
    }

    @Override
    protected void generate() {
        // 例: dropSelf(ModBlocks.SAMPLE_BLOCK.get());                  // 自分自身をドロップ
        //     add(ModBlocks.SAMPLE_ORE.get(), block -> createOreDrop(block, ModItems.SAMPLE_ITEM.get())); // 鉱石系
        //     noLootTable(ModBlocks.SAMPLE_TECHNICAL.get());           // ルートテーブル不要
    }
}

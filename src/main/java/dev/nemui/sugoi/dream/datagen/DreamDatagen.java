package dev.nemui.sugoi.dream.datagen;

import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

/**
 * 【夢用】のプロバイダーを GatherDataEvent に登録する(DataGenerators から呼ばれる)。
 * <p>
 * 夢用ブロック・アイテムの担当者は、このパッケージ(dream.datagen)のファイルだけを編集すればよい。
 * ルートテーブル・レシピ・タグ・データマップは汎用側と共有のプロバイダーなので、ここでは登録せず、
 * {@link DreamBlockLootTableProvider}(ドロップ)/ {@link DreamRecipeEntries} / {@link DreamTagEntries} /
 * {@link DreamDataMapEntries} に内容だけを書く(共有の理由は ModDatagen を参照)。
 */
public final class DreamDatagen {
    private DreamDatagen() {}

    public static void register(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        ExistingFileHelper helper = event.getExistingFileHelper();

        // ---- クライアントデータ ----
        generator.addProvider(event.includeClient(), new DreamBlockStateProvider(output, helper));
        generator.addProvider(event.includeClient(), new DreamItemModelProvider(output, helper));
    }
}

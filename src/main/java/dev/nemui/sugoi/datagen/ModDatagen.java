package dev.nemui.sugoi.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.concurrent.CompletableFuture;

/**
 * 【汎用 + 共有】のプロバイダーを GatherDataEvent に登録する。
 * <p>
 * <b>includeServer / includeClient の区別</b>
 * <ul>
 *   <li>サーバーデータ(data/): ルートテーブル・タグ・レシピ・データマップ → {@code event.includeServer()}</li>
 *   <li>クライアントデータ(assets/): blockstate・モデル → {@code event.includeClient()}</li>
 * </ul>
 * <b>ルートテーブル・レシピ・タグ・データマップは、汎用と夢で1つのプロバイダーを共有する</b>。
 * <ul>
 *   <li>タグ・データマップ: 同じタグ(例: mineable/pickaxe)や同じデータマップ(炉の燃料)は1つのファイルに
 *       書き出されるため、プロバイダーを分けると片方がもう片方を上書きしてしまう。</li>
 *   <li>ルートテーブル・レシピ: プロバイダーの getName() が final で名前を変えられず、同名のプロバイダーは
 *       2つ登録できない(重複するとエラーになる)。</li>
 * </ul>
 * 内容は {@link ModTagEntries} / {@code DreamTagEntries} / {@link ModRecipeEntries} /
 * {@code DreamRecipeEntries} など、担当領域ごとのファイルに書く。
 * (blockstate・アイテムモデルは名前を変えられるので、領域ごとに別プロバイダーにしている。)
 */
public final class ModDatagen {
    private ModDatagen() {}

    public static void register(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        ExistingFileHelper helper = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> lookup = event.getLookupProvider();

        // ---- サーバーデータ ----
        generator.addProvider(event.includeServer(), new ModLootTableProvider(output, lookup));
        generator.addProvider(event.includeServer(), new ModRecipeProvider(output, lookup));

        // タグ: ブロックタグ → アイテムタグの順(アイテムタグはブロックタグの内容を受け取る)
        ModBlockTagProvider blockTags = generator.addProvider(event.includeServer(),
                new ModBlockTagProvider(output, lookup, helper));
        generator.addProvider(event.includeServer(),
                new ModItemTagProvider(output, lookup, blockTags.contentsGetter(), helper));

        generator.addProvider(event.includeServer(), new ModDataMapProvider(output, lookup));

        // ---- クライアントデータ ----
        generator.addProvider(event.includeClient(), new ModBlockStateProvider(output, helper));
        generator.addProvider(event.includeClient(), new ModItemModelProvider(output, helper));
    }
}

package dev.nemui.sugoi.base;

import dev.nemui.sugoi.sugoinemui;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.world.level.ItemLike;

import java.util.concurrent.CompletableFuture;

/**
 * レシピ生成の共通基底。汎用・夢で共有する<b>1つのプロバイダー</b>({@code ModRecipeProvider})がこれを継承する。
 * <p>
 * RecipeProvider の getName() は final で、名前を変えられない。同名のプロバイダーは2つ登録できないため、
 * レシピは汎用と夢で1つのプロバイダーを共有し、内容を領域別の Entries クラス
 * (ModRecipeEntries / DreamRecipeEntries)に書き分けている。
 * Entries クラスからこのクラスのヘルパー(下の public メソッド)を呼べる。
 */
public abstract class BaseModRecipeProvider extends RecipeProvider {

    protected BaseModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    /**
     * 同じ素材4個を2x2に並べて1個にまとめるレシピ(圧縮系)。
     * レシピIDは「結果アイテム_from_素材」になるので、同じ結果の別レシピと衝突しにくい。
     */
    public void compact2x2(RecipeOutput output, ItemLike result, ItemLike material) {
        String name = BuiltInRegistries.ITEM.getKey(result.asItem()).getPath()
                + "_from_" + BuiltInRegistries.ITEM.getKey(material.asItem()).getPath();
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, result)
                .pattern("##")
                .pattern("##")
                .define('#', material)
                .unlockedBy(getHasName(material), has(material))
                .save(output, sugoinemui.id(name));
    }

    /**
     * 同じ素材9個を3x3に並べて1個にまとめるレシピ(圧縮系)。
     * レシピIDは「結果アイテム_from_素材」になるので、同じ結果の別レシピと衝突しにくい。
     */
    public void compact3x3(RecipeOutput output, ItemLike result, ItemLike material) {
        String name = BuiltInRegistries.ITEM.getKey(result.asItem()).getPath()
                + "_from_" + BuiltInRegistries.ITEM.getKey(material.asItem()).getPath();
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, result)
                .pattern("###")
                .pattern("###")
                .pattern("###")
                .define('#', material)
                .unlockedBy(getHasName(material), has(material))
                .save(output, sugoinemui.id(name));
    }
}

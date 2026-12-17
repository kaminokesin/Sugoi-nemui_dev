package dev.nemui.sugoi.datagen;

import dev.nemui.sugoi.base.BaseModRecipeProvider;
import net.minecraft.data.recipes.RecipeOutput;

/**
 * 【汎用】レシピの内容を書く場所。夢用は {@code DreamRecipeEntries}。
 * レシピIDは夢側のレシピとも重ならないようにする(同じ結果アイテムのレシピは名前を工夫する)。
 */
public final class ModRecipeEntries {
    private ModRecipeEntries() {}

    public static void add(BaseModRecipeProvider recipes, RecipeOutput output) {
        // 例: recipes.compact2x2(output, ModBlocks.SAMPLE_BLOCK, ModItems.SAMPLE_ITEM);
        // 独自の書き方をしたい場合は、ここで ShapedRecipeBuilder / ShapelessRecipeBuilder を直接使ってよい
    }
}

package dev.nemui.sugoi.dream.datagen;

import dev.nemui.sugoi.base.BaseModRecipeProvider;
import net.minecraft.data.recipes.RecipeOutput;

/**
 * 【夢用】レシピの内容を書く場所。汎用側(ModRecipeEntries)と同じレシピプロバイダーに合流して出力される。
 * レシピIDは汎用側のレシピとも重ならないようにする。
 */
public final class DreamRecipeEntries {
    private DreamRecipeEntries() {}

    public static void add(BaseModRecipeProvider recipes, RecipeOutput output) {
        // 例: recipes.compact2x2(output, DreamBlocks.DREAM_STONE, DreamItems.DREAM_SHARD);
    }
}

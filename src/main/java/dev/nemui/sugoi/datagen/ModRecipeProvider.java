package dev.nemui.sugoi.datagen;

import dev.nemui.sugoi.base.BaseModRecipeProvider;
import dev.nemui.sugoi.dream.datagen.DreamRecipeEntries;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;

import java.util.concurrent.CompletableFuture;

/**
 * レシピの生成(汎用 + 夢の共有プロバイダー)。編集不要。
 * 内容は {@link ModRecipeEntries}(汎用)と {@link DreamRecipeEntries}(夢)に、担当者が書く。
 */
public class ModRecipeProvider extends BaseModRecipeProvider {

    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        ModRecipeEntries.add(this, output);
        DreamRecipeEntries.add(this, output);
    }
}

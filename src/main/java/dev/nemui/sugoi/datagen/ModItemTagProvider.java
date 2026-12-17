package dev.nemui.sugoi.datagen;

import dev.nemui.sugoi.base.TagCollector;
import dev.nemui.sugoi.dream.datagen.DreamTagEntries;
import dev.nemui.sugoi.sugoinemui;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

/**
 * アイテムタグの生成(汎用 + 夢の共有プロバイダー)。
 * <p>
 * blockTags には ModBlockTagProvider#contentsGetter() を渡す(ModDatagen で接続済み)。
 * これにより、{@code copy(ブロックタグ, アイテムタグ)} でブロックタグの内容をアイテムタグへ複製できる。
 */
public class ModItemTagProvider extends ItemTagsProvider {

    public ModItemTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
                              CompletableFuture<TagsProvider.TagLookup<Block>> blockTags,
                              @Nullable ExistingFileHelper helper) {
        super(output, lookupProvider, blockTags, sugoinemui.MODID, helper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        TagCollector<Item> tags = this::tag;
        ModTagEntries.addItemTags(tags);
        DreamTagEntries.addItemTags(tags);
    }
}

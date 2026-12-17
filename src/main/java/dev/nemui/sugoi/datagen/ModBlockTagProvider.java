package dev.nemui.sugoi.datagen;

import dev.nemui.sugoi.base.TagCollector;
import dev.nemui.sugoi.dream.datagen.DreamTagEntries;
import dev.nemui.sugoi.sugoinemui;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

/**
 * ブロックタグの生成(汎用 + 夢の共有プロバイダー)。
 * <p>
 * このクラス自体は編集不要。中身は {@link ModTagEntries#addBlockTags}(汎用)と
 * {@link DreamTagEntries#addBlockTags}(夢)に、それぞれ担当者が書く。
 */
public class ModBlockTagProvider extends BlockTagsProvider {

    public ModBlockTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
                               @Nullable ExistingFileHelper helper) {
        super(output, lookupProvider, sugoinemui.MODID, helper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        TagCollector<Block> tags = this::tag;
        ModTagEntries.addBlockTags(tags);
        DreamTagEntries.addBlockTags(tags);
    }
}

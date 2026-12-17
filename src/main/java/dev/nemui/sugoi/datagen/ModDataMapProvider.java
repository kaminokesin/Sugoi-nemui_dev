package dev.nemui.sugoi.datagen;

import dev.nemui.sugoi.base.BaseModDataMapProvider;
import dev.nemui.sugoi.dream.datagen.DreamDataMapEntries;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;

import java.util.concurrent.CompletableFuture;

/**
 * データマップ(炉の燃料・コンポスト率など)の生成(汎用 + 夢の共有プロバイダー)。
 * 内容は {@link ModDataMapEntries}(汎用)と {@code DreamDataMapEntries}(夢)に書く。
 */
public class ModDataMapProvider extends BaseModDataMapProvider {

    public ModDataMapProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider);
    }

    @Override
    protected void gather() {
        ModDataMapEntries.add(this);
        DreamDataMapEntries.add(this);
    }
}

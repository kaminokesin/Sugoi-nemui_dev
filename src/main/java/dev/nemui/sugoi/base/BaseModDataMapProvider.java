package dev.nemui.sugoi.base;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.registries.datamaps.DataMapType;

import java.util.concurrent.CompletableFuture;

/**
 * データマップ(炉の燃料・コンポスト率など)生成の共通基底。
 * <p>
 * 本来 protected の {@code builder(...)} を、汎用側・夢側の「Entries クラス」から呼べるよう公開している。
 */
public abstract class BaseModDataMapProvider extends DataMapProvider {
    protected BaseModDataMapProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider);
    }

    /** データマップの書き込み口。例: {@code provider.dataMap(NeoForgeDataMaps.FURNACE_FUELS).add(id, new FurnaceFuel(200), false);} */
    public <T, R> DataMapProvider.Builder<T, R> dataMap(DataMapType<R, T> type) {
        return builder(type);
    }
}

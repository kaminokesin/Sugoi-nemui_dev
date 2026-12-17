package dev.nemui.sugoi.dream.datagen;

import dev.nemui.sugoi.base.BaseModDataMapProvider;

/** 【夢用】データマップの内容を書く場所。汎用側(ModDataMapEntries)と同じプロバイダーに合流して出力される。 */
public final class DreamDataMapEntries {
    private DreamDataMapEntries() {}

    public static void add(BaseModDataMapProvider provider) {
        // 例(炉の燃料):
        // provider.dataMap(NeoForgeDataMaps.FURNACE_FUELS)
        //         .add(DreamItems.DREAM_SHARD.getId(), new FurnaceFuel(1600), false);
    }
}

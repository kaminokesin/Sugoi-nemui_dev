package dev.nemui.sugoi.datagen;

import dev.nemui.sugoi.base.BaseModDataMapProvider;

/** 【汎用】データマップの内容を書く場所。夢用は {@code DreamDataMapEntries}。 */
public final class ModDataMapEntries {
    private ModDataMapEntries() {}

    public static void add(BaseModDataMapProvider provider) {
        // 例(炉の燃料。200 = 10秒分):
        // provider.dataMap(NeoForgeDataMaps.FURNACE_FUELS)
        //         .add(ModItems.SAMPLE_ITEM.getId(), new FurnaceFuel(200), false);
    }
}

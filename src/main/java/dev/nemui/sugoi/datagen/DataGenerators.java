package dev.nemui.sugoi.datagen;

import dev.nemui.sugoi.dream.datagen.DreamDatagen;
import dev.nemui.sugoi.sugoinemui;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

/**
 * Datagen(runData)のエントリーポイント。{@code ./gradlew runData} 実行時に GatherDataEvent が届く。
 * <p>
 * ここは<b>ほぼ編集不要</b>。汎用側は {@link ModDatagen}、夢側は {@link DreamDatagen} が
 * それぞれ自分のプロバイダーを登録するので、担当者は自分の側のクラスだけを編集する。
 */
@EventBusSubscriber(modid = sugoinemui.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class DataGenerators {
    private DataGenerators() {
    }

    @SubscribeEvent
    public static void onGatherData(GatherDataEvent event) {
        ModDatagen.register(event);     // 汎用 + 共有ファイル(タグ・データマップ)
        DreamDatagen.register(event);   // 夢用
    }
}

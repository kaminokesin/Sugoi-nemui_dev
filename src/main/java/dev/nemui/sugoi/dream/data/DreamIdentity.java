package dev.nemui.sugoi.dream.data;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * 「どの夢ディメンションか」を決める同一性ルール。
 * <p>
 * <b>同一性を決めるのは 地形タイプ・カオス値・特殊値・タグ・追加の数値ステータス(stats) だけ。</b>
 * sky などの {@link dev.nemui.sugoi.dream.status.DreamStatus}、eventKeys、extras、seed は含めない。
 * そのため、sky がランダムに変わっても、ベースの条件が同じなら必ず同じ夢ディメンションに行き着く。
 * <p>
 * ベッド側が「ベッドごとに固有の夢」を作りたい場合は、このメソッドを使わず自前のUUIDを
 * DreamDimensionManager に渡せばよい。「同じ条件なら同じ夢」にしたい場合は {@link #idOf} を使う。
 * ★ 同一性の条件を増やしたいときは {@link #key} に足す(既存の夢とは別IDになる点に注意)。
 */
public final class DreamIdentity {
    private DreamIdentity() {
    }

    /**
     * 同一性を表す文字列キー。
     */
    public static String key(DreamData data) {
        String key = data.terrainType() + "|" + data.chaosLevel() + "|" + data.specialLevel()
                + "|" + String.join(",", data.tags()); // tags は DreamData 側で整列済み
        if (!data.stats().isEmpty()) {
            // 追加の数値ステータス(unstable など)。キー順に整列済み。デフォルト値の項目は保存されない仕様なので、
            // 「未指定」と「デフォルト値を明示」は同じ夢になる。空なら従来と同じキーのまま(既存の夢IDが変わらない)
            StringBuilder sb = new StringBuilder("|");
            data.stats().forEach((k, v) -> sb.append(k).append('=').append(v).append(','));
            key += sb;
        }
        return key;
    }

    /**
     * 同一性キーから決定的に作った夢ID。同じ条件なら常に同じUUID。
     */
    public static UUID idOf(DreamData data) {
        return UUID.nameUUIDFromBytes(("sugoinemui:dream:" + key(data)).getBytes(StandardCharsets.UTF_8));
    }
}

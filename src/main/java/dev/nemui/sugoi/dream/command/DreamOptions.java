package dev.nemui.sugoi.dream.command;

import dev.nemui.sugoi.dream.data.DreamData;
import dev.nemui.sugoi.dream.status.DreamStatus;
import dev.nemui.sugoi.dream.status.DreamStatusParser;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.BiFunction;
import java.util.regex.Pattern;

/**
 * test_dream コマンドの {…}(オプションブロック)を読み取る場所。
 * <p>
 * ★★★ 新しい「数値ステータス」を足すときに編集する場所はここだけ ★★★
 * (下の static ブロックに <b>1行</b> 足す。コマンドの構文・補完・同一性・保存は自動で対応する)
 *
 * <h3>{…} の中身の振り分け</h3>
 * <ul>
 *   <li><b>数値ステータス</b>(このクラスに登録されたキー: chaos, special …):
 *       {@link DreamData} に入る。<b>夢の同一性に含まれる</b>(値が違えば別の夢)。
 *       省略するとデフォルト値になる。</li>
 *   <li><b>それ以外のキー</b>(sky など):
 *       {@link DreamStatus} に入る。<b>同一性に含まれない</b>(同じ夢のまま入れ替わる)。
 *       DreamStatusKeys に定義があれば型チェックされ、未知のキーも捨てずに保持される。</li>
 * </ul>
 * キーの順序・一部の省略は自由。日本語の別名(カオス、特殊など)も使える(SNBTでは "…" で囲む)。
 */
public final class DreamOptions {
    private DreamOptions() {
    }

    /**
     * ベースタグとして使える文字(小文字英数字と _)。
     */
    private static final Pattern TAG_PATTERN = Pattern.compile("[a-z0-9_]+");

    /**
     * タグ引数に「タグなし」を指定する特別な値。
     */
    public static final String NO_TAG = "none";

    /**
     * Tab補完に出す「ベースタグ」の候補。★ 新しいベースタグを足したらここにも足すと補完に出る(任意)。
     */
    public static final List<String> SUGGESTED_BASE_TAGS = List.of(NO_TAG, "candy_land", "ancient_ruins", "nightmare");

    /**
     * 数値ステータス1項目の定義。
     *
     * @param key          {…} 内のキー名(小文字英数字と _)
     * @param defaultValue 省略したときの値
     * @param min          許される最小値(制限なしなら Double.NEGATIVE_INFINITY)
     * @param integer      true なら整数のみ許可
     * @param applier      値を DreamData に反映する処理
     * @param aliases      別名(日本語など)
     */
    public record NumericDef(String key, double defaultValue, double min, boolean integer,
                             BiFunction<DreamData, Double, DreamData> applier, List<String> aliases) {
    }

    private static final Map<String, NumericDef> NUMERIC = new LinkedHashMap<>();
    private static final Map<String, String> ALIAS_TO_KEY = new HashMap<>();

    static {
        // =====================================================================
        //  ★ 数値ステータスの登録場所 ★
        //  新しい数値ステータスは、下に stat(...) を1行足すだけ。例(不安定値):
        //      stat("unstable", 0.0, 0.0, "不安定値");
        //  → {unstable:20.0} が読めるようになり、DreamData#stats に入り、夢の同一性にも含まれる。
        //  → 読む側は data.stat("unstable", 0.0)。
        // =====================================================================

        // chaos / special は専用フィールド(chaosLevel / specialLevel)を持つので、反映先を個別に指定している
        numeric("chaos", 0, 0, true, (d, v) -> d.withChaosLevel((int) Math.round(v)), "カオス");
        numeric("special", 0, 0, true, (d, v) -> d.withSpecialLevel((int) Math.round(v)), "特殊");

        // 例(コメントを外すと有効):
        // stat("unstable", 0.0, 0.0, "不安定値");
    }

    /**
     * 追加の数値ステータスを登録する(DreamData#stats に入る。デフォルト値と同じ値は保存しない)。
     */
    private static void stat(String key, double defaultValue, double min, String... aliases) {
        numeric(key, defaultValue, min, false, (d, v) ->
                v == defaultValue ? d.withoutStat(key) : d.withStat(key, v), aliases);
    }

    private static void numeric(String key, double defaultValue, double min, boolean integer,
                                BiFunction<DreamData, Double, DreamData> applier, String... aliases) {
        NumericDef def = new NumericDef(key, defaultValue, min, integer, applier, List.of(aliases));
        if (NUMERIC.putIfAbsent(key, def) != null) {
            throw new IllegalStateException("数値ステータスのキーが重複しています: " + key);
        }
        for (String alias : aliases) ALIAS_TO_KEY.put(alias, key);
    }

    // =====================================================================
    //  解析
    // =====================================================================

    /**
     * 解析結果。
     *
     * @param data        作成する夢の設計図(chaos/special/追加ステータスを反映済み)
     * @param status      {…} に含まれた「同一性に入らない値」(sky など)。無ければ null = 保存済みの値を変えない
     * @param unknownKeys status のうち、コードが未対応のキー(保持されるが何も起こさない)
     */
    public record Result(DreamData data, @Nullable DreamStatus status, List<String> unknownKeys) {
    }

    /**
     * コマンド引数を解析する。
     *
     * @param options {…} の内容。省略されたら null
     * @throws IllegalArgumentException 形式・型・範囲が不正なとき(メッセージは日本語でそのまま表示できる)
     */
    public static Result parse(String terrainType, String baseTag, @Nullable CompoundTag options) {
        DreamData data = DreamData.of(terrainType, 0, 0);
        data = data.withTags(parseBaseTag(baseTag));

        // 1. まず全ての数値ステータスにデフォルト値を適用(省略されたキーはこの値のまま)
        for (NumericDef def : NUMERIC.values()) {
            data = def.applier().apply(data, def.defaultValue());
        }

        // 2. {…} のキーを、数値ステータス / それ以外(status) に振り分ける
        CompoundTag statusPart = new CompoundTag();
        if (options != null) {
            for (String rawKey : options.getAllKeys()) {
                String key = ALIAS_TO_KEY.getOrDefault(rawKey, rawKey.toLowerCase(Locale.ROOT));
                NumericDef def = NUMERIC.get(key);
                Tag value = options.get(rawKey);
                if (def == null) {
                    statusPart.put(rawKey, value); // sky など → DreamStatusParser が別名の解決と型チェックをする
                    continue;
                }
                data = def.applier().apply(data, readNumber(def, value));
            }
        }

        DreamStatus status = statusPart.isEmpty() ? null : DreamStatusParser.parse(statusPart);
        List<String> unknown = status == null ? List.of() : DreamStatusParser.unknownKeys(status);
        return new Result(data, status, unknown);
    }

    private static List<String> parseBaseTag(String baseTag) {
        String tag = baseTag.trim().toLowerCase(Locale.ROOT);
        if (tag.equals(NO_TAG)) return List.of();
        if (!TAG_PATTERN.matcher(tag).matches()) {
            throw new IllegalArgumentException("baseTag は小文字英数字と _ のみ使用できます(タグなしは none): " + baseTag);
        }
        return List.of(tag);
    }

    private static double readNumber(NumericDef def, Tag value) {
        if (!(value instanceof NumericTag number)) {
            throw new IllegalArgumentException(def.key() + " は数値で指定してください(例: " + def.key() + ":20)");
        }
        double v = number.getAsDouble();
        if (Double.isNaN(v) || Double.isInfinite(v)) {
            throw new IllegalArgumentException(def.key() + " に有効な数値を指定してください");
        }
        if (def.integer() && v != Math.rint(v)) {
            throw new IllegalArgumentException(def.key() + " は整数で指定してください: " + v);
        }
        if (v < def.min()) {
            throw new IllegalArgumentException(def.key() + " は " + def.min() + " 以上で指定してください: " + v);
        }
        return v;
    }

    // =====================================================================
    //  Tab補完用
    // =====================================================================

    /**
     * {…} の記入例(Tab補完の候補)。登録済みの数値ステータスから自動で作られる。
     */
    public static List<String> optionSamples() {
        List<String> samples = new ArrayList<>();
        samples.add("{}");
        samples.add("{sky:\"cosmic_sky\"}");
        StringBuilder all = new StringBuilder("{");
        for (NumericDef def : NUMERIC.values()) {
            String sample = def.integer() ? "20" : "20.0d";
            samples.add("{" + def.key() + ":" + sample + "}");
            all.append(def.key()).append(':').append(sample).append(',');
        }
        samples.add(all + "sky:\"cosmic_sky\"}");
        return samples;
    }
}

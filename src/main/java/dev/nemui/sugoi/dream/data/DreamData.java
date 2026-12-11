package dev.nemui.sugoi.dream.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.*;

/**
 * 夢の世界(ディメンション)の「設計図」となるデータ。夢の同一性(どの夢か)を決める条件がここに入る。
 *
 * <h3>項目の種類と、増やし方</h3>
 * <ul>
 *   <li><b>数値ステータスを増やす</b>(例: 不安定値 unstable) → このクラスは変更不要。
 *       {@code DreamOptions} に1行足すだけで、{@link #stats()} に入る(手順は README_STATS.md)。</li>
 *   <li>入れ替わってよい値(sky など) → DreamStatus 側(同一性に入らない)。</li>
 *   <li>型付きの専用項目 → レコードに引数を足し、{@link #CODEC} に
 *       {@code optionalFieldOf(名前, デフォルト値)} で追加する(<b>fieldOf は不可</b>。既存セーブが読めなくなる)。</li>
 * </ul>
 *
 * @param terrainType  地形ベースの種類。DreamTerrainRegistry に登録されたIDを指定する
 * @param chaosLevel   カオス値。高いほど地形が荒れ、特殊な夢ブロックが混ざる(0以上。上限は設けない)
 * @param specialLevel 特殊値。高いほど特殊な建造物・植物が出やすい(0以上。上限は設けない)
 * @param tags         特定の建造物やイベントのトリガーになる文字列(ベースタグ。例: "candy_land")
 * @param eventKeys    イベント専用の文字列(例: "dream_blessing")
 * @param extras       文字列の汎用キー/値(同一性には含まれない)
 * @param stats        追加の数値ステータス(例: unstable=20.0)。<b>同一性に含まれる</b>。デフォルト値の項目は保存されない
 * @param seed         この夢固有のシード。0 の場合は生成時に夢IDから自動決定される
 */
public record DreamData(String terrainType, int chaosLevel, int specialLevel,
                        Set<String> tags, Set<String> eventKeys,
                        Map<String, String> extras, Map<String, Double> stats, long seed) {

    /**
     * 未知の地形IDが来たときのフォールバック先。
     */
    public static final String DEFAULT_TERRAIN = "overworld_like";

    /**
     * ワールド保存(NBT)とジェネレーター設定の両方で使う Codec。
     */
    public static final Codec<DreamData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.optionalFieldOf("terrain_type", DEFAULT_TERRAIN).forGetter(DreamData::terrainType),
            Codec.INT.optionalFieldOf("chaos_level", 0).forGetter(DreamData::chaosLevel),
            Codec.INT.optionalFieldOf("special_level", 0).forGetter(DreamData::specialLevel),
            Codec.STRING.listOf().optionalFieldOf("tags", List.of()).forGetter(d -> List.copyOf(d.tags())),
            Codec.STRING.listOf().optionalFieldOf("event_keys", List.of()).forGetter(d -> List.copyOf(d.eventKeys())),
            Codec.unboundedMap(Codec.STRING, Codec.STRING).optionalFieldOf("extras", Map.of()).forGetter(DreamData::extras),
            Codec.unboundedMap(Codec.STRING, Codec.DOUBLE).optionalFieldOf("stats", Map.of()).forGetter(DreamData::stats),
            Codec.LONG.optionalFieldOf("seed", 0L).forGetter(DreamData::seed)
    ).apply(instance, DreamData::fromCodec));

    /**
     * 値の正規化(小文字化・負数の切り上げ・整列・不変化)。同じ内容なら必ず equals で一致する。
     */
    public DreamData {
        terrainType = (terrainType == null || terrainType.isBlank())
                ? DEFAULT_TERRAIN : terrainType.trim().toLowerCase(Locale.ROOT);
        chaosLevel = Math.max(0, chaosLevel);
        specialLevel = Math.max(0, specialLevel);
        tags = freeze(tags);
        eventKeys = freeze(eventKeys);
        extras = extras == null ? Map.of() : Collections.unmodifiableMap(new TreeMap<>(extras));
        TreeMap<String, Double> sortedStats = new TreeMap<>();
        if (stats != null) stats.forEach((k, v) -> sortedStats.put(k.trim().toLowerCase(Locale.ROOT), v));
        stats = Collections.unmodifiableMap(sortedStats);
    }

    private static DreamData fromCodec(String terrain, int chaos, int special,
                                       List<String> tags, List<String> eventKeys,
                                       Map<String, String> extras, Map<String, Double> stats, long seed) {
        return new DreamData(terrain, chaos, special, new TreeSet<>(tags), new TreeSet<>(eventKeys), extras, stats, seed);
    }

    private static Set<String> freeze(Collection<String> source) {
        TreeSet<String> sorted = new TreeSet<>();
        if (source != null) {
            for (String s : source) {
                if (s != null && !s.isBlank()) sorted.add(s.trim().toLowerCase(Locale.ROOT));
            }
        }
        return Collections.unmodifiableSet(sorted);
    }

    /**
     * 簡易生成用ファクトリ。例: DreamData.of("floating_islands", 40, 10, "candy_land")
     */
    public static DreamData of(String terrainType, int chaos, int special, String... tags) {
        return new DreamData(terrainType, chaos, special, new TreeSet<>(Arrays.asList(tags)),
                Set.of(), Map.of(), Map.of(), 0L);
    }

    /**
     * 夢IDから決定的にシードを作る。同じIDなら再起動しても同じ値になる。
     */
    public static long seedFromId(UUID id) {
        long s = id.getMostSignificantBits() ^ Long.rotateLeft(id.getLeastSignificantBits(), 17);
        return s == 0L ? 1L : s;
    }

    // ---- 判定用ヘルパー ----

    public boolean hasTag(String tag) {
        return tags.contains(tag.toLowerCase(Locale.ROOT));
    }

    public boolean hasEventKey(String key) {
        return eventKeys.contains(key.toLowerCase(Locale.ROOT));
    }

    /**
     * カオス値を 0.0〜1.0 に正規化したもの(100で1.0。それ以上は1.0に丸める)。地形の振れ幅計算用。
     */
    public double chaos01() {
        return Math.min(1.0, chaosLevel / 100.0);
    }

    /**
     * 特殊値を 0.0〜1.0 に正規化したもの。
     */
    public double special01() {
        return Math.min(1.0, specialLevel / 100.0);
    }

    public String extra(String key, String defaultValue) {
        return extras.getOrDefault(key, defaultValue);
    }

    /**
     * 追加の数値ステータスを読む。未指定(=デフォルト値のまま)なら defaultValue。例: data.stat("unstable", 0.0)
     */
    public double stat(String key, double defaultValue) {
        return stats.getOrDefault(key.toLowerCase(Locale.ROOT), defaultValue);
    }

    // ---- 変更版を返すメソッド(レコードは不変なので新しいインスタンスを返す) ----

    public DreamData withTerrainType(String newTerrain) {
        return new DreamData(newTerrain, chaosLevel, specialLevel, tags, eventKeys, extras, stats, seed);
    }

    public DreamData withChaosLevel(int value) {
        return new DreamData(terrainType, value, specialLevel, tags, eventKeys, extras, stats, seed);
    }

    public DreamData withSpecialLevel(int value) {
        return new DreamData(terrainType, chaosLevel, value, tags, eventKeys, extras, stats, seed);
    }

    public DreamData withSeed(long newSeed) {
        return new DreamData(terrainType, chaosLevel, specialLevel, tags, eventKeys, extras, stats, newSeed);
    }

    public DreamData withTags(Collection<String> newTags) {
        return new DreamData(terrainType, chaosLevel, specialLevel, new TreeSet<>(newTags), eventKeys, extras, stats, seed);
    }

    public DreamData withEventKeys(Collection<String> newKeys) {
        return new DreamData(terrainType, chaosLevel, specialLevel, tags, new TreeSet<>(newKeys), extras, stats, seed);
    }

    public DreamData withExtra(String key, String value) {
        Map<String, String> copy = new TreeMap<>(extras);
        copy.put(key, value);
        return new DreamData(terrainType, chaosLevel, specialLevel, tags, eventKeys, copy, stats, seed);
    }

    public DreamData withStat(String key, double value) {
        Map<String, Double> copy = new TreeMap<>(stats);
        copy.put(key, value);
        return new DreamData(terrainType, chaosLevel, specialLevel, tags, eventKeys, extras, copy, seed);
    }

    public DreamData withoutStat(String key) {
        Map<String, Double> copy = new TreeMap<>(stats);
        copy.remove(key.toLowerCase(Locale.ROOT));
        return new DreamData(terrainType, chaosLevel, specialLevel, tags, eventKeys, extras, copy, seed);
    }

    /**
     * ログ・コマンド出力用の人間向け表現。
     */
    public String describe() {
        return "terrain=" + terrainType + ", chaos=" + chaosLevel + ", special=" + specialLevel
                + ", tags=" + tags + ", events=" + eventKeys
                + (stats.isEmpty() ? "" : ", stats=" + stats) + ", seed=" + seed;
    }
}

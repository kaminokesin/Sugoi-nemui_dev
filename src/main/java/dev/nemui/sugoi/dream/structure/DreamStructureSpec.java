package dev.nemui.sugoi.dream.structure;

import dev.nemui.sugoi.sugoinemui;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * ストラクチャーブロック(.nbt)で保存した構造物1種類の「配置設定」。
 * 登録は {@code DreamContent#registerStructures()}、発動は {@code DreamModifiers.builder(…).structure("id")}。
 *
 * <h3>巨大構造物の作り方</h3>
 * ストラクチャーブロックの保存サイズには上限(1軸あたり48ブロック)がある。巨大な構造物は
 * <b>複数の .nbt(タイル)に分割して保存し、{@link Builder#piece} で相対位置を指定して並べる</b>。
 * 1つの構造物として一緒に回転・反転・配置される。
 *
 * <h3>座標のルール</h3>
 * <ul>
 *   <li>構造物の「原点」= 各 piece の相対位置(offset)の基準点(0,0,0)。回転・反転もこの点を中心に行われる。</li>
 *   <li>原点は、選ばれた「配置チャンクの中心(x=8, z=8)」の真上/真下に置かれる。</li>
 *   <li>offset は「回転・反転する前」の座標で指定する。y は構造物の最下段が 0。</li>
 * </ul>
 */
public final class DreamStructureSpec {

    /**
     * 構造物の高さ(Y)の決め方。
     */
    public enum YMode {
        /**
         * 原点位置の地表に合わせる。斜面だと片側が浮く/埋まる。
         */
        SURFACE_CENTER,
        /**
         * 構造物の範囲内(3x3点)で一番低い地表に合わせる。斜面で浮かず、高い側が埋まる。(デフォルト)
         */
        SURFACE_LOWEST,
        /**
         * 固定のY座標(浮島・虚空・空中の構造物用)。
         */
        FIXED
    }

    /**
     * 構造物内の「空気」の扱い。
     */
    public enum ReplaceMode {
        /**
         * 空気も書き込む。構造物の内部が必ず空洞になり、地形を削る。(デフォルト)
         */
        CARVE,
        /**
         * 空気は書き込まない。既存の地形を残す(地形に埋め込むタイプ向け)。
         */
        KEEP_TERRAIN
    }

    /**
     * 構造物を構成する .nbt 1枚。
     *
     * @param template .nbt の場所(data/&lt;名前空間&gt;/structure/&lt;名前&gt;.nbt)
     * @param offset   構造物の原点からの相対位置(回転・反転前)
     * @param size     .nbt のサイズ(任意)。指定すると、配置の判定に .nbt の読み込みが不要になり軽くなる
     */
    public record Piece(ResourceLocation template, BlockPos offset, @Nullable Vec3i size) {
    }

    private final String id;
    private final List<Piece> pieces;
    private final int spacing;
    private final int separation;
    private final double chance;
    private final int salt;
    private final YMode yMode;
    private final int yOffset;
    private final int fixedY;
    private final ReplaceMode replaceMode;
    @Nullable
    private final Rotation rotation;
    @Nullable
    private final Mirror mirror;
    private final boolean placeEntities;

    private DreamStructureSpec(Builder b) {
        this.id = b.id;
        this.pieces = List.copyOf(b.pieces);
        this.spacing = b.spacing;
        this.separation = b.separation;
        this.chance = b.chance;
        this.salt = b.salt;
        this.yMode = b.yMode;
        this.yOffset = b.yOffset;
        this.fixedY = b.fixedY;
        this.replaceMode = b.replaceMode;
        this.rotation = b.rotation;
        this.mirror = b.mirror;
        this.placeEntities = b.placeEntities;
    }

    public static Builder builder(String id) {
        return new Builder(id);
    }

    public String id() {
        return id;
    }

    public List<Piece> pieces() {
        return pieces;
    }

    public int spacing() {
        return spacing;
    }

    public int separation() {
        return separation;
    }

    public double chance() {
        return chance;
    }

    public int salt() {
        return salt;
    }

    public YMode yMode() {
        return yMode;
    }

    public int yOffset() {
        return yOffset;
    }

    public int fixedY() {
        return fixedY;
    }

    public ReplaceMode replaceMode() {
        return replaceMode;
    }

    @Nullable
    public Rotation rotation() {
        return rotation;
    }

    @Nullable
    public Mirror mirror() {
        return mirror;
    }

    public boolean placeEntities() {
        return placeEntities;
    }

    // =====================================================================

    public static final class Builder {
        private final String id;
        private final List<Piece> pieces = new ArrayList<>();
        private int spacing = 8;
        private int separation = 3;
        private double chance = 1.0;
        private int salt;
        private YMode yMode = YMode.SURFACE_LOWEST;
        private int yOffset = 0;
        private int fixedY = 64;
        private ReplaceMode replaceMode = ReplaceMode.CARVE;
        private Rotation rotation = null;   // null = ランダム
        private Mirror mirror = null;       // null = ランダム
        private boolean placeEntities = true;

        private Builder(String id) {
            this.id = id;
            this.salt = id.hashCode(); // 構造物ごとに配置位置がずれるようにする(同じ間隔設定でも重ならない)
        }

        // ---------- 構成する .nbt ----------

        /**
         * .nbt を原点に置く(1枚だけの構造物)。例: piece("sample_tower") → data/sugoinemui/structure/sample_tower.nbt
         */
        public Builder piece(String name) {
            return piece(name, 0, 0, 0);
        }

        /**
         * .nbt を原点から (x,y,z) ずらして置く(巨大構造物のタイル分割用)。
         */
        public Builder piece(String name, int x, int y, int z) {
            return piece(sugoinemui.id(name), new BlockPos(x, y, z), null);
        }

        /**
         * サイズも指定する版(読み込み負荷を減らせる)。
         */
        public Builder piece(String name, int x, int y, int z, int sizeX, int sizeY, int sizeZ) {
            return piece(sugoinemui.id(name), new BlockPos(x, y, z), new Vec3i(sizeX, sizeY, sizeZ));
        }

        public Builder piece(ResourceLocation template, BlockPos offset, @Nullable Vec3i size) {
            pieces.add(new Piece(template, offset, size));
            return this;
        }

        // ---------- 配置の間隔 ----------

        /**
         * 配置の格子の大きさ(チャンク単位、デフォルト8)。世界をこの大きさの区画に分け、1区画に最大1つ配置する。
         * 構造物が大きいなら、構造物の大きさ(チャンク)より大きくすること。
         */
        public Builder spacing(int chunks) {
            this.spacing = Math.max(1, chunks);
            return this;
        }

        /**
         * 区画内で、構造物の原点が区画の端に寄りすぎないようにする余白(チャンク、デフォルト3)。spacing より小さく。
         */
        public Builder separation(int chunks) {
            this.separation = Math.max(0, chunks);
            return this;
        }

        /**
         * 各区画に構造物が存在する確率(0.0〜1.0、デフォルト1.0)。
         */
        public Builder chance(double probability) {
            this.chance = probability;
            return this;
        }

        /**
         * 乱数のずらし値(通常は不要。同じ構造物の別バリエーションを作りたいときに変える)。
         */
        public Builder salt(int salt) {
            this.salt = salt;
            return this;
        }

        // ---------- 高さ ----------

        public Builder yMode(YMode mode) {
            this.yMode = mode;
            return this;
        }

        /**
         * 高さの補正(ブロック)。マイナスで地面に埋める。例: 床を地面と同じ高さにしたいなら -1。
         */
        public Builder yOffset(int offset) {
            this.yOffset = offset;
            return this;
        }

        /**
         * YMode.FIXED のときのY座標。
         */
        public Builder fixedY(int y) {
            this.fixedY = y;
            return this;
        }

        // ---------- 置換・向き ----------

        public Builder replace(ReplaceMode mode) {
            this.replaceMode = mode;
            return this;
        }

        /**
         * 向きを固定する(デフォルトはランダム)。
         */
        public Builder rotation(Rotation rotation) {
            this.rotation = rotation;
            return this;
        }

        /**
         * 反転を固定する(デフォルトはランダム)。Mirror.NONE で反転なし。
         */
        public Builder mirror(Mirror mirror) {
            this.mirror = mirror;
            return this;
        }

        /**
         * 向き・反転を固定しない(デフォルト)。
         */
        public Builder randomOrientation() {
            this.rotation = null;
            this.mirror = null;
            return this;
        }

        /**
         * .nbt に保存したエンティティ(額縁・防具立てなど)を出すか(デフォルト true)。
         */
        public Builder placeEntities(boolean place) {
            this.placeEntities = place;
            return this;
        }

        public DreamStructureSpec build() {
            if (pieces.isEmpty()) throw new IllegalStateException("構造物 '" + id + "' に piece が1つもありません");
            if (separation >= spacing) separation = spacing - 1; // 区画内に最低1チャンクの余地を残す
            return new DreamStructureSpec(this);
        }
    }
}

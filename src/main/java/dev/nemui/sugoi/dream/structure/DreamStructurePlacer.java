package dev.nemui.sugoi.dream.structure;

import dev.nemui.sugoi.dream.rule.DreamModifier;
import dev.nemui.sugoi.dream.structure.DreamStructureSpec.Piece;
import dev.nemui.sugoi.sugoinemui;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 構造物(.nbt)をチャンク単位で配置する処理。通常は編集不要。
 *
 * <h3>仕組み(チャンクをまたぐ巨大構造物への対応)</h3>
 * 1チャンクの飾り付け(decorate)中に書き込めるのは、そのチャンクの周辺だけで、巨大構造物を一度には置けない。
 * そこで、<b>「各チャンクが、自分の範囲に重なる部分だけを置く」</b>方式にしている(バニラの構造物と同じ考え方)。
 * <ol>
 *   <li>世界を spacing チャンク四方の区画に分け、区画ごとに「構造物の原点・向き・反転」を
 *       夢のシード + 区画座標から<b>決定的に</b>計算する(どのチャンクから計算しても同じ結果になる)。</li>
 *   <li>チャンクを生成するとき、そのチャンクに届きうる周辺の区画の構造物を全て調べ、
 *       範囲が重なるものについて、{@code StructurePlaceSettings#setBoundingBox(チャンクの範囲)} を指定して置く。
 *       範囲外のブロックはテンプレート側が自動でスキップするので、チャンクをまたいでも継ぎ目なく置ける。</li>
 *   <li>高さは地形の高さ関数(ワールドの実ブロックではない)から決めるので、どのチャンクから見ても同じ高さになる。</li>
 * </ol>
 * 構造物は {@code DreamModifier#decorate} 内で置かれるため、バニラの構造物システムではない
 * (/locate では探せない、構造物の範囲に基づくモブ湧きなどは無い)。
 */
public final class DreamStructurePlacer {
    private static final Map<ResourceLocation, Vec3i> SIZE_CACHE = new ConcurrentHashMap<>();
    private static final Set<ResourceLocation> WARNED = ConcurrentHashMap.newKeySet();

    private DreamStructurePlacer() {
    }

    /**
     * 配置が決まった構造物(原点・向き・反転)。
     */
    private record Placement(int anchorX, int anchorZ, Rotation rotation, Mirror mirror) {
    }

    /**
     * 回転・反転後の、各 piece の配置位置と範囲。
     */
    private record PlacedPiece(Piece piece, BlockPos pos, BoundingBox box) {
    }

    /**
     * ルールから呼ばれる入口。このチャンクに重なる構造物の部分を置く。
     *
     * @param ctx  飾り付けの情報(DreamModifier.DecorateContext)
     * @param spec 配置設定
     */
    public static void placeInChunk(DreamModifier.DecorateContext ctx, DreamStructureSpec spec) {
        WorldGenLevel level = ctx.level();
        ServerLevel serverLevel = level.getLevel();
        StructureTemplateManager manager = serverLevel.getServer().getStructureManager();

        ChunkPos chunk = new ChunkPos(ctx.chunkOrigin());
        // 置いてよい範囲 = このチャンクだけ(縦はワールド全体)
        BoundingBox chunkBox = new BoundingBox(chunk.getMinBlockX(), level.getMinBuildHeight(), chunk.getMinBlockZ(),
                chunk.getMaxBlockX(), level.getMaxBuildHeight() - 1, chunk.getMaxBlockZ());

        int reach = reachBlocks(spec, manager);
        if (reach < 0) return; // .nbt が見つからない(警告は出力済み)

        // 原点から reach ブロック先まで届く構造物があるので、その分だけ周辺の区画を調べる
        int range = ((reach + 15) / 16) / spec.spacing() + 1;
        int cellX = Math.floorDiv(chunk.x, spec.spacing());
        int cellZ = Math.floorDiv(chunk.z, spec.spacing());
        for (int dx = -range; dx <= range; dx++) {
            for (int dz = -range; dz <= range; dz++) {
                Placement placement = candidate(spec, ctx.data().seed(), cellX + dx, cellZ + dz);
                if (placement != null) placeCandidate(ctx, spec, manager, placement, chunkBox);
            }
        }
    }

    // ------------------------------------------------------------------
    //  配置の決定(純粋関数: 同じ入力なら必ず同じ結果)
    // ------------------------------------------------------------------

    @Nullable
    private static Placement candidate(DreamStructureSpec spec, long seed, int cellX, int cellZ) {
        RandomSource r = new XoroshiroRandomSource(seed
                ^ (cellX * 341873128712L) ^ (cellZ * 132897987541L) ^ ((long) spec.salt() * 0x9E3779B97F4A7C15L));
        // 乱数を引く順序は常に同じにする(確率や固定向きの設定に関係なく、結果が安定する)
        boolean exists = r.nextDouble() < spec.chance();
        int span = Math.max(1, spec.spacing() - spec.separation());
        int offsetX = r.nextInt(span);
        int offsetZ = r.nextInt(span);
        Rotation rotation = Rotation.getRandom(r);
        Mirror mirror = Util.getRandom(Mirror.values(), r);
        if (!exists) return null;
        if (spec.rotation() != null) rotation = spec.rotation();
        if (spec.mirror() != null) mirror = spec.mirror();

        int chunkX = cellX * spec.spacing() + offsetX;
        int chunkZ = cellZ * spec.spacing() + offsetZ;
        // 原点は配置チャンクの中心
        return new Placement(chunkX * 16 + 8, chunkZ * 16 + 8, rotation, mirror);
    }

    // ------------------------------------------------------------------
    //  1件の構造物を、このチャンクの範囲だけ置く
    // ------------------------------------------------------------------

    private static void placeCandidate(DreamModifier.DecorateContext ctx, DreamStructureSpec spec,
                                       StructureTemplateManager manager, Placement p, BoundingBox chunkBox) {
        // 1. 高さを決める(全チャンクで同じ値になる)
        Integer baseY = resolveBaseY(ctx, spec, manager, p);
        if (baseY == null) return; // 地面が無い(虚空)ので置かない

        // 2. 各 piece の位置と範囲を計算(.nbt はまだ読み込まない)
        List<PlacedPiece> placed = new ArrayList<>();
        for (Piece piece : spec.pieces()) {
            Vec3i size = sizeOf(piece, manager);
            if (size == null) return;
            BlockPos t = StructureTemplate.transform(piece.offset(), p.mirror(), p.rotation(), BlockPos.ZERO);
            BlockPos pos = new BlockPos(p.anchorX() + t.getX(), baseY + t.getY(), p.anchorZ() + t.getZ());
            BlockPos far = pos.offset(StructureTemplate.transform(
                    new BlockPos(size.getX() - 1, size.getY() - 1, size.getZ() - 1), p.mirror(), p.rotation(), BlockPos.ZERO));
            placed.add(new PlacedPiece(piece, pos, BoundingBox.fromCorners(pos, far)));
        }

        // 3. このチャンクに重なる piece だけ、.nbt を読み込んで置く(巨大構造物の読み込み負荷対策)
        for (PlacedPiece pp : placed) {
            if (!pp.box().intersects(chunkBox)) continue;
            Optional<StructureTemplate> template = manager.get(pp.piece().template());
            if (template.isEmpty()) {
                warnOnce(pp.piece().template());
                continue;
            }
            StructurePlaceSettings settings = new StructurePlaceSettings()
                    .setRotation(p.rotation())
                    .setMirror(p.mirror())
                    .setBoundingBox(chunkBox)                 // ★ チャンクの範囲外のブロックは自動でスキップされる
                    .setIgnoreEntities(!spec.placeEntities());
            // ストラクチャーブロック自体は置かない。KEEP_TERRAIN なら空気も置かない(地形を残す)
            settings.addProcessor(spec.replaceMode() == DreamStructureSpec.ReplaceMode.KEEP_TERRAIN
                    ? BlockIgnoreProcessor.STRUCTURE_AND_AIR : BlockIgnoreProcessor.STRUCTURE_BLOCK);
            // 乱数は位置から決める(チャンクごとに違う乱数だと、複数パレットの構造物で継ぎ目が食い違う)
            RandomSource random = RandomSource.create(Mth.getSeed(pp.pos()));
            template.get().placeInWorld(ctx.level(), pp.pos(), pp.pos(), settings, random, Block.UPDATE_CLIENTS);
        }
    }

    /**
     * 構造物の最下段のY。地面が無ければ null。
     */
    @Nullable
    private static Integer resolveBaseY(DreamModifier.DecorateContext ctx, DreamStructureSpec spec,
                                        StructureTemplateManager manager, Placement p) {
        int minY = ctx.level().getMinBuildHeight();
        switch (spec.yMode()) {
            case FIXED:
                return spec.fixedY() + spec.yOffset();
            case SURFACE_CENTER: {
                int surface = ctx.terrainSurfaceY(p.anchorX(), p.anchorZ());
                return surface < minY ? null : surface + 1 + spec.yOffset();
            }
            default: { // SURFACE_LOWEST: 構造物の範囲を3x3点でサンプリングして、一番低い地表に合わせる
                int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE, minZ = Integer.MAX_VALUE, maxZ = Integer.MIN_VALUE;
                for (Piece piece : spec.pieces()) {
                    Vec3i size = sizeOf(piece, manager);
                    if (size == null) return null;
                    for (BlockPos corner : new BlockPos[]{BlockPos.ZERO,
                            new BlockPos(size.getX() - 1, 0, size.getZ() - 1)}) {
                        BlockPos t = StructureTemplate.transform(piece.offset().offset(corner), p.mirror(), p.rotation(), BlockPos.ZERO);
                        minX = Math.min(minX, p.anchorX() + t.getX());
                        maxX = Math.max(maxX, p.anchorX() + t.getX());
                        minZ = Math.min(minZ, p.anchorZ() + t.getZ());
                        maxZ = Math.max(maxZ, p.anchorZ() + t.getZ());
                    }
                }
                int lowest = Integer.MAX_VALUE;
                for (int i = 0; i < 3; i++) {
                    for (int j = 0; j < 3; j++) {
                        int surface = ctx.terrainSurfaceY(minX + (maxX - minX) * i / 2, minZ + (maxZ - minZ) * j / 2);
                        if (surface >= minY) lowest = Math.min(lowest, surface); // 虚空の点は無視
                    }
                }
                return lowest == Integer.MAX_VALUE ? null : lowest + 1 + spec.yOffset();
            }
        }
    }

    // ------------------------------------------------------------------
    //  サイズ・到達距離
    // ------------------------------------------------------------------

    /**
     * 原点から一番遠い端までの水平距離(回転・反転しても超えない上限値)。.nbt が無ければ -1。
     */
    private static int reachBlocks(DreamStructureSpec spec, StructureTemplateManager manager) {
        int reach = 0;
        for (Piece piece : spec.pieces()) {
            Vec3i size = sizeOf(piece, manager);
            if (size == null) return -1;
            BlockPos o = piece.offset();
            reach = Math.max(reach, Math.max(Math.max(Math.abs(o.getX()), Math.abs(o.getX() + size.getX())),
                    Math.max(Math.abs(o.getZ()), Math.abs(o.getZ() + size.getZ()))));
        }
        return reach;
    }

    /**
     * piece のサイズ。指定が無ければ .nbt を1回だけ読んでキャッシュする。見つからなければ null。
     */
    @Nullable
    private static Vec3i sizeOf(Piece piece, StructureTemplateManager manager) {
        if (piece.size() != null) return piece.size();
        Vec3i cached = SIZE_CACHE.get(piece.template());
        if (cached != null) return cached;
        Optional<StructureTemplate> template = manager.get(piece.template());
        if (template.isEmpty()) {
            warnOnce(piece.template());
            return null;
        }
        Vec3i size = template.get().getSize();
        SIZE_CACHE.put(piece.template(), size);
        return size;
    }

    private static void warnOnce(ResourceLocation template) {
        if (WARNED.add(template)) {
            sugoinemui.LOGGER.error("[Dream] 構造物ファイルが見つかりません: {}(data/{}/structure/{}.nbt を確認してください)",
                    template, template.getNamespace(), template.getPath());
        }
    }
}

package dev.nemui.sugoi.dream.registry;

import com.mojang.serialization.MapCodec;
import dev.nemui.sugoi.dream.block.DreamBlocks;
import dev.nemui.sugoi.dream.block.entity.DreamBlockEntities;
import dev.nemui.sugoi.dream.item.DreamItems;
import dev.nemui.sugoi.dream.world.DreamChunkGenerator;
import dev.nemui.sugoi.sugoinemui;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 【夢用】登録の窓口。メインModクラスから {@link #register(IEventBus)} を1回呼ぶだけでよい。
 * <p>
 * このクラスが直接持つのは「ワールド生成(ChunkGenerator)」の登録だけ。アイテム・ブロック・エンティティ・
 * クリエイティブタブは、<b>編集の衝突を避けるため種類ごとに別ファイル</b>に分けている:
 * <ul>
 *   <li>ブロック … {@code dream.block.DreamBlocks}</li>
 *   <li>アイテム … {@code dream.item.DreamItems}</li>
 *   <li>エンティティ … {@link DreamEntityTypes}</li>
 *   <li>クリエイティブタブ … {@link DreamCreativeTabs}</li>
 * </ul>
 * 汎用(夢以外)の登録は {@code registry.ModRegistries} が担当する。
 * 新しい種類のレジスタを足したときだけ、{@link #register} に1行足す。
 */
public final class DreamRegistries {
    private DreamRegistries() {
    }

    public static final DeferredRegister<MapCodec<? extends ChunkGenerator>> CHUNK_GENERATORS =
            DeferredRegister.create(Registries.CHUNK_GENERATOR, sugoinemui.MODID);

    /**
     * 夢ディメンション専用のチャンクジェネレーター(sugoinemui:dream)。
     */
    public static final DeferredHolder<MapCodec<? extends ChunkGenerator>, MapCodec<DreamChunkGenerator>> DREAM_GENERATOR =
            CHUNK_GENERATORS.register("dream", () -> DreamChunkGenerator.CODEC);

    public static void register(IEventBus modEventBus) {
        CHUNK_GENERATORS.register(modEventBus);
        DreamBlocks.register(modEventBus);
        DreamBlockEntities.register(modEventBus);
        DreamItems.register(modEventBus);
        DreamEntityTypes.register(modEventBus);
        DreamCreativeTabs.register(modEventBus);
    }
}

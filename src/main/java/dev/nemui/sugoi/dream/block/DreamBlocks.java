package dev.nemui.sugoi.dream.block;

import dev.nemui.sugoi.base.RegistryHelper;
import dev.nemui.sugoi.dream.block.custom.DreamMushroomBlock;
import dev.nemui.sugoi.dream.block.custom.DreamMushroomStemBlock;
import dev.nemui.sugoi.sugoinemui;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 【夢用】ブロックのレジスタ。汎用ブロックは {@code ModBlocks} に書く。
 * ブロックアイテムは {@link #BLOCK_ITEMS} に自動登録される。
 *
 * <h3>夢用ブロックの追加手順</h3>
 * <ol>
 *   <li>下の「ブロック一覧」に1行足す。</li>
 *   <li>{@code DreamBlockStateProvider} に {@code cubeAllWithItem(DreamBlocks.XXX)} を足す。</li>
 *   <li>{@code DreamBlockLootTableProvider} に {@code dropSelf(DreamBlocks.XXX.get())} を足す。</li>
 *   <li>タグは {@code DreamTagEntries#addBlockTags} に足す。</li>
 *   <li>テクスチャ PNG を {@code assets/sugoinemui/textures/block/名前.png} に置き、{@code runData} を実行。</li>
 * </ol>
 */
public final class DreamBlocks {
    private DreamBlocks() {
    }

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(sugoinemui.MODID);
    public static final DeferredRegister.Items BLOCK_ITEMS = DeferredRegister.createItems(sugoinemui.MODID);

    // =====================================================================
    //  === ブロック一覧(ここに足す) ===
    // =====================================================================

    // 例:
    // public static final DeferredBlock<Block> DREAM_STONE = RegistryHelper.simpleBlockWithItem(
    //         BLOCKS, BLOCK_ITEMS, "dream_stone", BlockBehaviour.Properties.of().strength(2.0f).requiresCorrectToolForDrops());

    public static final DeferredBlock<Block> DREAM_MUSHROOM_BLOCK = RegistryHelper.simpleBlockWithItem(
            BLOCKS, BLOCK_ITEMS, "dream_mushroom_block", BlockBehaviour.Properties.of().strength(0.2f).lightLevel(state -> 9));
    public static final DeferredBlock<StairBlock> DREAM_MUSHROOM_STAIRS = RegistryHelper.blockWithItem(
            BLOCKS, BLOCK_ITEMS, "dream_mushroom_stairs",
            properties -> new StairBlock(DREAM_MUSHROOM_BLOCK.get().defaultBlockState(), properties),
            BlockBehaviour.Properties.of().strength(0.2f).lightLevel(state -> 9));
    public static final DeferredBlock<SlabBlock> DREAM_MUSHROOM_SLAB = RegistryHelper.blockWithItem(
            BLOCKS, BLOCK_ITEMS, "dream_mushroom_slab", SlabBlock::new,
            BlockBehaviour.Properties.of().strength(0.2f).lightLevel(state -> 9));

    public static final DeferredBlock<Block> DREAM_MUSHROOM_STEM = RegistryHelper.blockWithItem(
            BLOCKS, BLOCK_ITEMS, "dream_mushroom_stem", DreamMushroomStemBlock::new,
            BlockBehaviour.Properties.of().strength(0.2f).noOcclusion());

    public static final DeferredBlock<Block> DREAM_MUSHROOM = RegistryHelper.blockWithItem(
            BLOCKS, BLOCK_ITEMS, "dream_mushroom", DreamMushroomBlock::new,
            BlockBehaviour.Properties.of()
                    .noCollission()
                    .instabreak()
                    .sound(SoundType.GRASS)
                    .pushReaction(PushReaction.DESTROY)
                    .lightLevel(state -> 9));

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        BLOCK_ITEMS.register(modEventBus);
    }
}

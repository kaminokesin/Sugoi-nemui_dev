package dev.nemui.sugoi.dream.block;

import dev.nemui.sugoi.sugoinemui;
import net.neoforged.bus.api.IEventBus;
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

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        BLOCK_ITEMS.register(modEventBus);
    }
}

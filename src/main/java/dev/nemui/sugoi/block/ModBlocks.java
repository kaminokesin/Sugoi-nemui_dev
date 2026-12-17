package dev.nemui.sugoi.block;

import dev.nemui.sugoi.sugoinemui;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 【汎用】ブロックのレジスタ。夢専用のブロックは {@code DreamBlocks} に書くこと(ファイルを分けて衝突を防ぐ)。
 * <p>
 * ブロックアイテムは {@link #BLOCK_ITEMS} に自動登録される(ModItems とは別なので、アイテム側のファイルを触らなくてよい)。
 *
 * <h3>ブロックの追加手順</h3>
 * <ol>
 *   <li>下の「ブロック一覧」に1行足す(例を参照)。</li>
 *   <li>{@code ModBlockStateProvider} に {@code cubeAllWithItem(ModBlocks.XXX)} を1行足す(見た目)。</li>
 *   <li>{@code ModBlockLootTableProvider} に {@code dropSelf(ModBlocks.XXX.get())} を1行足す(ドロップ)。</li>
 *   <li>タグ(ツール適正など)は {@code ModTagEntries#addBlockTags} に足す。</li>
 *   <li>テクスチャ PNG を {@code assets/sugoinemui/textures/block/名前.png} に置き、{@code runData} を実行。</li>
 * </ol>
 */
public final class ModBlocks {
    private ModBlocks() {
    }

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(sugoinemui.MODID);
    /**
     * ブロックアイテム専用のレジスタ。RegistryHelper#blockWithItem が自動で使う。
     */
    public static final DeferredRegister.Items BLOCK_ITEMS = DeferredRegister.createItems(sugoinemui.MODID);

    // =====================================================================
    //  === ブロック一覧(ここに足す) ===
    // =====================================================================

    // 例:
    // public static final DeferredBlock<Block> SAMPLE_BLOCK = RegistryHelper.simpleBlockWithItem(
    //         BLOCKS, BLOCK_ITEMS, "sample_block", BlockBehaviour.Properties.of().strength(2.0f).requiresCorrectToolForDrops());

    /**
     * ModRegistries から呼ばれる。通常は編集不要。
     */
    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        BLOCK_ITEMS.register(modEventBus);
    }
}

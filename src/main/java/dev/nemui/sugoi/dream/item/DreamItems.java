package dev.nemui.sugoi.dream.item;

import dev.nemui.sugoi.sugoinemui;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 【夢用】アイテムのレジスタ(ブロックアイテムは DreamBlocks 側)。汎用アイテムは {@code ModItems}。
 *
 * <h3>夢用アイテムの追加手順</h3>
 * <ol>
 *   <li>下の「アイテム一覧」に1行足す。</li>
 *   <li>{@code DreamItemModelProvider} に {@code simpleItem(DreamItems.XXX)} を足す。</li>
 *   <li>テクスチャ PNG を {@code assets/sugoinemui/textures/item/名前.png} に置き、{@code runData} を実行。</li>
 *   <li>タグ・レシピ・燃料は DreamTagEntries / DreamRecipeEntries / DreamDataMapEntries に足す。</li>
 * </ol>
 */
public final class DreamItems {
    private DreamItems() {
    }

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(sugoinemui.MODID);

    // =====================================================================
    //  === アイテム一覧(ここに足す) ===
    // =====================================================================

    // 例:
    // public static final DeferredItem<Item> DREAM_SHARD = ITEMS.registerSimpleItem("dream_shard", new Item.Properties());

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}

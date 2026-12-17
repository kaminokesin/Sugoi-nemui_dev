package dev.nemui.sugoi.item;

import dev.nemui.sugoi.sugoinemui;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 【汎用】アイテムのレジスタ(ブロックアイテムは含まない。ブロックアイテムは ModBlocks 側)。
 * 夢専用のアイテムは {@code DreamItems} に書くこと。
 *
 * <h3>アイテムの追加手順</h3>
 * <ol>
 *   <li>下の「アイテム一覧」に1行足す。</li>
 *   <li>{@code ModItemModelProvider} に {@code simpleItem(ModItems.XXX)} を1行足す(見た目)。</li>
 *   <li>テクスチャ PNG を {@code assets/sugoinemui/textures/item/名前.png} に置き、{@code runData} を実行。</li>
 *   <li>タグ・レシピ・燃料などは ModTagEntries / ModRecipeEntries / ModDataMapEntries に足す。</li>
 * </ol>
 */
public final class ModItems {
    private ModItems() {
    }

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(sugoinemui.MODID);

    // =====================================================================
    //  === アイテム一覧(ここに足す) ===
    // =====================================================================

    // 例:
    // public static final DeferredItem<Item> SAMPLE_ITEM = ITEMS.registerSimpleItem("sample_item", new Item.Properties());

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}

package dev.nemui.sugoi.base;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Function;

/**
 * 汎用・夢用のレジスタで共通して使う登録補助。
 * 「ブロック本体 + ブロックアイテム」を1行で登録するためのもの(書き忘れ防止)。
 */
public final class RegistryHelper {
    private RegistryHelper() {}

    /**
     * ブロックとそのブロックアイテムを登録する。カスタムクラスのブロック用。
     * 例: {@code RegistryHelper.blockWithItem(BLOCKS, BLOCK_ITEMS, "x", MyBlock::new, props)}
     *
     * @param blocks     ブロックのレジスタ(ModBlocks.BLOCKS / DreamBlocks.BLOCKS)
     * @param blockItems ブロックアイテム用のレジスタ(ModBlocks.BLOCK_ITEMS / DreamBlocks.BLOCK_ITEMS)
     * @param factory    ブロックの生成方法(Properties を受け取るコンストラクタ参照)
     */
    public static <B extends Block> DeferredBlock<B> blockWithItem(
            DeferredRegister.Blocks blocks, DeferredRegister.Items blockItems, String name,
            Function<BlockBehaviour.Properties, B> factory, BlockBehaviour.Properties properties) {
        DeferredBlock<B> block = blocks.registerBlock(name, factory, properties);
        blockItems.registerSimpleBlockItem(name, block, new Item.Properties());
        return block;
    }

    /** 標準の Block クラスのまま登録する簡易版。 */
    public static DeferredBlock<Block> simpleBlockWithItem(
            DeferredRegister.Blocks blocks, DeferredRegister.Items blockItems, String name,
            BlockBehaviour.Properties properties) {
        return blockWithItem(blocks, blockItems, name, Block::new, properties);
    }
}

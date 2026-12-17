package dev.nemui.sugoi.base;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * ブロックのルートテーブル(ドロップ)生成の共通基底。汎用側・夢側のどちらもこれを継承する。
 *
 * <h3>「対象ブロック」(getKnownBlocks)について</h3>
 * バニラの既定は「全ブロック(バニラ含む)」を対象にして、ルートテーブルが無いと検証エラーになる。
 * そこで、<b>渡されたレジスタに登録された自分たちのブロックだけ</b>を対象に絞っている。
 * 夢用と汎用で別のレジスタを渡すので、互いのブロックのルートテーブル漏れを気にしなくてよい。
 *
 * <h3>ルートテーブルが不要なブロック</h3>
 * 次のどちらかで検証の対象から外せる。
 * <ol>
 *   <li>ブロックの Properties に {@code .noLootTable()} を付ける(推奨。ブロック定義側で完結する)。</li>
 *   <li>サブクラスの generate() で {@link #noLootTable(Block...)} を呼ぶ。</li>
 * </ol>
 */
public abstract class BaseModBlockLootTableProvider extends BlockLootSubProvider {
    private final DeferredRegister.Blocks blockRegister;
    private final Set<Block> noLootTable = new HashSet<>();

    protected BaseModBlockLootTableProvider(HolderLookup.Provider registries, DeferredRegister.Blocks blockRegister) {
        // 第1引数: 爆発で壊れても残るアイテム(なし) / 第2引数: 有効な機能フラグ(全部)
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
        this.blockRegister = blockRegister;
    }

    /** このブロックはルートテーブルを作らない(検証の対象外にする)。generate() の中で呼ぶ。 */
    protected void noLootTable(Block... blocks) {
        noLootTable.addAll(Arrays.asList(blocks));
    }

    /** 検証対象のブロック = 渡されたレジスタのブロック - noLootTable に指定したもの。 */
    @Override
    protected Iterable<Block> getKnownBlocks() {
        return blockRegister.getEntries().stream()
                .<Block>map(holder -> holder.value())
                .filter(block -> !noLootTable.contains(block))
                ::iterator;
    }
}

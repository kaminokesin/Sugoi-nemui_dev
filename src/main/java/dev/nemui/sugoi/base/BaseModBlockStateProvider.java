package dev.nemui.sugoi.base;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;

/**
 * ブロックの見た目(blockstate・モデル)生成の共通基底。汎用側・夢側のどちらもこれを継承する。
 * 各サブクラスは {@code registerStatesAndModels()} に、自分の担当ブロックを足していく。
 */
public abstract class BaseModBlockStateProvider extends BlockStateProvider {
    private final String area;

    /** @param area 領域名("general" / "dream")。同名プロバイダーの重複を避けるために使う */
    protected BaseModBlockStateProvider(PackOutput output, String modId, String area, ExistingFileHelper helper) {
        super(output, modId, helper);
        this.area = area;
    }

    /** 全面が同じテクスチャの立方体ブロック + そのブロックアイテムのモデルを作る。テクスチャは block/<名前>.png。 */
    protected void cubeAllWithItem(DeferredBlock<?> block) {
        simpleBlockWithItem(block.get(), cubeAll(block.get()));
    }

    @Override
    public String getName() {
        return super.getName() + " [" + area + "]";
    }
}

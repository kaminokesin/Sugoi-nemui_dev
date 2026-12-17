package dev.nemui.sugoi.base;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * アイテムモデル生成の共通基底。汎用側・夢側のどちらもこれを継承する。
 * (ブロックアイテムのモデルは BlockStateProvider の cubeAllWithItem が作るので、ここでは不要)
 */
public abstract class BaseModItemModelProvider extends ItemModelProvider {
    private final String area;

    protected BaseModItemModelProvider(PackOutput output, String modId, String area, ExistingFileHelper helper) {
        super(output, modId, helper);
        this.area = area;
    }

    /** 普通のアイテム(平らな絵)。テクスチャは item/<名前>.png。 */
    protected void simpleItem(DeferredItem<? extends Item> item) {
        basicItem(item.get());
    }

    /** ツール型アイテム(手に持った見た目が斜め)。テクスチャは item/<名前>.png。 */
    protected void handheldItem(DeferredItem<? extends Item> item) {
        String name = item.getId().getPath();
        withExistingParent(name, ResourceLocation.withDefaultNamespace("item/handheld"))
                .texture("layer0", modLoc("item/" + name));
    }

    @Override
    public String getName() {
        return super.getName() + " [" + area + "]";
    }
}

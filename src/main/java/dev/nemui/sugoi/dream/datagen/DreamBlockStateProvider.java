package dev.nemui.sugoi.dream.datagen;

import dev.nemui.sugoi.base.BaseModBlockStateProvider;
import dev.nemui.sugoi.dream.block.DreamBlocks;
import dev.nemui.sugoi.sugoinemui;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;

/**
 * 【夢用】ブロックの見た目。夢用ブロックを足したら registerStatesAndModels() に1行足す。
 */
public class DreamBlockStateProvider extends BaseModBlockStateProvider {

    public DreamBlockStateProvider(PackOutput output, ExistingFileHelper helper) {
        super(output, sugoinemui.MODID, "dream", helper);
    }

    @Override
    protected void registerStatesAndModels() {
        // 例: cubeAllWithItem(DreamBlocks.DREAM_STONE);
        cubeAllWithItem(DreamBlocks.DREAM_MUSHROOM_BLOCK);

        ResourceLocation texture = blockTexture(DreamBlocks.DREAM_MUSHROOM_BLOCK.get());
        stairsBlock(DreamBlocks.DREAM_MUSHROOM_STAIRS.get(), texture);
        slabBlock(DreamBlocks.DREAM_MUSHROOM_SLAB.get(), blockTexture(DreamBlocks.DREAM_MUSHROOM_BLOCK.get()), texture);
        // アイテムのモデル（階段・ハーフは自動では作られない）
        simpleBlockItem(DreamBlocks.DREAM_MUSHROOM_STAIRS.get(),
                new ModelFile.UncheckedModelFile(modLoc("block/dream_mushroom_stairs")));
        simpleBlockItem(DreamBlocks.DREAM_MUSHROOM_SLAB.get(),
                new ModelFile.UncheckedModelFile(modLoc("block/dream_mushroom_slab")));

        ModelFile stemLower = models()
                .withExistingParent("dream_mushroom_stem_bottom", ResourceLocation.withDefaultNamespace("block/cross"))
                .texture("cross", modLoc("block/dream_mushroom_stem_bottom"))
                .renderType("cutout");
        ModelFile stemUpper = models()
                .withExistingParent("dream_mushroom_stem_top", ResourceLocation.withDefaultNamespace("block/cross"))
                .texture("cross", modLoc("block/dream_mushroom_stem_top"))
                .renderType("cutout");

        getVariantBuilder(DreamBlocks.DREAM_MUSHROOM_STEM.get())
                .partialState().with(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER)
                .modelForState().modelFile(stemLower).addModel()
                .partialState().with(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER)
                .modelForState().modelFile(stemUpper).addModel();

        defaultBlockDisplayItem(
                DreamBlocks.DREAM_MUSHROOM_STEM,
                modLoc("block/dream_mushroom_stem_bottom")
        );

        ModelFile dreamMushroom = models()
                .withExistingParent("dream_mushroom", ResourceLocation.withDefaultNamespace("block/cross"))
                .texture("cross", modLoc("block/dream_mushroom"))
                .renderType("cutout");

        getVariantBuilder(DreamBlocks.DREAM_MUSHROOM.get())
                .forAllStates(state ->
                        ConfiguredModel.builder()
                                .modelFile(dreamMushroom)
                                .build()
                );

        itemModels()
                .getBuilder("dream_mushroom")
                .parent(new ModelFile.UncheckedModelFile(ResourceLocation.withDefaultNamespace("item/generated")))
                .texture("layer0", modLoc("block/dream_mushroom"));
    }

    protected void defaultBlockDisplayItem(DeferredBlock<?> block, ResourceLocation modelLocation) {
        ItemModelBuilder builder = itemModels()
                .getBuilder(block.getId().getPath())
                .parent(new ModelFile.UncheckedModelFile(modelLocation));
        applyDefaultBlockDisplay(builder);
    }

    protected ItemModelBuilder applyDefaultBlockDisplay(ItemModelBuilder builder) {
        return builder.transforms()
                .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND)
                .rotation(0, 45, 0)
                .scale(0.4F, 0.4F, 0.4F)
                .end()
                .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND)
                .rotation(0, -135, 0)
                .scale(0.4F, 0.4F, 0.4F)
                .end()
                .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND)
                .rotation(75, 45, 0)
                .translation(0.0F, 2.5F, 0.0F)
                .scale(0.375F, 0.375F, 0.375F)
                .end()
                .transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND)
                .rotation(75, 45, 0)
                .translation(0.0F, 2.5F, 0.0F)
                .scale(0.375F, 0.375F, 0.375F)
                .end()
                .transform(ItemDisplayContext.GROUND)
                .translation(0, 2, 0)
                .scale(0.25F, 0.25F, 0.25F)
                .end()
                .transform(ItemDisplayContext.FIXED)
                .scale(0.5F, 0.5F, 0.5F)
                .end()
                .transform(ItemDisplayContext.GUI)
                .rotation(30, -135, 0)
                .translation(0, 0, 0)
                .scale(0.625F, 0.625F, 0.625F)
                .end()
                .end();
    }
}

package dev.nemui.sugoi.dream.block.entity;

import dev.nemui.sugoi.sugoinemui;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class DreamBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, sugoinemui.MODID);

    // ここに追加
    // public static final Supplier<BlockEntityType<DreamStoneBlockEntity>> DREAM_STONE_BE =
    //          BLOCK_ENTITIES.register("dream_stone_be", () -> BlockEntityType.Builder.of(
    //                    DreamStoneBlockEntity::new, DreamBlocks.DREAM_STONE.get()).build(null));

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITIES.register(modEventBus);
    }
}

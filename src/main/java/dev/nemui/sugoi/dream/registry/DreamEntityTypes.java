package dev.nemui.sugoi.dream.registry;

import dev.nemui.sugoi.sugoinemui;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 【夢用】エンティティタイプのレジスタ。
 * エンティティを足したら、レンダラー登録(クライアント)と属性登録(EntityAttributeCreationEvent)も別途必要。
 */
public final class DreamEntityTypes {
    private DreamEntityTypes() {
    }

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, sugoinemui.MODID);

    // =====================================================================
    //  === エンティティ一覧(ここに足す) ===
    // =====================================================================

    // 例:
    // public static final DeferredHolder<EntityType<?>, EntityType<DreamWisp>> DREAM_WISP =
    //         ENTITY_TYPES.register("dream_wisp", () -> EntityType.Builder.of(DreamWisp::new, MobCategory.CREATURE)
    //                 .sized(0.6f, 0.8f).build("dream_wisp"));

    public static void register(IEventBus modEventBus) {
        ENTITY_TYPES.register(modEventBus);
    }
}

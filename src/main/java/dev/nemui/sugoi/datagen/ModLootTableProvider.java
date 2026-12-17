package dev.nemui.sugoi.datagen;

import dev.nemui.sugoi.dream.datagen.DreamBlockLootTableProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/**
 * ルートテーブルの生成(汎用 + 夢の共有プロバイダー)。編集不要。
 * <p>
 * LootTableProvider の getName() は final で、同名のプロバイダーは2つ登録できないため、
 * プロバイダーは1つにして、<b>サブプロバイダーを領域ごとに分けている</b>:
 * 汎用は {@link ModBlockLootTableProvider}、夢は {@link DreamBlockLootTableProvider}。
 * ドロップの定義は、それぞれ担当者が自分の側のクラスに書く。
 */
public class ModLootTableProvider extends LootTableProvider {

    public ModLootTableProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, Set.of(), List.of(
                new SubProviderEntry(ModBlockLootTableProvider::new, LootContextParamSets.BLOCK),
                new SubProviderEntry(DreamBlockLootTableProvider::new, LootContextParamSets.BLOCK)
        ), registries);
    }
}

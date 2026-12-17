package dev.nemui.sugoi.base;

import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.tags.TagKey;

/**
 * タグの書き込み口。タグ用プロバイダーの {@code this::tag} をそのまま渡せる。
 * <p>
 * 汎用側(ModTagEntries)と夢側(DreamTagEntries)が、同じタグプロバイダーに内容を足すために使う。
 * 使い方: {@code tags.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(DreamBlocks.X.get());}
 *
 * @param <T> Block または Item
 */
@FunctionalInterface
public interface TagCollector<T> {
    IntrinsicHolderTagsProvider.IntrinsicTagAppender<T> tag(TagKey<T> key);
}

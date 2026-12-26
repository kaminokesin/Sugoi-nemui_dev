package dev.nemui.sugoi.dream.structure;

import dev.nemui.sugoi.sugoinemui;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 【拡張ポイント④】構造物(.nbt)の登録所。登録は {@code DreamContent#registerStructures()} から行う。
 * 登録した id を、ルールの {@code .structure("id")} で指定すると、そのルールの条件(タグ・数値)が
 * 満たされた夢で構造物が生成される。
 */
public final class DreamStructureRegistry {
    private static final Map<String, DreamStructureSpec> SPECS = new LinkedHashMap<>();

    private DreamStructureRegistry() {
    }

    public static synchronized void register(DreamStructureSpec spec) {
        if (SPECS.putIfAbsent(spec.id(), spec) != null) {
            throw new IllegalArgumentException("構造物の id が重複しています: " + spec.id());
        }
        sugoinemui.LOGGER.info("[Dream] 構造物を登録しました: {} ({} piece)", spec.id(), spec.pieces().size());
    }

    @Nullable
    public static synchronized DreamStructureSpec find(String id) {
        return SPECS.get(id);
    }
}

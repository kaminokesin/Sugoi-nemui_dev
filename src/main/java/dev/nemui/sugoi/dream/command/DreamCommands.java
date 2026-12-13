package dev.nemui.sugoi.dream.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import dev.nemui.sugoi.dream.data.DreamData;
import dev.nemui.sugoi.dream.data.DreamEntry;
import dev.nemui.sugoi.dream.data.DreamIdentity;
import dev.nemui.sugoi.dream.registry.DreamTerrainRegistry;
import dev.nemui.sugoi.dream.status.DreamStatus;
import dev.nemui.sugoi.dream.status.DreamStatusParser;
import dev.nemui.sugoi.dream.world.DreamDimensionManager;
import dev.nemui.sugoi.dream.world.DreamSavedData;
import dev.nemui.sugoi.sugoinemui;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.CompoundTagArgument;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.List;
import java.util.UUID;

/**
 * デバッグ用コマンド。権限レベル2(OP)以上で使える。
 * <pre>
 * /sugoinemui test_dream &lt;terrainType&gt; &lt;baseTag&gt; [{オプション}]
 * /sugoinemui set_status &lt;夢ID&gt; {ステータス}
 * /sugoinemui list
 * /sugoinemui remove &lt;夢ID&gt;
 * /sugoinemui return
 * </pre>
 *
 * <h3>test_dream の書き方</h3>
 * <pre>
 * /sugoinemui test_dream floating_islands candy_land                                   ← {} 省略: chaos=0, special=0, sky=未指定
 * /sugoinemui test_dream floating_islands candy_land {chaos:50}                        ← 一部だけ(他はデフォルト0)
 * /sugoinemui test_dream floating_islands candy_land {sky:"cosmic_sky"}
 * /sugoinemui test_dream floating_islands candy_land {sky:"cosmic_sky",chaos:20,special:0}   ← 順序は自由
 * /sugoinemui test_dream floating_islands none {"カオス":30}                            ← タグなしは none / 日本語キーは "" で囲む
 * </pre>
 * {…} の解釈は {@link DreamOptions} が行う。<b>項目の追加はコマンド側の変更が不要</b>(DreamOptions に1行足すだけ)。
 *
 * <h3>夢の同一性</h3>
 * 夢IDは <b>地形・ベースタグ・数値ステータス(chaos/special/…)</b>から決まる({@link DreamIdentity})。
 * sky などは含まれないので、「sky だけ変えて同じコマンドをもう一度」実行すると、
 * <b>同じ夢ディメンションのまま sky だけが入れ替わる</b>。{…} に sky が無い場合は、保存済みの sky が維持される。
 */
@EventBusSubscriber(modid = sugoinemui.MODID)
public final class DreamCommands {
    private DreamCommands() {
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("sugoinemui")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("test_dream")
                        .then(Commands.argument("terrainType", StringArgumentType.word())
                                .suggests((c, b) -> SharedSuggestionProvider.suggest(DreamTerrainRegistry.ids(), b))
                                .then(Commands.argument("baseTag", StringArgumentType.word())
                                        .suggests((c, b) -> SharedSuggestionProvider.suggest(DreamOptions.SUGGESTED_BASE_TAGS, b))
                                        .executes(c -> testDream(c, null))
                                        .then(Commands.argument("options", CompoundTagArgument.compoundTag())
                                                .suggests((c, b) -> SharedSuggestionProvider.suggest(DreamOptions.optionSamples(), b))
                                                .executes(c -> testDream(c, CompoundTagArgument.getCompoundTag(c, "options")))))))
                .then(Commands.literal("set_status")
                        .then(Commands.argument("dreamId", UuidArgument.uuid())
                                .suggests((c, b) -> SharedSuggestionProvider.suggest(
                                        DreamSavedData.get(c.getSource().getServer()).ids().stream().map(UUID::toString), b))
                                .then(Commands.argument("status", CompoundTagArgument.compoundTag())
                                        .executes(DreamCommands::setStatus))))
                .then(Commands.literal("list").executes(DreamCommands::list))
                .then(Commands.literal("remove")
                        .then(Commands.argument("dreamId", UuidArgument.uuid())
                                .suggests((c, b) -> SharedSuggestionProvider.suggest(
                                        DreamSavedData.get(c.getSource().getServer()).ids().stream().map(UUID::toString), b))
                                .executes(DreamCommands::remove)))
                .then(Commands.literal("return").executes(DreamCommands::returnHome)));
    }

    private static int testDream(CommandContext<CommandSourceStack> ctx,
                                 net.minecraft.nbt.CompoundTag optionsTag) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        String terrain = StringArgumentType.getString(ctx, "terrainType");
        String baseTag = StringArgumentType.getString(ctx, "baseTag");

        if (!DreamTerrainRegistry.contains(terrain)) {
            throw error("未登録の terrainType です: " + terrain + " / 登録済み: " + DreamTerrainRegistry.ids());
        }

        // {…} を「夢の設計図(同一性に入る)」と「ステータス(sky など。同一性に入らない)」に分けて解釈する
        DreamOptions.Result parsed;
        try {
            parsed = DreamOptions.parse(terrain, baseTag, optionsTag);
        } catch (IllegalArgumentException e) {
            throw error(e.getMessage());
        }
        if (!parsed.unknownKeys().isEmpty()) {
            ctx.getSource().sendSystemMessage(Component.literal(
                    "※ 未知のキーは保存されますが、現在は何も起こしません: " + parsed.unknownKeys()));
        }
        DreamData data = parsed.data();
        DreamStatus status = parsed.status(); // null = 保存済みのステータスを変えない

        // 夢ID = 同一性(地形・ベースタグ・数値ステータス)のみから決まる。sky が違っても同じIDになる
        UUID dreamId = DreamIdentity.idOf(data);
        boolean existed = DreamSavedData.get(ctx.getSource().getServer()).find(dreamId).isPresent();

        DreamDimensionManager.teleportToDream(player, dreamId, data, status);

        DreamStatus now = DreamSavedData.get(ctx.getSource().getServer()).find(dreamId)
                .map(DreamEntry::status).orElse(DreamStatus.EMPTY);
        ctx.getSource().sendSuccess(() -> Component.literal(
                (existed ? "既存の夢へ移動しました: " : "夢を新規作成して移動しました: ") + dreamId
                        + " (" + data.describe() + ") 適用中ステータス=" + now.describe()), true);
        return 1;
    }

    private static int setStatus(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        UUID id = UuidArgument.getUuid(ctx, "dreamId");
        DreamStatus status = parseStatus(ctx, CompoundTagArgument.getCompoundTag(ctx, "status"));
        boolean ok = DreamDimensionManager.applyStatus(ctx.getSource().getServer(), id, status);
        if (!ok) throw error("該当する夢がありません: " + id);
        ctx.getSource().sendSuccess(() -> Component.literal("ステータスを更新しました(中にいるプレイヤーへ同期済み): " + status.describe()), true);
        return 1;
    }

    /**
     * SNBT を検証・正規化して DreamStatus にする。未知のキーは保持しつつ、チャットで知らせる。
     */
    private static DreamStatus parseStatus(CommandContext<CommandSourceStack> ctx,
                                           net.minecraft.nbt.CompoundTag tag) throws CommandSyntaxException {
        DreamStatus status;
        try {
            status = DreamStatusParser.parse(tag);
        } catch (IllegalArgumentException e) {
            throw error(e.getMessage());
        }
        List<String> unknown = DreamStatusParser.unknownKeys(status);
        if (!unknown.isEmpty()) {
            ctx.getSource().sendSystemMessage(Component.literal(
                    "※ 未知のキーは保存されますが、現在は何も起こしません: " + unknown));
        }
        return status;
    }

    private static CommandSyntaxException error(String message) {
        return new SimpleCommandExceptionType(Component.literal(message)).create();
    }

    private static int list(CommandContext<CommandSourceStack> ctx) {
        var server = ctx.getSource().getServer();
        var entries = DreamSavedData.get(server).entries();
        if (entries.isEmpty()) {
            ctx.getSource().sendSuccess(() -> Component.literal("生成済みの夢はありません"), false);
            return 0;
        }
        for (DreamEntry e : entries) {
            boolean loaded = DreamDimensionManager.find(server, e.id()).isPresent();
            ctx.getSource().sendSuccess(() -> Component.literal(
                    "- " + e.id() + (loaded ? " [ロード中] " : " [未ロード] ") + e.data().describe()
                            + " status=" + e.status().describe()), false);
        }
        return entries.size();
    }

    private static int remove(CommandContext<CommandSourceStack> ctx) {
        UUID id = UuidArgument.getUuid(ctx, "dreamId");
        boolean removed = DreamDimensionManager.remove(ctx.getSource().getServer(), id);
        ctx.getSource().sendSuccess(() -> Component.literal(removed ? "夢を削除しました: " + id : "該当する夢がありません: " + id), true);
        return removed ? 1 : 0;
    }

    private static int returnHome(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        DreamDimensionManager.evacuate(ctx.getSource().getPlayerOrException());
        return 1;
    }
}

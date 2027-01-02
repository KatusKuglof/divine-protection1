package com.divineprotection.command;

import com.divineprotection.ability.AbilityManager;
import com.divineprotection.player.AcquisitionNotifier;
import com.divineprotection.player.PlayerDataManager;
import com.divineprotection.protection.DivineProtection;
import com.divineprotection.protection.ModProtections;
import com.divineprotection.protection.ProtectionCategory;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.List;

/** /divineprotection. "list" is open to all; changing or viewing others needs permission level 2. */
public final class ProtectionCommands {
    private static final String KEY = "commands.divineprotection.";

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("divineprotection")
                .then(Commands.literal("list")
                        .executes(ctx -> list(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .requires(source -> source.hasPermission(2))
                                .executes(ctx -> list(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("activate")
                        .then(Commands.argument("protection", ResourceLocationArgument.id())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggestResource(
                                        PlayerDataManager.owned(ctx.getSource().getPlayerOrException()).stream()
                                                .filter(p -> p.categories().contains(ProtectionCategory.ACTIVE))
                                                .map(DivineProtection::id), builder))
                                .executes(ctx -> {
                                    ResourceLocation id = ResourceLocationArgument.getId(ctx, "protection");
                                    DivineProtection protection = ModProtections.REGISTRY.get(id);
                                    if (protection == null) {
                                        ctx.getSource().sendFailure(
                                                Component.translatable(KEY + "unknown", id.toString()));
                                        return 0;
                                    }
                                    return AbilityManager.activate(ctx.getSource().getPlayerOrException(),
                                            protection) ? 1 : 0;
                                })))
                .then(Commands.literal("grant")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("protection", ResourceLocationArgument.id())
                                        .suggests((ctx, builder) -> SharedSuggestionProvider.suggestResource(
                                                ModProtections.REGISTRY.keySet(), builder))
                                        .executes(ctx -> change(ctx, true)))))
                .then(Commands.literal("revoke")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("protection", ResourceLocationArgument.id())
                                        .suggests((ctx, builder) -> SharedSuggestionProvider.suggestResource(
                                                ModProtections.REGISTRY.keySet(), builder))
                                        .executes(ctx -> change(ctx, false)))))
                .then(Commands.literal("reset")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> {
                                    ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
                                    PlayerDataManager.reset(player);
                                    ctx.getSource().sendSuccess(() -> Component.translatable(
                                            KEY + "reset.success", player.getDisplayName()), true);
                                    return 1;
                                }))));
    }

    private static int list(CommandSourceStack source, ServerPlayer player) {
        List<DivineProtection> owned = PlayerDataManager.owned(player);
        source.sendSuccess(() -> Component.translatable(
                KEY + "list.header", player.getDisplayName(), owned.size()), false);
        for (DivineProtection protection : owned) {
            source.sendSuccess(() -> Component.literal("- ").append(protection.displayName()), false);
        }
        return owned.size();
    }

    private static int change(CommandContext<CommandSourceStack> ctx, boolean grant) throws CommandSyntaxException {
        CommandSourceStack source = ctx.getSource();
        ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
        ResourceLocation id = ResourceLocationArgument.getId(ctx, "protection");
        DivineProtection protection = ModProtections.REGISTRY.get(id);
        if (protection == null) {
            source.sendFailure(Component.translatable(KEY + "unknown", id.toString()));
            return 0;
        }

        boolean changed = grant
                ? PlayerDataManager.grant(player, protection)
                : PlayerDataManager.revoke(player, protection);
        if (!changed) {
            source.sendFailure(Component.translatable(KEY + (grant ? "grant.duplicate" : "revoke.missing"),
                    player.getDisplayName(), protection.displayName()));
            return 0;
        }

        if (grant) {
            AcquisitionNotifier.announce(player, protection);
        }
        source.sendSuccess(() -> Component.translatable(KEY + (grant ? "grant.success" : "revoke.success"),
                protection.displayName(), player.getDisplayName()), true);
        return 1;
    }

    private ProtectionCommands() {
    }
}

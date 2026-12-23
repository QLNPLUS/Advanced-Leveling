package daripher.autoleveling.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import daripher.autoleveling.AutoLevelingMod;
import daripher.autoleveling.saveddata.GlobalLevelingData;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = AutoLevelingMod.MOD_ID)
public class AutoLevelingCommands {
  @SubscribeEvent
  public static void onRegisterCommands(RegisterCommandsEvent event) {
    LiteralArgumentBuilder<CommandSourceStack> addGlobalLevelCommand =
        Commands.literal("autoleveling")
            .then(
                Commands.literal("level")
                    .then(
                        Commands.literal("add")
                            .then(
                                Commands.argument("value", IntegerArgument.integer())
                                    .executes(AutoLevelingCommands::executeAddLevelCommand))))
            .requires(
                Commands.hasPermission(
                    new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER)));
    event.getDispatcher().register(addGlobalLevelCommand);
    LiteralArgumentBuilder<CommandSourceStack> getGlobalLevelCommand =
        Commands.literal("autoleveling")
            .then(
                Commands.literal("level")
                    .then(
                        Commands.literal("get")
                            .executes(AutoLevelingCommands::executeGetLevelCommand)))
            .requires(
                Commands.hasPermission(
                    new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER)));
    event.getDispatcher().register(getGlobalLevelCommand);
  }

  private static int executeAddLevelCommand(CommandContext<CommandSourceStack> ctx) {
    MinecraftServer server = ctx.getSource().getServer();
    GlobalLevelingData globalLevelingData = GlobalLevelingData.get(server);
    Integer levelBonus = ctx.getArgument("value", Integer.class);
    int oldLevelBonus = globalLevelingData.getLevelBonus();
    globalLevelingData.setLevel(oldLevelBonus + levelBonus);
    return 1;
  }

  private static int executeGetLevelCommand(CommandContext<CommandSourceStack> ctx) {
    MinecraftServer server = ctx.getSource().getServer();
    GlobalLevelingData globalLevelingData = GlobalLevelingData.get(server);
    int levelBonus = globalLevelingData.getLevelBonus();
    ctx.getSource().sendSystemMessage(Component.literal("Global level bonus is " + levelBonus));
    return 1;
  }
}

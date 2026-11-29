package com.whackmod;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;

public class CommandWhack extends CommandBase {
    @Override
    public String getName() {
        return "whack";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/whack start | /whack stop";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return true;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        EntityPlayerMP player = getCommandSenderAsPlayer(sender);
        if (args.length > 0 && args[0].equalsIgnoreCase("stop")) {
            WhackHandler.stop(player);
        } else {
            WhackHandler.start(player);
        }
    }
}

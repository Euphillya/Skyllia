package fr.euphyllia.skyllia.commands.admin.subcommands;

import fr.euphyllia.skyllia.api.commands.SubCommandInterface;
import fr.euphyllia.skyllia.api.event.skyllia.SkylliaReloadEvent;
import fr.euphyllia.skyllia.configuration.ConfigLoader;
import fr.euphyllia.skyllia.utils.PermissionUtils;
import fr.euphyllia.skyllia.utils.PlayerUtils;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ReloadSubCommands implements SubCommandInterface {


    @Override
    public void onExecute(@NotNull final Plugin plugin, @NotNull final CommandSender sender, @NotNull final String[] args) {
        if (!PlayerUtils.hasPermission(sender, "skyllia.admins.commands.island.reload")) {
            ConfigLoader.language.sendMessage(sender, "island.player.permission-denied");
            return;
        }

        new SkylliaReloadEvent().callEvent();
        ConfigLoader.reloadConfigs();
        PermissionUtils.registerIslandTypePermissionsLater(plugin);
        ConfigLoader.permissionsV2.compileNow();
        ConfigLoader.islandFlags.compileNow();
        ConfigLoader.language.sendMessage(sender, "island.admin.reload");
    }

    @Override
    public @NotNull List<String> onTabComplete(@NotNull final Plugin plugin, @NotNull final CommandSender sender, @NotNull final String[] args) {
        return List.of();
    }
}

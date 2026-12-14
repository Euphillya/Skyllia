package fr.euphyllia.skyllia.utils;

import fr.euphyllia.skyllia.configuration.ConfigLoader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bukkit.Bukkit;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionDefault;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;

/**
 * Registers the permissions that cannot be declared in paper-plugin.yml
 * because they depend on the configuration.
 */
public final class PermissionUtils {

    private static final Logger logger = LogManager.getLogger(PermissionUtils.class);

    private static final String CREATE_ISLAND_TYPE_PERMISSION = "skyllia.island.command.create.";

    private PermissionUtils() {
    }

    public static void registerIslandTypePermissions() {
        final PluginManager pluginManager = Bukkit.getPluginManager();
        for (final String islandType : ConfigLoader.schematicManager.getIslandTypes()) {
            final String node = CREATE_ISLAND_TYPE_PERMISSION + islandType;
            if (pluginManager.getPermission(node) != null) continue;
            try {
                pluginManager.addPermission(new Permission(
                        node,
                        "Create an island of type " + islandType + " with /is create " + islandType,
                        PermissionDefault.TRUE
                ));
            } catch (final IllegalArgumentException exception) {
                // Already registered by another plugin in the meantime.
                logger.debug("Permission {} is already registered", node);
            }
        }
    }

    public static void registerIslandTypePermissionsLater(final Plugin plugin) {
        Bukkit.getGlobalRegionScheduler().execute(plugin, PermissionUtils::registerIslandTypePermissions);
    }
}

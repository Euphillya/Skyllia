package fr.euphyllia.skyllia.listeners;

import fr.euphyllia.skyllia.api.SkylliaAPI;
import fr.euphyllia.skyllia.api.configuration.WorldConfig;
import fr.euphyllia.skyllia.api.coordinate.RegionCoordinate;
import fr.euphyllia.skyllia.api.event.players.PlayerPrepareChangeWorldSkyblockEvent;
import fr.euphyllia.skyllia.api.skyblock.Island;
import fr.euphyllia.skyllia.api.utils.helper.RegionHelper;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.jetbrains.annotations.Nullable;

public class ListenersUtils {

    public static final int PORTAL_COOLDOWN_TICKS = 20;

    private ListenersUtils() {

    }

    /**
     * Checks whether the player is on portal cooldown.
     * <p>
     * If so, the cooldown is refreshed (the player is still inside a portal) and the
     * event is cancelled so the vanilla portal logic does not run either.
     *
     * @param player      the player inside the portal
     * @param cancellable the event to cancel when the player is on cooldown
     * @return {@code true} if the player must not be teleported now
     */
    public static boolean isOnPortalCooldown(final Player player, @Nullable final Cancellable cancellable) {
        if (player.getPortalCooldown() <= 0) return false;
        player.setPortalCooldown(PORTAL_COOLDOWN_TICKS);
        if (cancellable != null) cancellable.setCancelled(true);
        return true;
    }

    /**
     * Puts the player on portal cooldown, see {@link #PORTAL_COOLDOWN_TICKS}.
     *
     * @param player the player who just used (or is using) a portal
     */
    public static void applyPortalCooldown(final Player player) {
        player.setPortalCooldown(PORTAL_COOLDOWN_TICKS);
    }

    public static @Nullable Island checkChunkIsIsland(final int chunkX, final int chunkZ, final Cancellable cancellable) {
        final RegionCoordinate pos = RegionHelper.getRegionCoordinateFromChunk(chunkX, chunkZ);
        final Island island = SkylliaAPI.getIslandByRegion(pos);

        if (island == null) {
            cancellable.setCancelled(true);
        }
        return island;
    }


    public static void callPlayerPrepareChangeWorldSkyblockEvent(final Player player, final WorldConfig worldConfig, final PlayerPrepareChangeWorldSkyblockEvent.PortalType portalType, @Nullable final Cancellable cancellable) {
        if (cancellable != null) cancellable.setCancelled(true);
        applyPortalCooldown(player);
        new PlayerPrepareChangeWorldSkyblockEvent(player, worldConfig, portalType).callEvent();
    }


    public static boolean isBlockOutsideIsland(final Island island, final World world, final int blockX, final int blockY, final int blocZ, @Nullable final Cancellable cancellable) {
        final boolean outside = !island.isInside(world, blockX, blockY, blocZ);

        if (outside && cancellable != null) {
            cancellable.setCancelled(true);
        }

        return outside;
    }

    public static boolean isBlockOutsideIsland(final Island island, final Location location, @Nullable final Cancellable cancellable) {
        final boolean outside = !island.isInside(location);

        if (outside && cancellable != null) {
            cancellable.setCancelled(true);
        }

        return outside;
    }

    public static @Nullable Island islandAtBlock(final World world, final int bx, final int bz) {
        if (!SkylliaAPI.isWorldSkyblock(world.getName())) return null;
        return SkylliaAPI.getIslandByChunk(bx >> 4, bz >> 4);
    }

}

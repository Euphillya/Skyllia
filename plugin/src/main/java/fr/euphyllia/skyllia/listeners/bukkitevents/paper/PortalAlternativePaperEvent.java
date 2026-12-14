package fr.euphyllia.skyllia.listeners.bukkitevents.paper;

import fr.euphyllia.skyllia.api.SkylliaAPI;
import fr.euphyllia.skyllia.api.configuration.WorldConfig;
import fr.euphyllia.skyllia.api.event.players.PlayerPrepareChangeWorldSkyblockEvent;
import fr.euphyllia.skyllia.configuration.ConfigLoader;
import fr.euphyllia.skyllia.listeners.ListenersUtils;
import fr.euphyllia.skyllia.utils.PlayerUtils;
import io.papermc.paper.event.entity.EntityInsideBlockEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bukkit.GameMode;
import org.bukkit.GameRule;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PortalAlternativePaperEvent implements Listener {

    private final Logger logger = LogManager.getLogger(PortalAlternativePaperEvent.class);
    private static final int PORTAL_TIME_DECAY_PER_TICK = 4;
    private final Map<UUID, PortalWait> portalWaits = new ConcurrentHashMap<>();

    public PortalAlternativePaperEvent() {

    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onPlayerInsidePortal(final EntityInsideBlockEvent event) {
        if (event.getEntity() instanceof final Player player) {
            final Block block = event.getBlock();
            final World world = block.getWorld();
            if (!SkylliaAPI.isWorldSkyblock(world)) return;
            final Material blockType = block.getType();
            final WorldConfig worldConfig = ConfigLoader.worldManager.getWorldConfig(world.getName());
            if (blockType.equals(Material.NETHER_PORTAL)) {
                if (worldConfig.getPortalNether().equalsIgnoreCase(world.getName())) return;
                if (!PlayerUtils.hasPermission(player, "skyllia.use.portal.nether")) return;
                if (ListenersUtils.isOnPortalCooldown(player, event)) return;
                if (!hasWaitedInNetherPortal(player, world)) {
                    event.setCancelled(true);
                    return;
                }
                ListenersUtils.callPlayerPrepareChangeWorldSkyblockEvent(
                        player, worldConfig, PlayerPrepareChangeWorldSkyblockEvent.PortalType.NETHER, event
                );
            }
            if (blockType.equals(Material.END_PORTAL)) {
                if (worldConfig.getPortalEnd().equalsIgnoreCase(world.getName())) return;
                if (!PlayerUtils.hasPermission(player, "skyllia.use.portal.end")) return;
                if (ListenersUtils.isOnPortalCooldown(player, event)) return;
                ListenersUtils.callPlayerPrepareChangeWorldSkyblockEvent(
                        player, worldConfig, PlayerPrepareChangeWorldSkyblockEvent.PortalType.END, event
                );
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(final PlayerQuitEvent event) {
        portalWaits.remove(event.getPlayer().getUniqueId());
    }

    /**
     * Like vanilla, the player has to stay inside the Nether portal for the time set by the
     * gamerules {@code playersNetherPortalDefaultDelay} / {@code playersNetherPortalCreativeDelay}
     * of the world the portal is in (80 ticks / 1 tick by default) before being teleported.
     *
     * @param player the player inside the portal
     * @param world  the world of the portal
     * @return {@code true} if the player can be teleported now
     */
    private boolean hasWaitedInNetherPortal(final Player player, final World world) {
        final int requiredTicks = getNetherPortalDelay(player, world);
        final UUID playerId = player.getUniqueId();
        final int now = player.getTicksLived();

        PortalWait wait = portalWaits.get(playerId);
        if (wait == null || now < wait.lastTick) {
            wait = new PortalWait(now);
            portalWaits.put(playerId, wait);
        } else if (now != wait.lastTick) {
            final long ticksOutside = now - wait.lastTick - 1L;
            wait.ticksInside = (int) Math.max(0L, wait.ticksInside - ticksOutside * PORTAL_TIME_DECAY_PER_TICK) + 1;
            wait.lastTick = now;
        }

        if (wait.ticksInside >= requiredTicks) {
            portalWaits.remove(playerId);
            return true;
        }
        return false;
    }

    private int getNetherPortalDelay(final Player player, final World world) {
        final GameRule<Integer> rule = player.getGameMode() == GameMode.CREATIVE
                ? GameRule.PLAYERS_NETHER_PORTAL_CREATIVE_DELAY
                : GameRule.PLAYERS_NETHER_PORTAL_DEFAULT_DELAY;
        Integer delay = world.getGameRuleValue(rule);
        if (delay == null) delay = world.getGameRuleDefault(rule);
        return Math.max(1, delay == null ? 1 : delay);
    }

    private static final class PortalWait {
        private int lastTick;
        private int ticksInside;

        private PortalWait(final int tick) {
            this.lastTick = tick;
            this.ticksInside = 1;
        }
    }
}
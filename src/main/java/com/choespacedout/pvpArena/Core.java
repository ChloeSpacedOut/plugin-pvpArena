package com.choespacedout.pvpArena;

import com.destroystokyo.paper.event.server.ServerTickStartEvent;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BellRingEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.BoundingBox;

import java.util.*;

public final class Core extends JavaPlugin implements Listener {

    ArenaCache arenaCache;

    @Override
    public void onEnable() {

        Bukkit.getPluginManager().registerEvents(this,this);
        getConfig().options().copyDefaults();
        saveDefaultConfig();

        arenaCache = new ArenaCache(this);


    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    private List<UUID> checkCombatants(BoundingBox boundingBox, List<UUID> combatants, World arenaWorld) {
        List<UUID> activeCombatants = new ArrayList<>();
        for (int j = 0; j < combatants.size(); j++) {
            Player player = Bukkit.getPlayer(combatants.get(j));
            if (player == null) continue;
            World playerWorld = player.getWorld();

            if ((player.isOnline()) && boundingBox.contains(player.getLocation().toVector()) && playerWorld.equals(arenaWorld)) {
                activeCombatants.add(player.getUniqueId());
            }
        }
        return activeCombatants;
    }

    private List<UUID> getPlayersInArena(Arena arena) {
        World world = arena.getWorld();

        BoundingBox boundingBox = arena.getArenaJoinBoundingBox();

        Collection<Entity> entities = world.getNearbyEntities(boundingBox);
        return entities.stream()
                .filter(entity -> entity instanceof Player)
                .map(Entity::getUniqueId)
                .toList();
    }

    @EventHandler
    public void onBellRing(BellRingEvent e) {
        Entity bellRingEntity = e.getEntity();
        Location bellPos = e.getBlock().getLocation();

        World bellWorld = bellPos.getWorld();

        if (bellRingEntity == null) return;

        String arenaID =  bellPos.getBlockX() + "." + bellPos.getBlockY() + "." + bellPos.getBlockZ() + "&world=" + bellWorld.getName();
        Arena arena = arenaCache.getArena(arenaID);

        if (arena == null || arena.getIsFightActive()) return;

        BoundingBox boundingBox = arena.getArenaJoinBoundingBox();
        List<UUID> combatants = getPlayersInArena(arena);
        List<UUID> activeCombatants = checkCombatants(boundingBox,combatants,arena.getWorld());
        if (activeCombatants.size() > 1) {
            arena.startFight(bellRingEntity,bellPos, combatants);
        } else {
            bellRingEntity.sendRichMessage("<grey>Not enough players to start a fight!");
        }

    }

    private void kickFromArena(Player player, Location exitLocation) {
        System.out.println(player);
        player.teleport(exitLocation);
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_TELEPORT,1.0F,1.0F);
        player.sendRichMessage("<red>You may not enter the arena during combat!");
    }

    private void exitCombat(Player player) {
        player.playSound(player.getLocation(),Sound.ENTITY_VILLAGER_HURT,1.0F,1.0F);
        player.sendRichMessage("<red>You have been disqualified from combat!");
    }

    @EventHandler
    public void onServerTick(ServerTickStartEvent e) {
        HashMap<String,Arena> arenas = arenaCache.getAllArenas();
        for (int i = 0; i < arenas.size(); i++) {
            Arena arena = (Arena) arenas.values().toArray()[i];
            if (!arena.getIsFightActive()) continue;

            List<UUID> playersInArena = getPlayersInArena(arena);
            List<UUID> combatants = arena.getActiveCombatants();

            final Location exitLocation = arena.getExitLocation();

            playersInArena.stream()
                    .filter(uuid -> !combatants.contains(uuid))
                    .map(Bukkit::getPlayer)
                    .filter(Objects::nonNull)
                    .forEach(player -> kickFromArena(player,exitLocation));

            BoundingBox boundingBox = arena.getArenaExitBoundingBox();
            List<UUID> activeCombatants = checkCombatants(boundingBox,combatants,arena.getWorld());

            combatants.stream()
                    .filter(uuid -> !activeCombatants.contains(uuid))
                    .map(Bukkit::getPlayer)
                    .filter(Objects::nonNull)
                    .forEach(this::exitCombat);

            arena.setActiveCombatants(activeCombatants);

            if (activeCombatants.size() == 1) {
                arena.endFight(activeCombatants.getFirst());
            } else if (activeCombatants.size() < 1) {
                arena.endFight(null);
            }

        }
    }
}

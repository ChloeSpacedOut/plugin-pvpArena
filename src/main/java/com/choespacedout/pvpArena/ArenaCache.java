package com.choespacedout.pvpArena;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;

public class ArenaCache {
    private HashMap<String,Arena> arenaCache;

    private List<Double> coordinateFromConfig(ConfigurationSection configurationSection) {
        double x = configurationSection.getDouble("x");
        double y = configurationSection.getDouble("y");
        double z = configurationSection.getDouble("z");
        List<Double> coordinate = new ArrayList<>();
        coordinate.add(x);
        coordinate.add(y);
        coordinate.add(z);
        return coordinate;
    }

    private List<Float> rotationFromConfig(ConfigurationSection configurationSection) {
        double pitch = configurationSection.getDouble("pitch");
        double yaw = configurationSection.getDouble("yaw");
        List<Float> rotation = new ArrayList<>();
        rotation.add((float) pitch);
        rotation.add((float) yaw);
        return rotation;
    }

    private HashMap<String,Arena> cacheFromFile(Core pluginInstance) {
        HashMap<String,Arena> newArenaCache = new HashMap<>();
        FileConfiguration config = pluginInstance.getConfig();

        ConfigurationSection arenaListSection = config.getConfigurationSection("arenas");
        Set<String> arenas = arenaListSection.getKeys(false);
        List<String> arenaList = arenas.stream().toList();

        for (int i = 0; i < arenaList.size(); i++) {
            String arenaName = arenaList.get(i);
            ConfigurationSection arenaSection = arenaListSection.getConfigurationSection(arenaName);
            World world = Bukkit.getWorld(arenaSection.getString("world"));
            List<Double> bellPosition = coordinateFromConfig(arenaSection.getConfigurationSection("bellPosition"));
            List<Double> exitPosition = coordinateFromConfig(arenaSection.getConfigurationSection("exitTeleport.position"));
            List<Float> exitRotation = rotationFromConfig(arenaSection.getConfigurationSection("exitTeleport.rotation"));
            List<Double> arenaJoinAreaMin = coordinateFromConfig(arenaSection.getConfigurationSection("arenaJoinArea.min"));
            List<Double> arenaJoinAreaMax = coordinateFromConfig(arenaSection.getConfigurationSection("arenaJoinArea.max"));
            List<Double> arenaExitAreaMin = coordinateFromConfig(arenaSection.getConfigurationSection("arenaExitArea.min"));
            List<Double> arenaExitAreaMax = coordinateFromConfig(arenaSection.getConfigurationSection("arenaExitArea.max"));
            List<Double> doorOpenMin = coordinateFromConfig(arenaSection.getConfigurationSection("doorOpen.min"));
            List<Double> doorOpenMax = coordinateFromConfig(arenaSection.getConfigurationSection("doorOpen.max"));
            List<Double> doorClosedMin = coordinateFromConfig(arenaSection.getConfigurationSection("doorClosed.min"));
            List<Double> doorClosedMax = coordinateFromConfig(arenaSection.getConfigurationSection("doorClosed.max"));
            List<Double> doorTarget = coordinateFromConfig(arenaSection.getConfigurationSection("doorTarget"));

            String ID = bellPosition.get(0).intValue() + "." + bellPosition.get(1).intValue() + "." + bellPosition.get(2).intValue() + "&world=" + world.getName();

            Arena arena = new Arena(arenaName,world,exitPosition,exitRotation,arenaJoinAreaMin,arenaJoinAreaMax,arenaExitAreaMin,arenaExitAreaMax,doorOpenMin,doorOpenMax,doorClosedMin,doorClosedMax,doorTarget);
            newArenaCache.put(ID,arena);
        }

        return newArenaCache;
    }

    public ArenaCache(Core pluginInstance) {
        arenaCache = cacheFromFile(pluginInstance);
    }

    public Arena getArena(String ID) {
        return arenaCache.get(ID);
    }

    public HashMap<String,Arena> getAllArenas() {
        return arenaCache;
    }

}

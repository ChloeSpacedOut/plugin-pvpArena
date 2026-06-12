package com.choespacedout.pvpArena;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.structure.Mirror;
import org.bukkit.block.structure.StructureRotation;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.structure.Structure;
import org.bukkit.util.BoundingBox;

import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.UUID;

public class Arena {
    private final String name;
    private final World world;
    private final Location exitLocation;
    private final BoundingBox arenaJoinBoundingBox;
    private final BoundingBox arenaExitBoundingBox;
    private final Location doorOpenMin;
    private final Location doorOpenMax;
    private final Location doorClosedMin;
    private final Location doorClosedMax;
    private final Location doorTarget;

    private boolean isFightActive = false;
    private List<UUID> combatants;
    private List<UUID> activeCombatants;

    private BoundingBox areaToBoundingBox(List<Double> areaMin, List<Double> areaMax) {
        double xDistanceToCentre = (areaMax.get(0) - areaMin.get(0)) /2;
        double yDistanceToCentre = (areaMax.get(1) - areaMin.get(1)) /2;
        double zDistanceToCentre = (areaMax.get(2) - areaMin.get(2)) /2;

        BoundingBox boundingBox = new BoundingBox().expand(xDistanceToCentre, yDistanceToCentre, zDistanceToCentre);
        boundingBox.shift(areaMax.get(0) - xDistanceToCentre,areaMax.get(1) - yDistanceToCentre,areaMax.get(2) - zDistanceToCentre);
        return boundingBox;
    }

    public Arena(String newName, World newWorld, List<Double> exitPosition, List<Float> exitRotation, List<Double> arenaJoinAreaMin, List<Double> arenaJoinAreaMax, List<Double> arenaExitAreaMin, List<Double> arenaExitAreaMax, List<Double> newDoorOpenMin, List<Double> newDoorOpenMax, List<Double> newDoorClosedMin, List<Double> newDoorClosedMax, List<Double> newDoorTarget) {
        name = newName;
        world = newWorld;

       exitLocation = new Location(world,exitPosition.get(0),exitPosition.get(1),exitPosition.get(2),exitRotation.get(0),exitRotation.get(1));

        arenaJoinBoundingBox = areaToBoundingBox(arenaJoinAreaMin,arenaJoinAreaMax);
        arenaExitBoundingBox = areaToBoundingBox(arenaExitAreaMin,arenaExitAreaMax);

        doorClosedMin = new Location(world,newDoorClosedMin.get(0),newDoorClosedMin.get(1),newDoorClosedMin.get(2));
        doorClosedMax = new Location(world,newDoorClosedMax.get(0) + 1,newDoorClosedMax.get(1) + 1,newDoorClosedMax.get(2) + 1);
        doorOpenMin = new Location(world,newDoorOpenMin.get(0),newDoorOpenMin.get(1),newDoorOpenMin.get(2));
        doorOpenMax = new Location(world,newDoorOpenMax.get(0) + 1,newDoorOpenMax.get(1) + 1,newDoorOpenMax.get(2) + 1);
        doorTarget = new Location(world,newDoorTarget.get(0),newDoorTarget.get(1),newDoorTarget.get(2));

    }

    public Location getExitLocation() {
        return exitLocation;
    }

    public BoundingBox getArenaJoinBoundingBox() {
        return arenaJoinBoundingBox;
    }

    public BoundingBox getArenaExitBoundingBox() {
        return arenaExitBoundingBox;
    }

    public boolean getIsFightActive() {
        return isFightActive;
    }

    public World getWorld() {
        return world;
    }

    public List<UUID> getActiveCombatants() {
        return activeCombatants;
    }

    public void setActiveCombatants(List<UUID> newActiveCombatants) {
        activeCombatants = newActiveCombatants;
    }

    public void startFight(Entity bellRingEntity, Location bellPos, List<UUID> newCombatants) {

        isFightActive = true;
        combatants = newCombatants;
        activeCombatants = newCombatants;

        for (UUID combatant : combatants) {
            Player player = Bukkit.getPlayer(combatant);
            assert player != null;
            player.sendRichMessage("<red>" + bellRingEntity.getName() + " started a fight to the death! Get ready!");
            player.playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 1.0F, 1.0F);

        }

        world.playSound(bellPos, Sound.BLOCK_ANVIL_PLACE,1.0F,1.0F);

        Structure structure = Bukkit.getStructureManager().createStructure();
        structure.fill(doorClosedMin,doorClosedMax,false);
        structure.place(doorTarget,false, StructureRotation.NONE, Mirror.NONE,0,1.0F, new Random());
    }

    public void endFight(UUID winner) {

        if (winner != null) {
            for (UUID combatant : combatants) {
                Player player = Bukkit.getPlayer(combatant);
                if (player == null) continue;
                player.sendRichMessage("<green>" + Objects.requireNonNull(Bukkit.getPlayer(winner)).getName() + " won the fight!");
                player.playSound(player.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_BLAST, 1.0F, 1.0F);
            }
        }

        isFightActive = false;

        Structure structure = Bukkit.getStructureManager().createStructure();
        structure.fill(doorOpenMin,doorOpenMax,false);
        structure.place(doorTarget,false, StructureRotation.NONE, Mirror.NONE,0,1.0F, new Random());


    }



}

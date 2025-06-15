package fr.akiramc.bukkit.lootboxes.entity.animation;

import fr.akiramc.bukkit.lootboxes.LootboxHandler;
import fr.akiramc.bukkit.lootboxes.entity.LootboxEntity;
import fr.akiramc.bukkit.lootboxes.entity.LootboxPart;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.EulerAngle;
import org.bukkit.block.BlockFace;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class LootboxAnimation {

    private final LootboxHandler handler;

    public LootboxAnimation(LootboxHandler handler) {
        this.handler = handler;
    }

    public void startAnimation(LootboxEntity lootbox) {
        Collection<LootboxPart> upperLayer = lootbox.getUpperParts();
        List<LootboxPart> lootboxParts = new ArrayList<>();
        List<ArmorStand> armorStands = new ArrayList<>();
        List<BlockFace> blockFaces = new ArrayList<>();
        List<Location> startLocations = new ArrayList<>();

        // Récupérer les LootboxPart, ArmorStands, BlockFace et positions initiales
        Location center = lootbox.getCenter();
        upperLayer.forEach(part -> {
            lootboxParts.add(part);
            ArmorStand stand = part.fakeEntity().getBukkitEntity();
            armorStands.add(stand);
            blockFaces.add(part.blockFace());
            startLocations.add(stand.getLocation().clone());
        });
        if (armorStands.isEmpty()) {
            return;
        }

        // Définir la hauteur cible pour le couvercle
        double targetY = center.getY() + 0.8; // Hauteur uniforme, ajustable

        // Animation : ajustement de l'axe Y + ouverture sur 20 ticks
        int totalTicks = 20;
        double maxAngleDegrees = 45.0; // Angle d'ouverture

        new BukkitRunnable() {
            int tick = 0;

            @Override
            public void run() {
                if (tick >= totalTicks) {
                    cancel();
                    return; // Laisser les têtes ouvertes
                }

                // Progression linéaire
                double progress = (double) tick / totalTicks; // 0.0 à 1.0
                double angleDegrees = maxAngleDegrees * progress; // 0° à 45°
                double angleRadians = Math.toRadians(angleDegrees);

                // Mettre à jour chaque tête
                for (int i = 0; i < armorStands.size(); i++) {
                    LootboxPart lootboxPart = lootboxParts.get(i);
                    ArmorStand armorStand = armorStands.get(i);
                    BlockFace blockFace = blockFaces.get(i);
                    Location startLoc = startLocations.get(i);

                    // Interpoler uniquement l'axe Y
                    double newY = startLoc.getY() + (targetY - startLoc.getY()) * progress;
                    Location newLoc = new Location(
                            center.getWorld(),
                            startLoc.getX(), // Conserver x
                            newY,           // Nouvelle hauteur
                            startLoc.getZ()  // Conserver z
                    );

                    // Téléporter via BukkitFakeEntity
                    lootboxPart.fakeEntity().setLocation(newLoc);

                    // Appliquer la rotation
                    EulerAngle newPose;
                    switch (blockFace) {
                        case NORTH:
                            newPose = new EulerAngle(-angleRadians, 0, 0);
                            break;
                        case SOUTH:
                            newPose = new EulerAngle(angleRadians, 0, 0);
                            break;
                        case EAST:
                            newPose = new EulerAngle(0, 0, -angleRadians);
                            break;
                        case WEST:
                            newPose = new EulerAngle(0, 0, angleRadians);
                            break;
                        default:
                            newPose = new EulerAngle(0, 0, 0);
                            break;
                    }
                    armorStand.setHeadPose(newPose);

                    lootboxPart.fakeEntity().updateDataWatcher();
                }

                tick++;
            }
        }.runTaskTimer(handler.getEngine(), 0L, 1L);
    }
}
package fr.rhodless.bukkit.effect.entity.navigation.examiner;

import fr.rhodless.bukkit.effect.entity.navigation.VectorNode;
import fr.rhodless.bukkit.effect.entity.navigation.source.BlockSource;
import org.bukkit.Location;
 
public interface BlockExaminer {

    float getCost(BlockSource blockSource, VectorNode node);

    PassableState isPassable(BlockSource blockSource, VectorNode node, Location start, Location end);

    enum PassableState {

        IGNORE,
        PASSABLE,
        UNPASSABLE;

        public static PassableState fromBoolean(boolean flag) {
            return flag ? PASSABLE : UNPASSABLE;
        }
    }
}

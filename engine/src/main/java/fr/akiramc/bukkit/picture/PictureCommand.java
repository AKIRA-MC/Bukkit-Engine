package fr.akiramc.bukkit.picture;

import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.shared.rank.RankWeight;
import lombok.SneakyThrows;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;

import java.awt.*;
import java.awt.image.BufferedImage;


@MainCommand(names = "picture", displayName = "Picture", helpCommand = "help")
public class PictureCommand {

    @SneakyThrows
    @SubCommand(names = "paste", weight = RankWeight.ADMIN)
    public void paste(Player sender) {
        Location location = new Location(sender.getWorld(), -15, 168, 24);

        BufferedImage image = new BufferedImage(4 * 128, 6 * 128, 2);
        Graphics graphics = image.getGraphics();
        graphics.setColor(Color.WHITE);
        graphics.fillRect(0, 0, image.getWidth(), image.getHeight());
        graphics.dispose();

        PictureBuilder pictureBuilder = new PictureBuilder(image, location, BlockFace.EAST);
        pictureBuilder.build();
    }
}

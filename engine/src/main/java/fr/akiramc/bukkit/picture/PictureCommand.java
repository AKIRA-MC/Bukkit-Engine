package fr.akiramc.bukkit.picture;

import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.effect.entity.defaults.picture.PictureFakeEntity;
import fr.akiramc.bukkit.effect.entity.defaults.picture.defaults.TextAttribute;
import fr.akiramc.bukkit.effect.entity.defaults.picture.defaults.rect.RectAttribute;
import fr.akiramc.bukkit.effect.entity.defaults.picture.defaults.rect.RectType;
import fr.akiramc.shared.rank.RankWeight;
import lombok.SneakyThrows;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Random;

@MainCommand(names = "picture", displayName = "Picture", helpCommand = "help")
public class PictureCommand {

    private final Random RANDOM = new Random();

    private Picture picture;
    private PictureBuilder builder;

    @SneakyThrows
    @SubCommand(names = "paste", weight = RankWeight.ADMIN)
    public void paste(Player sender) {

        BufferedImage image = new BufferedImage(128, 128, 2);
        Graphics graphics = image.getGraphics();
        graphics.setColor(Color.BLACK);
        graphics.fillRect(0, 0, image.getWidth(), image.getHeight());
        graphics.dispose();

        this.builder = new PictureBuilder(image, sender.getLocation(), BlockFace.NORTH);

        int x = RANDOM.nextInt(8, 120);
        int y = RANDOM.nextInt(8,120);

        sender.sendMessage(x + " " + y);

        this.builder.attribute(new RectAttribute(x, y, 10, 10).color(Color.RED).type(RectType.FILLED).interaction(
                this::onInteract));
        builder.image(image);
        builder.build();
    }

    private void onInteract(PictureFakeEntity picture, Player player, boolean leftClick) {
        builder.clearAttributes();

        int x = RANDOM.nextInt(8, 120);
        int y = RANDOM.nextInt(8,120);

        player.sendMessage(x + " " + y);

        builder.attribute(new RectAttribute(x, y, 10, 10).color(Color.RED).type(RectType.FILLED).interaction(
                (pictureFakeEntity, player1, pictureFakeEntity1) -> {
                    player1.sendMessage("Clicked on the rectangle!");
                    onInteract(pictureFakeEntity, player1, pictureFakeEntity1);
                }));

        BufferedImage image = new BufferedImage(128, 128, 2);
        Graphics graphics = image.getGraphics();
        graphics.setColor(Color.BLACK);
        graphics.fillRect(0, 0, image.getWidth(), image.getHeight());
        graphics.dispose();

        builder.remove();
        builder.image(image);
        builder.build();
    }
}

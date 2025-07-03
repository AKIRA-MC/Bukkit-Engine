package fr.akiramc.bukkit.server.cosmetic.type.pet;

import fr.akiramc.bukkit.server.cosmetic.CosmeticConfig;
import fr.akiramc.bukkit.server.cosmetic.animation.Animation;
import fr.akiramc.bukkit.server.cosmetic.animation.AnimationTemplate;
import fr.akiramc.bukkit.server.cosmetic.animation.action.types.EquipmentAnimationAction;
import fr.akiramc.bukkit.server.cosmetic.animation.action.types.StartTimerAnimationAction;
import fr.akiramc.bukkit.server.cosmetic.animation.action.types.StatusAnimationAction;
import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationListener;
import fr.akiramc.bukkit.server.cosmetic.animation.event.BuiltinAnimationEvent;
import fr.akiramc.bukkit.server.cosmetic.animation.part.AnimationPart;
import fr.akiramc.bukkit.server.cosmetic.animation.part.ArmorStandPart;
import fr.akiramc.bukkit.server.cosmetic.animation.position.AnimationPosition;
import fr.akiramc.bukkit.server.cosmetic.animation.position.ArmorStandPosition;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.util.Vector;

@Getter
public class PetCosmeticConfig implements CosmeticConfig {

    private EntityType base;

    @Setter
    private double speed = 1;

    private AnimationTemplate template;

    public PetCosmeticConfig() {
    }

    public PetCosmeticConfig(EntityType base, AnimationTemplate template) {
        this.base = base;
        this.template = template;
    }

    @Override
    public void loadFromYml(ConfigurationSection section) {
        this.base = EntityType.valueOf(section.getString("base", "PIG").toUpperCase());
        this.speed = section.getDouble("speed", 1.0);

        ConfigurationSection templateSection = section.getConfigurationSection("template");
        if (templateSection != null) {
            this.template = new AnimationTemplate();
            this.template.loadFromYml(templateSection);
        }
    }

    @Override
    public void saveToYml(ConfigurationSection section) {
        section.set("base", base.name());
        section.set("speed", speed);

        ConfigurationSection templateSection = section.createSection("template");
        if (template != null) {
            template.saveToYml(templateSection);
        }
    }

    @Override
    public String toString() {
        return "PetCosmeticConfig{" +
                "base=" + base +
                ", speed=" + speed +
                ", template=" + template +
                '}';
    }

    public static AnimationTemplate squid() {

        Animation head = new Animation("head");

        int floatDelay = 30;
        head.registerPartMove(new AnimationPart("head_turning_side").setMove(ArmorStandPart.HEAD, new Vector(10, 15, 0), floatDelay));
        head.registerPartMove(new AnimationPart("head_turning_normal").setMove(ArmorStandPart.HEAD, new Vector(0, 0, 0), floatDelay));

        head.registerPosMove(new AnimationPosition("head_float_up").setMove(ArmorStandPosition.UP, 0.5).setDelay(floatDelay));
        head.registerPosMove(new AnimationPosition("head_float_down").setMove(ArmorStandPosition.DOWN, 0.5).setDelay(floatDelay));

        // Front legs
        Animation frontLegs = new Animation("front_legs");
        frontLegs.getOffset().setDistance(ArmorStandPosition.UP, 0.47).setDistance(ArmorStandPosition.FRONT, 0.07).setDistance(ArmorStandPosition.YAW, 180);

        frontLegs.registerPartMove(new AnimationPart("front_left_leg_turning_side_1").setMove(ArmorStandPart.RIGHT_LEG, new Vector(15, -45, 0), floatDelay));
        frontLegs.registerPartMove(new AnimationPart("front_right_leg_turning_side_1").setMove(ArmorStandPart.LEFT_LEG, new Vector(15, 45, 0), floatDelay));

        frontLegs.registerPartMove(new AnimationPart("front_left_leg_turning_side_2").setMove(ArmorStandPart.RIGHT_LEG, new Vector(0, -45, 0), floatDelay));
        frontLegs.registerPartMove(new AnimationPart("front_right_leg_turning_side_2").setMove(ArmorStandPart.LEFT_LEG, new Vector(0, 45, 0), floatDelay));

        frontLegs.registerPosMove(new AnimationPosition("front_legs_float_up").setMove(ArmorStandPosition.UP, 0.5).setDelay(floatDelay));
        frontLegs.registerPosMove(new AnimationPosition("front_legs_float_down").setMove(ArmorStandPosition.DOWN, 0.5).setDelay(floatDelay));

        // Back legs
        Animation backLegs = new Animation("back_legs");
        backLegs.getOffset().setDistance(ArmorStandPosition.UP, 0.47).setDistance(ArmorStandPosition.BACK, 0.05);

        backLegs.registerPosMove(new AnimationPosition("back_legs_float_up").setMove(ArmorStandPosition.UP, 0.5).setDelay(floatDelay));
        backLegs.registerPosMove(new AnimationPosition("back_legs_float_down").setMove(ArmorStandPosition.DOWN, 0.5).setDelay(floatDelay));

        backLegs.registerPartMove(new AnimationPart("back_left_leg_turning_side_1").setMove(ArmorStandPart.RIGHT_LEG, new Vector(15, -45, 0), floatDelay));
        backLegs.registerPartMove(new AnimationPart("back_right_leg_turning_side_1").setMove(ArmorStandPart.LEFT_LEG, new Vector(15, 45, 0), floatDelay));

        backLegs.registerPartMove(new AnimationPart("back_left_leg_turning_side_2").setMove(ArmorStandPart.RIGHT_LEG, new Vector(0, -45, 0), floatDelay));
        backLegs.registerPartMove(new AnimationPart("back_right_leg_turning_side_2").setMove(ArmorStandPart.LEFT_LEG, new Vector(0, 45, 0), floatDelay));

        return new AnimationTemplate()
                .addAnimation(head)
                .addAnimation(frontLegs)
                .addAnimation(backLegs)
                .addHolder("head")
                .addHolder("front_legs")
                .addHolder("back_legs")

                .addInit("head", "head")
                .addInit("front_legs", "front_legs")
                .addInit("back_legs", "back_legs")

                .addAction(new StatusAnimationAction("small_init").setSmall(true).setBasePlate(false))
                .addAction(new StartTimerAnimationAction("start_blink", "blinking", "head").setRepeat(1).setDelay(5))
                .addAction(new EquipmentAnimationAction("legs").setSlot(EquipmentSlot.LEGS).setDisplay(new ItemBuilder(Material.LEATHER_LEGGINGS).setLeatherArmorColor(Color.fromRGB(27299)).toItemStack()))
                .addAction(new EquipmentAnimationAction("boots").setSlot(EquipmentSlot.FEET).setDisplay(new ItemBuilder(Material.LEATHER_BOOTS).setLeatherArmorColor(Color.fromRGB(27299)).toItemStack()))
                .addAction(new EquipmentAnimationAction("head").setSlot(EquipmentSlot.HEAD).setDisplay(new ItemBuilder(Material.SKULL_ITEM, 1, (byte) 3).setTextureUrl("7223fa9dd0d5a48954875f16fff72e333a76ac88dc815c0e8ac9e08cb0bc0777").toItemStack()))
                .addAction(new EquipmentAnimationAction("blinking").setSlot(EquipmentSlot.HEAD).setDisplay(new ItemBuilder(Material.SKULL_ITEM, 1, (byte) 3).setTextureUrl("6103b769f11a751d1d68454b15bd79b5ce0d9ae8569f14b0945e7ff3d54852d5").toItemStack()))

                .addListener(new AnimationListener(BuiltinAnimationEvent.ANIMATION_START, "head").addAction("small_init").addAction("head"))
                .addListener(new AnimationListener(BuiltinAnimationEvent.PHASE_POS_START, "head_float_down").addAction("start_blink"))
                .addListener(new AnimationListener(BuiltinAnimationEvent.TIMER_START, "blinking").addAction("blinking"))
                .addListener(new AnimationListener(BuiltinAnimationEvent.TIMER_END, "blinking").addAction("head"))
                .addListener(new AnimationListener(BuiltinAnimationEvent.ANIMATION_START, "front_legs").addAction("small_init").addAction("legs").addAction("boots"))
                .addListener(new AnimationListener(BuiltinAnimationEvent.ANIMATION_START, "back_legs").addAction("small_init").addAction("legs").addAction("boots"))
                ;

    }

}

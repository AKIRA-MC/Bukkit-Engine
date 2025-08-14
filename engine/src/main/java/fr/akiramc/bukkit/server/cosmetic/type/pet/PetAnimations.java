package fr.akiramc.bukkit.server.cosmetic.type.pet;

import fr.akiramc.bukkit.server.cosmetic.animation.Animation;
import fr.akiramc.bukkit.server.cosmetic.animation.AnimationTemplate;
import fr.akiramc.bukkit.server.cosmetic.animation.action.types.EquipmentAnimationAction;
import fr.akiramc.bukkit.server.cosmetic.animation.action.types.ParticleAnimationAction;
import fr.akiramc.bukkit.server.cosmetic.animation.action.types.StartTimerAnimationAction;
import fr.akiramc.bukkit.server.cosmetic.animation.action.types.StatusAnimationAction;
import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationListener;
import fr.akiramc.bukkit.server.cosmetic.animation.event.BuiltinAnimationEvent;
import fr.akiramc.bukkit.server.cosmetic.animation.part.AnimationPart;
import fr.akiramc.bukkit.server.cosmetic.animation.part.ArmorStandPart;
import fr.akiramc.bukkit.server.cosmetic.animation.position.AnimationCoordinate;
import fr.akiramc.bukkit.server.cosmetic.animation.position.AnimationPosition;
import fr.akiramc.bukkit.server.cosmetic.animation.position.ArmorStandPosition;
import fr.akiramc.bukkit.server.cosmetic.data.ItemStackData;
import fr.akiramc.bukkit.server.cosmetic.data.ParticleData;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.bukkit.util.particle.ParticleEffect;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

public class PetAnimations {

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

    public static AnimationTemplate ghost() {

        int delay = 30;
        Animation animation = new Animation("ghost");
        animation.registerPartMove(new AnimationPart("head_left").setMove(ArmorStandPart.HEAD, new Vector(0, 0, 10), delay))
                .registerPartMove(new AnimationPart("head_right").setMove(ArmorStandPart.HEAD, new Vector(0, 0, -10), delay));
        animation.registerPartMove(new AnimationPart("body_left").setMove(ArmorStandPart.BODY, new Vector(10, 0, 0), delay))
                .registerPartMove(new AnimationPart("body_right").setMove(ArmorStandPart.BODY, new Vector(0, 0, 0), delay));

        animation.registerPosMove(new AnimationPosition("body_up").setMove(ArmorStandPosition.UP, 0.5).setDelay(delay))
                .registerPosMove(new AnimationPosition("body_down").setMove(ArmorStandPosition.DOWN, 0.5).setDelay(delay));

        return new AnimationTemplate()
                .addAnimation(animation)

                .addInit(animation, "ghost")
                .addHolder("ghost")

                .addAction(new StatusAnimationAction("setup_state").setSmall(true).setVisible(false))
                .addAction(new EquipmentAnimationAction("setup_head").setSlot(EquipmentSlot.HEAD).setDisplay(new ItemStackData(Material.SKULL_ITEM, (byte) 3).setTextureUrl("11ebb019a17979aaf9289001021f5f6a4d90ed5faae4d420c52d330b35ac62d9").toItemStack()))
                .addAction(new EquipmentAnimationAction("setup_chest").setSlot(EquipmentSlot.CHEST).setDisplay(new ItemStack(Material.IRON_CHESTPLATE)))
                .addAction(new ParticleAnimationAction("bottle").setRelativeAs(true).setDistance(ArmorStandPosition.UP, 0.5).setData(new ParticleData(ParticleEffect.SPELL_MOB_AMBIENT).setAmount(1).setColor(Color.fromRGB(1, 1, 1))))

                .addListener(new AnimationListener(BuiltinAnimationEvent.ANIMATION_START, "ghost").addAction("setup_state").addAction("setup_head").addAction("setup_chest"))
                .addListener(new AnimationListener(BuiltinAnimationEvent.PHASE_PART_START, "head_left")
                        .addAction("bottle")
                        .addAction("bottle")
                        .addAction("bottle")
                        .addAction("bottle")
                        .addAction("bottle")
                )
                ;
    }

}

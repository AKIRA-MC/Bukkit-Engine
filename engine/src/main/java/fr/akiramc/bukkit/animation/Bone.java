package fr.akiramc.bukkit.animation;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class Bone {
    private BodyPart head = new BodyPart();
    private BodyPart body = new BodyPart();

    private BodyPart leftArm = new BodyPart();
    private BodyPart rightArm = new BodyPart();

    private BodyPart leftLeg = new BodyPart();
    private BodyPart rightLeg = new BodyPart();

    private BodyPart base = new BodyPart();
}
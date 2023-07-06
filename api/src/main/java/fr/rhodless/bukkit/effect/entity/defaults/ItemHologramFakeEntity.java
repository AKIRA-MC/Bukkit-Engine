package fr.rhodless.bukkit.effect.entity.defaults;

import fr.rhodless.bukkit.effect.entity.FakeEntity;
import org.bukkit.util.Vector;

/**
 * Represents a fake entity of an item with a hologram effect. This interface extends the FakeEntity interface.
 * It provides methods to get and set the scale, rotation offset, rotation, and to perform rotations on the entity.
 * It also includes an enum with Size options to define the size of the hologram.
 */

/*
 * This file is part of Akira.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public interface ItemHologramFakeEntity extends FakeEntity {

    /**
     * Retrieves the scale value of the current instance.
     *
     * @return the scale value as a double.
     */
    double getScale();

    /**
     * Returns the vector representing the rotation offset of this object.
     * The offset is with respect to the object's original rotation and is used
     * for calculating the object's final rotation.
     *
     * @return the rotation offset vector
     */
    Vector getRotationOffset();

    /**
     * Sets the rotation offset for an object in 3D space.
     *
     * @param x the amount to offset rotation in the x-axis
     * @param y the amount to offset rotation in the y-axis
     * @param z the amount to offset rotation in the z-axis
     */
    void setRotationOffset(double x, double y, double z);

    /**
     * Retrieves the rotation of the object in a Vector form.
     * The returned Vector contains the orientation in radians along each axis:
     * x-axis, y-axis, and z-axis, in that order.
     *
     * @return a Vector representing the rotation of the object along each axis in radians
     */
    Vector getRotation();

    /**
     * Sets the rotation of an object in three dimensions using yaw, pitch, and roll angles.
     *
     * @param yaw The yaw angle in degrees for the rotation of the object around the Y axis.
     * @param pitch The pitch angle in degrees for the rotation of the object around the X axis.
     * @param roll The roll angle in degrees for the rotation of the object around the Z axis.
     */
    void setRotation(double yaw, double pitch, double roll);

    /**
     * Rotates an object around its x, y and z axes by adjusting the yaw, pitch and roll angles.
     *
     * @param yaw the angle to rotate around the y-axis, in degrees. Positive values indicate counter-clockwise rotation.
     * @param pitch the angle to rotate around the x-axis, in degrees. Positive values indicate upward rotation.
     * @param roll the angle to rotate around the z-axis, in degrees. Positive values indicate counter-clockwise rotation.
     */
    void rotate(double yaw, double pitch, double roll);

    /**
     * Updates the rotation of the object.
     */
    void updateRotation();

    enum Size {

        NORMAL,
        MEDIUM,
        HALF,
        SMALL
    }
}

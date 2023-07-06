package fr.rhodless.bukkit.effect.entity.defaults;

import fr.rhodless.bukkit.effect.entity.FakeEntity;

/*
 * This file is part of Akira.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public interface HologramFakeEntity extends FakeEntity {

    String getText();

    void setText(String text);
}

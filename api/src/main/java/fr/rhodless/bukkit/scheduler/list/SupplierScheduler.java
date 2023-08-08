package fr.rhodless.bukkit.scheduler.list;

import fr.rhodless.bukkit.scheduler.AbstractScheduler;
import fr.rhodless.bukkit.scheduler.Scheduler;

import java.util.function.Supplier;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class SupplierScheduler extends AbstractScheduler {
    private final Supplier<Boolean> canceler;
    private final Runnable onFinish;

    public SupplierScheduler(Supplier<Boolean> canceler) {
        this.canceler = canceler;
        this.onFinish = null;
    }

    public SupplierScheduler(Supplier<Boolean> canceler, Runnable onFinish) {
        this.canceler = canceler;
        this.onFinish = onFinish;
    }

    public Supplier<Boolean> getCanceler() {
        return canceler;
    }

    @Override
    public boolean onTick(Scheduler scheduler) {
        if (this.canceler.get()) {
            if (this.onFinish != null) {
                this.onFinish.run();
            }
            return false;
        }

        return true;
    }
}

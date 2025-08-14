package fr.akiramc.bukkit.server.cosmetic.type.mount.creator;

import net.minecraft.server.v1_8_R3.*;
import org.bukkit.craftbukkit.v1_8_R3.TrigMath;
import org.bukkit.craftbukkit.v1_8_R3.event.CraftEventFactory;

class MinecartMount extends EntityMinecartRideable implements MountEntity {

    // Magic values from EntityLiving

    public int at;
    public float az;
    public float aA;
    public float aB;
    public float aC;
    public float aI;
    public float aJ;
    public float aK;
    public float aL;
    public float aM = 0.02F;
    public float aZ;
    public float ba;
    protected float aR;
    protected float aS;
    protected float aT;
    private float bm;

    private int datawatcher9;

    // MountEntity

    private boolean flyable;
    private boolean sneaking;

    private double speed;
    private double jump;
    private float stepAssist;
    private boolean followPitch;

    public MinecartMount(World world) {
        super(world);
    }

    // MountEntity

    @Override
    public float getStepAssist() {
        return stepAssist;
    }

    @Override
    public void setStepAssist(float stepAssist) {
        this.stepAssist = stepAssist;
    }

    @Override
    public double getJump() {
        return jump;
    }

    @Override
    public void setJump(double jump) {
        this.jump = jump;
    }

    @Override
    public double getSpeed() {
        return speed;
    }

    @Override
    public void setSpeed(double speed) {
        this.speed = speed;
    }

    @Override
    public boolean isSneaking() {
        return sneaking;
    }

    @Override
    public void setSneaking(boolean sneaking) {
        this.sneaking = sneaking;
    }

    @Override
    public boolean isFlyable() {
        return flyable;
    }

    @Override
    public void setFlyable(boolean flyable) {
        this.flyable = flyable;
    }

    @Override
    public boolean isFollowPitch() {
        return followPitch;
    }

    @Override
    public void setFollowPitch(boolean followPitch) {
        this.followPitch = followPitch;
    }

    // EntityLiving

    @Override
    public boolean e(EntityHuman entityHuman) {
        return false;
    }

    public void g(float sideMot, float forMot) {

        Entity firstPassenger = this.passenger;
        if (firstPassenger == null || firstPassenger == this) return;

        //this.pitch = 0; //-this.passenger.pitch;
        if (this.isFollowPitch())
            this.pitch = -firstPassenger.pitch;
        else
            this.pitch = 0;

        this.lastYaw = this.yaw = firstPassenger.yaw + 90;
        this.setYawPitch(this.yaw, this.pitch);
        this.aK = this.aI = this.yaw;

        this.S = this.stepAssist;

        sideMot = ((EntityLiving) this.passenger).aZ;
        forMot = ((EntityLiving) this.passenger).ba;

        if (forMot < 0.0F)
            forMot *= (float) speed;

        sideMot *= (float) speed;

        /*if (jump && !onGround) {

            this.motY = this.jump;

        } else {
            this.motY = sneaking ? -MountEntity.JUMP : 0;
            if (sneaking) sneaking = false;
        }*/

        try {

            boolean jumping = MountInterceptor.JUMP_FIELD.getBoolean(firstPassenger);
            if (!this.isFlyable()) {

                if (jumping && this.onGround)
                    this.motY = this.getJump();

            } else {

                this.motY = this.isSneaking() ? -MountEntity.JUMP : jumping ? MountEntity.JUMP : 0;
                if (this.isSneaking())
                    this.setSneaking(false);

            }

        } catch (IllegalArgumentException | IllegalAccessException e) {
            e.printStackTrace();
        }

        this.bm = (float) this.speed;
        superg(sideMot, forMot);

    }

    @Override
    public boolean damageEntity(DamageSource damagesource, float f) {
        if ((!this.world.isClientSide) && (!this.dead)) {
            if (isInvulnerable(damagesource))
                return false;
            CraftEventFactory.handleNonLivingEntityDamageEvent(this, damagesource, 0);
        }
        return true;
    }

    @Override
    public void collide(Entity entity) {

    }

    @Override
    public void t_() {
        K();
        if (!this.world.isClientSide) {
            int i = this.datawatcher9;
            if (i > 0) {
                if (this.at <= 0) {
                    this.at = (20 * (30 - i));
                }
                this.at -= 1;
                if (this.at <= 0)
                    this.datawatcher9 = i - 1;

            }
        }
        entityLivingM();
        double d0 = this.locX - this.lastX;
        double d1 = this.locZ - this.lastZ;
        float f = (float) (d0 * d0 + d1 * d1);
        float f1 = this.aI;
        float f2 = 0.0F;

        this.aR = this.aS;
        float f3 = 0.0F;
        if (f > 0.0025000002F) {
            f3 = 1.0F;
            f2 = (float) Math.sqrt(f) * 3.0F;

            f1 = (float) TrigMath.atan2(d1, d0) * 180.0F / 3.1415927F - 90.0F;
        }
        if (this.az > 0.0F) {
            f1 = this.yaw;
        }
        if (!this.onGround) {
            f3 = 0.0F;
        }
        this.aS += (f3 - this.aS) * 0.3F;
        this.world.methodProfiler.a("headTurn");
        f2 = h(f1, f2);
        this.world.methodProfiler.b();
        this.world.methodProfiler.a("rangeChecks");
        while (this.yaw - this.lastYaw < -180.0F) {
            this.lastYaw -= 360.0F;
        }
        while (this.yaw - this.lastYaw >= 180.0F) {
            this.lastYaw += 360.0F;
        }
        while (this.aI - this.aJ < -180.0F) {
            this.aJ -= 360.0F;
        }
        while (this.aI - this.aJ >= 180.0F) {
            this.aJ += 360.0F;
        }
        while (this.pitch - this.lastPitch < -180.0F) {
            this.lastPitch -= 360.0F;
        }
        while (this.pitch - this.lastPitch >= 180.0F) {
            this.lastPitch += 360.0F;
        }
        while (this.aK - this.aL < -180.0F) {
            this.aL -= 360.0F;
        }
        while (this.aK - this.aL >= 180.0F) {
            this.aL += 360.0F;
        }
        this.world.methodProfiler.b();
        this.aT += f2;
    }

    private float h(float f, float f1) {
        float f2 = MathHelper.g(f - this.aI);

        this.aI += f2 * 0.3F;
        float f3 = MathHelper.g(this.yaw - this.aI);
        boolean flag = (f3 < -90.0F) || (f3 >= 90.0F);
        if (f3 < -75.0F) {
            f3 = -75.0F;
        }
        if (f3 >= 75.0F) {
            f3 = 75.0F;
        }
        this.aI = (this.yaw - f3);
        if (f3 * f3 > 2500.0F) {
            this.aI += f3 * 0.2F;
        }
        if (flag) {
            f1 *= -1.0F;
        }
        return f1;
    }

    private void entityLivingM() {
        g(this.aZ, this.ba);
    }

    protected void superg(float f, float f1) {
        if (V()) {
            double d0 = this.locY;
            float f3 = 0.8F;
            float f4 = 0.02F;
            float f2 = EnchantmentManager.b(this);
            if (f2 > 3.0F) {
                f2 = 3.0F;
            }
            if (!this.onGround) {
                f2 *= 0.5F;
            }
            if (f2 > 0.0F) {
                f3 += (0.54600006F - f3) * f2 / 3.0F;
                f4 += (this.bm - f4) * f2 / 3.0F;
            }
            a(f, f1, f4);
            move(this.motX, this.motY, this.motZ);
            this.motX *= f3;
            this.motY *= 0.800000011920929D;
            this.motZ *= f3;
            this.motY -= 0.02D;
            if ((this.positionChanged) && (c(this.motX, this.motY + 0.6000000238418579D - this.locY + d0, this.motZ))) {
                this.motY = 0.30000001192092896D;
            }
        } else if (ab()) {
            double d0 = this.locY;
            a(f, f1, 0.02F);
            move(this.motX, this.motY, this.motZ);
            this.motX *= 0.5D;
            this.motY *= 0.5D;
            this.motZ *= 0.5D;
            this.motY -= 0.02D;
            if ((this.positionChanged) && (c(this.motX, this.motY + 0.6000000238418579D - this.locY + d0, this.motZ))) {
                this.motY = 0.30000001192092896D;
            }
        } else {
            float f5 = 0.91F;
            if (this.onGround) {
                f5 = this.world.getType(new BlockPosition(MathHelper.floor(this.locX), MathHelper.floor(getBoundingBox().b) - 1, MathHelper.floor(this.locZ))).getBlock().frictionFactor * 0.91F;
            }
            float f6 = 0.16277136F / (f5 * f5 * f5);
            float f3;
            if (this.onGround) {
                f3 = this.bm * f6;
            } else {
                f3 = this.aM;
            }
            a(f, f1, f3);
            f5 = 0.91F;
            if (this.onGround) {
                f5 = this.world.getType(new BlockPosition(MathHelper.floor(this.locX), MathHelper.floor(getBoundingBox().b) - 1, MathHelper.floor(this.locZ))).getBlock().frictionFactor * 0.91F;
            }
            if (k_()) {
                float f4 = 0.15F;
                this.motX = MathHelper.a(this.motX, -f4, f4);
                this.motZ = MathHelper.a(this.motZ, -f4, f4);
                this.fallDistance = 0.0F;
                if (this.motY < -0.15D) {
                    this.motY = -0.15D;
                }
            }
            move(this.motX, this.motY, this.motZ);
            if ((this.positionChanged) && (k_())) {
                this.motY = 0.2D;
            }
            if ((this.world.isClientSide) && ((!this.world.isLoaded(new BlockPosition((int) this.locX, 0, (int) this.locZ))) || (!this.world.getChunkAtWorldCoords(new BlockPosition((int) this.locX, 0, (int) this.locZ)).o()))) {
                if (this.locY > 0.0D) {
                    this.motY = -0.1D;
                } else {
                    this.motY = 0.0D;
                }
            } else {
                this.motY -= 0.08D;
            }
            this.motY *= 0.9800000190734863D;
            this.motX *= f5;
            this.motZ *= f5;
        }
        this.aA = this.aB;
        double d0 = this.locX - this.lastX;
        double d1 = this.locZ - this.lastZ;

        float f2 = MathHelper.sqrt(d0 * d0 + d1 * d1) * 4.0F;
        if (f2 > 1.0F) {
            f2 = 1.0F;
        }
        this.aB += (f2 - this.aB) * 0.4F;
        this.aC += this.aB;
    }

    private boolean k_() {
        int i = MathHelper.floor(this.locX);
        int j = MathHelper.floor(getBoundingBox().b);
        int k = MathHelper.floor(this.locZ);
        Block block = this.world.getType(new BlockPosition(i, j, k)).getBlock();

        return ((block == Blocks.LADDER) || (block == Blocks.VINE));
    }

    @Override
    public void aA() {
        this.H = true;
        this.fallDistance = 0;
    }

}
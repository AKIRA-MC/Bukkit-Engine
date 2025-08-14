package fr.akiramc.bukkit.server.cosmetic.type.mount.creator;

import net.bytebuddy.implementation.bind.annotation.*;
import net.minecraft.server.v1_8_R3.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class MountInterceptor {

    public static final Field JUMP_FIELD;

    static {
        try {
            JUMP_FIELD = EntityLiving.class.getDeclaredField("aY");
            JUMP_FIELD.setAccessible(true);
        } catch (NoSuchFieldException e) {
            throw new RuntimeException(e);
        }
    }

    @RuntimeType
    public Object intercept(@SuperMethod Method superMethod, @Origin Method method, @This Object entityObj, @AllArguments Object[] args) throws Exception {

        if(!(entityObj instanceof EntityLiving living))
            return superMethod.invoke(entityObj, args);

        if(method.getName().equals("g") && superMethod.getParameterCount() == 2
            && superMethod.getParameterTypes()[0] == float.class && superMethod.getParameterTypes()[1] == float.class) {
                return g(superMethod, entityObj, args, living);
        }

        if(method.getName().equals("E") && superMethod.getParameterCount() == 0) {
            return E(living);
        }

        if(method.getName().equals("m") && superMethod.getParameterCount() == 0) {
            m(living);
        }

        return superMethod.invoke(entityObj, args);
    }

    private Object E(EntityLiving living){
        return null;
    }

    private void m(EntityLiving entityLiving) {
        if(entityLiving instanceof EntityGuardian guardian) {
            guardian.inWater = true;
            guardian.onGround = false;
        }
    }

    private boolean cp(EntityLiving entityLiving) {
        return false;
    }

    public Object g(Method superMethod, Object entityObj, Object[] args, EntityLiving entity) throws Exception {

        float f = (float) args[0];
        float f1 = (float) args[1];

        Entity firstPassenger = entity.passenger;
        if (firstPassenger == null || firstPassenger == entity)
            return null;

        if (firstPassenger instanceof EntityLiving) {
            entity.lastYaw = entity.yaw = firstPassenger.yaw;
            
            if(!(entity instanceof MountEntity mount) || mount.isFollowPitch())
                entity.pitch = firstPassenger.pitch * 0.5F;
            else
                entity.pitch = 0;

            setYawPitch(entity, entity.yaw, entity.pitch);
            entity.aK = entity.aI = entity.yaw;
            f = ((EntityLiving) firstPassenger).aZ * 0.5F;
            f1 = ((EntityLiving) firstPassenger).ba;

            if (f1 <= 0.0F) {
                f1 *= 0.25F;
            }

            try {

                boolean jumping = JUMP_FIELD.getBoolean(firstPassenger);
                if (!(entity instanceof MountEntity mountEntity) || (!mountEntity.isFlyable())) {

                    if (jumping && entity.onGround) {

                        entity.motY = (entity instanceof MountEntity mount) ? mount.getJump() : MountEntity.JUMP;
                        /* Jump make the entity move forward
                        if (f1 > 0.0F) {
                            float f2 = MathHelper.sin(entity.yaw * 3.141593F / 180.0F);
                            float f3 = MathHelper.cos(entity.yaw * 3.141593F / 180.0F);

                            entity.motX += -0.4F * f2 * entity.br();
                            entity.motZ += 0.4F * f3 * entity.br();
                        }*/

                    }

                } else {

                    entity.motY = mountEntity.isSneaking() ? -MountEntity.JUMP : jumping ? MountEntity.JUMP : 0;
                    if(mountEntity.isSneaking())
                        mountEntity.setSneaking(false);

                }

            } catch (IllegalArgumentException | IllegalAccessException e) {
                e.printStackTrace();
            }

            entity.S = entity instanceof MountEntity mount ? mount.getStepAssist() : 1;
            entity.aM = entity.bI() * 0.1F;
            if (!entity.world.isClientSide) {
                entity.k(entity instanceof MountEntity mount ? (float) mount.getSpeed() : (float) MountEntity.SPEED);
                //entity.k((float) entity.getAttributeInstance(GenericAttributes.MOVEMENT_SPEED).getValue());
                superMethod.invoke(entityObj, f, f1);
            }

            entity.aA = entity.aB;
            double d0 = entity.locX - entity.lastX;
            double d1 = entity.locZ - entity.lastZ;
            float f4 = MathHelper.sqrt(d0 * d0 + d1 * d1) * 4.0F;
            if (f4 > 1.0F)
                f4 = 1.0F;

            entity.aB += (f4 - entity.aB) * 0.4F;
            entity.aC += entity.aB;
        } else {
            entity.S = 0.5F;
            entity.aM = 0.02F;
            superMethod.invoke(entityObj, f, f1);
        }

        return null;
    }

    private static void setYawPitch(Entity entityLiving, float yaw, float pitch) {
        entityLiving.yaw = yaw % 360.0F;
        entityLiving.pitch = pitch % 360.0F;
    }

}
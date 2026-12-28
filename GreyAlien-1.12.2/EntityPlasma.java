package ru.greyalien;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

public class EntityPlasma extends EntityThrowable {
    public EntityPlasma(World world) {
        super(world);
    }

    public EntityPlasma(World world, EntityLivingBase shooter) {
        super(world, shooter);
    }

    @Override
    protected float getGravityVelocity() {
        return 0.0F;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!world.isRemote && ticksExisted > 60) {
            setDead();
        }
    }

    @Override
    protected void onImpact(RayTraceResult hit) {
        if (world.isRemote || (hit.entityHit != null && hit.entityHit == getThrower())) {
            return;
        }
        if (hit.entityHit != null) {
            hit.entityHit.attackEntityFrom(DamageSource.causeThrownDamage(this, getThrower()), 10.0F);
            hit.entityHit.setFire(3);
        }
        setDead();
    }
}

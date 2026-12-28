package ru.greyalien;

import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

public class EntityUfo extends Entity {
    private static final DataParameter<Boolean> BEAM =
            EntityDataManager.createKey(EntityUfo.class, DataSerializers.BOOLEAN);
    private String owner = "";

    public EntityUfo(World world) {
        super(world);
        setSize(4.0F, 1.5F);
        setNoGravity(true);
        ignoreFrustumCheck = true;
    }

    public boolean isBeamOn() {
        return dataManager.get(BEAM);
    }

    public void toggleBeam() {
        dataManager.set(BEAM, !isBeamOn());
        world.playSound(null, posX, posY, posZ, SoundEvents.ENTITY_ENDERMEN_TELEPORT,
                SoundCategory.PLAYERS, 0.5F, 0.6F);
    }

    @Override
    public Entity getControllingPassenger() {
        return getPassengers().isEmpty() ? null : getPassengers().get(0);
    }

    @Override
    public double getMountedYOffset() {
        return 0.7;
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        passenger.getEntityData().setBoolean("gaNoFall", true);
        if (!world.isRemote) {
            dataManager.set(BEAM, false);
        }
    }

    @Override
    public void setPositionAndRotationDirect(double x, double y, double z, float yaw, float pitch,
                                             int increments, boolean teleport) {
        if (!canPassengerSteer()) {
            setPosition(x, y, z);
        }
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (world.isRemote && canPassengerSteer()) {
            GreyAlien.proxy.steer(this);
            move(MoverType.SELF, motionX, motionY, motionZ);
        }
        if (!world.isRemote && isBeamOn() && getControllingPassenger() instanceof EntityPlayerMP) {
            abduct((EntityPlayerMP) getControllingPassenger());
        }
    }

    private void abduct(EntityPlayerMP pilot) {
        AxisAlignedBB area = new AxisAlignedBB(posX - 2.5, posY - 40, posZ - 2.5, posX + 2.5, posY + 0.5, posZ + 2.5);
        for (EntityLivingBase mob : world.getEntitiesWithinAABB(EntityLivingBase.class, area)) {
            if (mob instanceof EntityPlayer || mob.isDead || !mob.isNonBoss() || mob.getTags().contains("gaFlask")) {
                continue;
            }
            mob.motionX = (posX - mob.posX) * 0.15;
            mob.motionY = 0.35;
            mob.motionZ = (posZ - mob.posZ) * 0.15;
            mob.fallDistance = 0;
            mob.velocityChanged = true;
            if (mob.posY + mob.height >= posY - 0.5) {
                if (Ship.store(pilot, mob)) {
                    mob.setDead();
                    pilot.sendStatusMessage(new TextComponentTranslation("greyalien.abducted"), true);
                } else {
                    pilot.sendStatusMessage(new TextComponentTranslation("greyalien.full"), true);
                }
            }
        }
    }

    public static void summon(EntityPlayerMP player) {
        World world = player.world;
        if (player.dimension == GreyAlien.DIM) {
            player.sendStatusMessage(new TextComponentTranslation("greyalien.inside"), true);
            return;
        }
        if (player.getRidingEntity() instanceof EntityUfo) {
            return;
        }
        UUID id = player.getUniqueID();
        for (EntityUfo old : world.getEntities(EntityUfo.class, u -> u.owner.equals(id.toString()))) {
            old.setDead();
        }
        double rad = Math.toRadians(player.rotationYaw);
        EntityUfo ufo = new EntityUfo(world);
        ufo.owner = id.toString();
        ufo.setPosition(player.posX - Math.sin(rad) * 4, player.posY + 1.0, player.posZ + Math.cos(rad) * 4);
        world.spawnEntity(ufo);
        world.playSound(null, ufo.posX, ufo.posY, ufo.posZ, SoundEvents.BLOCK_PORTAL_TRIGGER,
                SoundCategory.PLAYERS, 0.4F, 1.8F);
    }

    @Override
    protected void entityInit() {
        dataManager.register(BEAM, false);
    }

    @Override
    public boolean canBeCollidedWith() {
        return !isDead;
    }

    @Override
    public boolean processInitialInteract(EntityPlayer player, EnumHand hand) {
        if (!world.isRemote && player instanceof EntityPlayerMP) {
            if (player.isSneaking()) {
                Ship.enter((EntityPlayerMP) player);
            } else if (!isBeingRidden()) {
                player.startRiding(this);
            }
        }
        return true;
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        owner = tag.getString("Owner");
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        tag.setString("Owner", owner);
    }
}

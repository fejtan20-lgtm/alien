package ru.greyalien;

import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

public class EntityUfo extends Entity {
    private String owner = "";

    public EntityUfo(World world) {
        super(world);
        setSize(4.0F, 1.5F);
        setNoGravity(true);
    }

    public static void summon(EntityPlayerMP player) {
        World world = player.world;
        if (player.dimension == GreyAlien.DIM) {
            player.sendStatusMessage(new TextComponentTranslation("greyalien.inside"), true);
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
    }

    @Override
    public boolean canBeCollidedWith() {
        return !isDead;
    }

    @Override
    public boolean processInitialInteract(EntityPlayer player, EnumHand hand) {
        if (!world.isRemote && player instanceof EntityPlayerMP) {
            Ship.enter((EntityPlayerMP) player);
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

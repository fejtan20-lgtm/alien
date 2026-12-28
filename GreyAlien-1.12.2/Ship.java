package ru.greyalien;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class Ship {
    private static BlockPos center(EntityPlayer player) {
        return new BlockPos((player.getUniqueID().hashCode() & 1023) * 64, 64, 0);
    }

    private static NBTTagCompound data(EntityPlayer player) {
        NBTTagCompound root = player.getEntityData();
        NBTTagCompound saved = root.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
        root.setTag(EntityPlayer.PERSISTED_NBT_TAG, saved);
        return saved;
    }

    private static final int SLOTS = 8;

    private static NBTTagList specimens(EntityPlayer player) {
        NBTTagCompound tag = data(player);
        NBTTagList list = tag.getTagList("gaSpecimens", 10);
        tag.setTag("gaSpecimens", list);
        return list;
    }

    public static boolean store(EntityPlayer player, EntityLivingBase mob) {
        NBTTagList list = specimens(player);
        NBTTagCompound nbt = new NBTTagCompound();
        mob.dismountRidingEntity();
        mob.removePassengers();
        if (list.tagCount() >= SLOTS || !mob.writeToNBTOptional(nbt)) {
            return false;
        }
        nbt.removeTag("UUIDMost");
        nbt.removeTag("UUIDLeast");
        list.appendTag(nbt);
        return true;
    }

    private static BlockPos flask(BlockPos c, int slot) {
        return c.add(slot < 4 ? -3 : 3, 1, (slot % 4) * 2 - 3);
    }

    private static void fillFlasks(World world, BlockPos c, EntityPlayer player) {
        AxisAlignedBB room = new AxisAlignedBB(c.add(-5, 0, -5), c.add(6, 7, 6));
        for (EntityLivingBase old : world.getEntitiesWithinAABB(EntityLivingBase.class, room)) {
            if (old.getTags().contains("gaFlask")) {
                old.setDead();
            }
        }
        NBTTagList list = specimens(player);
        for (int i = 0; i < list.tagCount() && i < SLOTS; i++) {
            Entity mob = EntityList.createEntityFromNBT(list.getCompoundTagAt(i).copy(), world);
            if (mob instanceof EntityLiving) {
                BlockPos p = flask(c, i);
                mob.setPosition(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
                mob.addTag("gaFlask");
                mob.setEntityInvulnerable(true);
                ((EntityLiving) mob).setNoAI(true);
                ((EntityLiving) mob).enablePersistence();
                world.spawnEntity(mob);
            }
        }
    }

    public static void takeFromFlask(World world, BlockPos clicked, EntityPlayer player, ItemStack capsule) {
        BlockPos c = center(player);
        NBTTagList list = specimens(player);
        int best = -1;
        double dist = 4.0;
        for (int i = 0; i < list.tagCount() && i < SLOTS; i++) {
            double d = flask(c, i).distanceSq(clicked);
            if (d < dist) {
                dist = d;
                best = i;
            }
        }
        if (best < 0) {
            return;
        }
        NBTTagCompound tag = new NBTTagCompound();
        tag.setTag("Mob", list.getCompoundTagAt(best).copy());
        capsule.setTagCompound(tag);
        list.removeTag(best);
        fillFlasks(world, c, player);
    }

    public static void enter(EntityPlayerMP player) {
        NBTTagCompound tag = data(player);
        tag.setInteger("gaDim", player.dimension);
        tag.setDouble("gaX", player.posX);
        tag.setDouble("gaY", player.posY);
        tag.setDouble("gaZ", player.posZ);
        BlockPos c = center(player);
        player.changeDimension(GreyAlien.DIM, (world, entity, yaw) -> {
            build(world, c);
            fillFlasks(world, c, player);
            entity.moveToBlockPosAndAngles(c.add(0, 1, 2), 180, 0);
        });
    }

    public static void leave(EntityPlayerMP player) {
        NBTTagCompound tag = data(player);
        int dim = tag.getInteger("gaDim");
        boolean known = tag.hasKey("gaY");
        double x = tag.getDouble("gaX");
        double y = tag.getDouble("gaY");
        double z = tag.getDouble("gaZ");
        player.changeDimension(dim, (world, entity, yaw) -> {
            BlockPos p = known ? new BlockPos(x, y, z) : world.getTopSolidOrLiquidBlock(world.getSpawnPoint());
            entity.moveToBlockPosAndAngles(p, yaw, 0);
        });
    }

    private static void build(World world, BlockPos c) {
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                for (int y = 0; y <= 6; y++) {
                    boolean shell = Math.abs(x) == 5 || Math.abs(z) == 5 || y == 0 || y == 6;
                    if (shell) {
                        world.setBlockState(c.add(x, y, z), Registry.HULL.getDefaultState(), 2);
                    }
                }
            }
        }
        for (int i = 0; i < SLOTS; i++) {
            BlockPos p = flask(c, i);
            for (EnumFacing side : EnumFacing.HORIZONTALS) {
                world.setBlockState(p.offset(side), Registry.FLASK.getDefaultState(), 2);
                world.setBlockState(p.offset(side).up(), Registry.FLASK.getDefaultState(), 2);
            }
            world.setBlockState(p.up(2), Registry.FLASK.getDefaultState(), 2);
        }
        world.setBlockState(c.add(0, 1, -4), Registry.OP_TABLE.getDefaultState(), 2);
        world.setBlockState(c.add(1, 1, -4), Registry.OP_BUTTON.getDefaultState(), 2);
        world.setBlockState(c.add(-1, 1, 4), Registry.SHOP.getDefaultState(), 2);
        world.setBlockState(c.add(0, 1, -2), Registry.LAB_TABLE.getDefaultState(), 2);
        world.setBlockState(c.add(0, 1, 4), Registry.EXIT_PANEL.getDefaultState(), 2);
    }
}

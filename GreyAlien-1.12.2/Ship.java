package ru.greyalien;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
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

    private static final int SLOTS = 32;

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

    public static NBTTagCompound take(EntityPlayer player) {
        NBTTagList list = specimens(player);
        if (list.tagCount() == 0) {
            return null;
        }
        NBTTagCompound mob = list.getCompoundTagAt(0).copy();
        list.removeTag(0);
        return mob;
    }

    private static void clearOld(World world, BlockPos c) {
        AxisAlignedBB room = new AxisAlignedBB(c.add(-5, 0, -5), c.add(6, 7, 6));
        for (EntityLivingBase old : world.getEntitiesWithinAABB(EntityLivingBase.class, room)) {
            if (old.getTags().contains("gaFlask")) {
                old.setDead();
            }
        }
        for (BlockPos p : BlockPos.getAllInBox(c.add(-4, 1, -4), c.add(4, 5, 4))) {
            Block block = world.getBlockState(p).getBlock();
            if (block == Registry.FLASK || block == Registry.OP_TABLE || block == Registry.OP_BUTTON
                    || block == Registry.SHOP || block == Registry.LAB_TABLE) {
                world.setBlockToAir(p);
            }
        }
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
        clearOld(world, c);
        world.setBlockState(c.add(0, 1, -2), Registry.OP_TABLE.getDefaultState(), 2);
        world.setBlockState(c.add(1, 1, -2), Registry.OP_BUTTON.getDefaultState(), 2);
        world.setBlockState(c.add(-3, 1, 0), Registry.SHOP.getDefaultState(), 2);
        world.setBlockState(c.add(3, 1, 0), Registry.LAB_TABLE.getDefaultState(), 2);
        world.setBlockState(c.add(0, 1, 4), Registry.EXIT_PANEL.getDefaultState(), 2);
    }
}

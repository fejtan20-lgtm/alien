package ru.greyalien;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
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
        world.setBlockState(c.add(0, 1, -2), Registry.LAB_TABLE.getDefaultState(), 2);
        world.setBlockState(c.add(0, 1, 4), Registry.EXIT_PANEL.getDefaultState(), 2);
    }
}

package ru.greyalien;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockOpTable extends BlockShip {
    private static final AxisAlignedBB BOX = new AxisAlignedBB(0, 0, 0, 1, 0.75, 1);

    public BlockOpTable() {
        super("op_table");
        setLightOpacity(0);
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        return BOX;
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        ItemStack stack = player.getHeldItem(hand);
        boolean capsule = stack.getItem() == Registry.CAPSULE && stack.hasTagCompound();
        if (hand != EnumHand.MAIN_HAND && !capsule) {
            return false;
        }
        if (world.isRemote) {
            return true;
        }
        if (!patients(world, pos).isEmpty()) {
            player.sendStatusMessage(new TextComponentTranslation("greyalien.busy"), true);
            return true;
        }
        NBTTagCompound nbt = capsule ? stack.getTagCompound().getCompoundTag("Mob").copy() : Ship.take(player);
        if (nbt == null) {
            player.sendStatusMessage(new TextComponentTranslation("greyalien.no_sample"), true);
            return true;
        }
        nbt.removeTag("UUIDMost");
        nbt.removeTag("UUIDLeast");
        Entity mob = EntityList.createEntityFromNBT(nbt, world);
        if (mob instanceof EntityLiving) {
            EntityLiving living = (EntityLiving) mob;
            living.setPosition(pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5);
            living.addTag("gaPatient");
            living.setNoAI(true);
            living.setEntityInvulnerable(true);
            living.enablePersistence();
            world.spawnEntity(living);
            if (capsule) {
                stack.setTagCompound(null);
            }
        }
        return true;
    }

    public static java.util.List<EntityLiving> patients(World world, BlockPos table) {
        return world.getEntitiesWithinAABB(EntityLiving.class, new AxisAlignedBB(table).grow(0.5, 1.5, 0.5),
                m -> !m.isDead && m.getTags().contains("gaPatient"));
    }
}

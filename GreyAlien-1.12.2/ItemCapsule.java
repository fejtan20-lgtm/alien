package ru.greyalien;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ItemCapsule extends ItemBase {
    public ItemCapsule() {
        super("capsule");
        setMaxStackSize(1);
    }

    @Override
    public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer player, EntityLivingBase target,
                                            EnumHand hand) {
        ItemStack held = player.getHeldItem(hand);
        if (target instanceof EntityPlayer || target.getTags().contains("gaPatient")
                || target.getTags().contains("gaFlask") || !target.isNonBoss() || held.hasTagCompound()) {
            return false;
        }
        if (!player.world.isRemote) {
            NBTTagCompound mob = new NBTTagCompound();
            if (!target.writeToNBTOptional(mob)) {
                return false;
            }
            NBTTagCompound tag = new NBTTagCompound();
            tag.setTag("Mob", mob);
            held.setTagCompound(tag);
            target.setDead();
        }
        return true;
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand,
                                      EnumFacing facing, float hitX, float hitY, float hitZ) {
        ItemStack stack = player.getHeldItem(hand);
        if (!stack.hasTagCompound()) {
            return EnumActionResult.PASS;
        }
        if (!world.isRemote) {
            Entity mob = EntityList.createEntityFromNBT(stack.getTagCompound().getCompoundTag("Mob"), world);
            if (mob != null) {
                BlockPos at = pos.offset(facing);
                mob.setPosition(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
                world.spawnEntity(mob);
                stack.setTagCompound(null);
            }
        }
        return EnumActionResult.SUCCESS;
    }

    @Override
    public boolean hasEffect(ItemStack stack) {
        return stack.hasTagCompound();
    }
}

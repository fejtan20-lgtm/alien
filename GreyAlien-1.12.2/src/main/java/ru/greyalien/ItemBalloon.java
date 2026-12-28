package ru.greyalien;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;

public class ItemBalloon extends ItemBase {
    public ItemBalloon() {
        super("balloon");
        setMaxStackSize(16);
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 32;
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.DRINK;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        player.setActiveHand(hand);
        if (!world.isRemote) {
            world.playSound(null, player.posX, player.posY, player.posZ, Registry.INHALE,
                    SoundCategory.PLAYERS, 1.0F, 1.0F);
        }
        return new ActionResult<>(EnumActionResult.SUCCESS, player.getHeldItem(hand));
    }

    @Override
    public ItemStack onItemUseFinish(ItemStack stack, World world, EntityLivingBase user) {
        if (!world.isRemote) {
            user.addPotionEffect(new PotionEffect(MobEffects.REGENERATION, 600, 1));
            user.addPotionEffect(new PotionEffect(MobEffects.SATURATION, 6000, 0));
            if (user instanceof EntityPlayer) {
                ((EntityPlayer) user).getFoodStats().addStats(20, 1.0F);
            }
        }
        if (!(user instanceof EntityPlayer) || !((EntityPlayer) user).capabilities.isCreativeMode) {
            stack.shrink(1);
        }
        return stack;
    }
}

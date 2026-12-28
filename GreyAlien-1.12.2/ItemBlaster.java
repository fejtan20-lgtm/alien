package ru.greyalien;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;

public class ItemBlaster extends ItemBase {
    public ItemBlaster() {
        super("blaster");
        setMaxStackSize(1);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        world.playSound(null, player.posX, player.posY, player.posZ, SoundEvents.ENTITY_FIREWORK_BLAST,
                SoundCategory.PLAYERS, 0.6F, 1.8F);
        if (!world.isRemote) {
            EntityPlasma plasma = new EntityPlasma(world, player);
            plasma.shoot(player, player.rotationPitch, player.rotationYaw, 0.0F, 2.5F, 0.5F);
            world.spawnEntity(plasma);
        }
        player.getCooldownTracker().setCooldown(this, 8);
        return new ActionResult<>(EnumActionResult.SUCCESS, player.getHeldItem(hand));
    }
}

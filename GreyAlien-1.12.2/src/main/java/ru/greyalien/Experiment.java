package ru.greyalien;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.items.ItemHandlerHelper;

public class Experiment {
    public static void run(World world, BlockPos pos, EntityPlayer player) {
        ItemStack stack = player.getHeldItemMainhand();
        if (stack.getItem() != Registry.CAPSULE || !stack.hasTagCompound()) {
            player.sendStatusMessage(new TextComponentTranslation("greyalien.need_sample"), true);
            return;
        }
        NBTTagCompound nbt = stack.getTagCompound().getCompoundTag("Mob").copy();
        nbt.removeTag("UUIDMost");
        nbt.removeTag("UUIDLeast");
        nbt.setBoolean("powered", true);
        Entity mob = EntityList.createEntityFromNBT(nbt, world);
        if (!(mob instanceof EntityLivingBase)) {
            return;
        }
        if (mob instanceof EntityCow && !(mob instanceof EntityMooshroom)) {
            mob = new EntityMooshroom(world);
        } else if (mob instanceof EntityPig) {
            mob = new EntityPigZombie(world);
        } else if (mob instanceof EntitySheep) {
            mob.setCustomNameTag("jeb_");
        }
        EntityLivingBase living = (EntityLivingBase) mob;
        living.addPotionEffect(new PotionEffect(MobEffects.GLOWING, 2400));
        living.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 2400, 4));
        living.addPotionEffect(new PotionEffect(MobEffects.WEAKNESS, 2400, 4));
        living.setPosition(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5);
        world.spawnEntity(living);
        ((WorldServer) world).spawnParticle(EnumParticleTypes.PORTAL, pos.getX() + 0.5, pos.getY() + 1.5,
                pos.getZ() + 0.5, 80, 0.5, 0.5, 0.5, 0.2);
        world.playSound(null, pos, SoundEvents.ENTITY_ENDERMEN_TELEPORT, SoundCategory.BLOCKS, 1.0F, 1.2F);
        stack.setTagCompound(null);
        ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(Registry.CRYSTAL, 1 + world.rand.nextInt(3)));
        player.sendStatusMessage(new TextComponentTranslation("greyalien.success"), true);
    }
}

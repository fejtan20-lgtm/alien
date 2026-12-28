package ru.greyalien;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.items.ItemHandlerHelper;

@Mod.EventBusSubscriber(modid = GreyAlien.ID)
public class Events {
    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        NBTTagCompound root = e.player.getEntityData();
        NBTTagCompound saved = root.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
        if (!saved.getBoolean("gaShoes")) {
            saved.setBoolean("gaShoes", true);
            root.setTag(EntityPlayer.PERSISTED_NBT_TAG, saved);
            ItemHandlerHelper.giveItemToPlayer(e.player, new ItemStack(Registry.SHOES));
        }
        if (!saved.getBoolean("gaKit")) {
            saved.setBoolean("gaKit", true);
            root.setTag(EntityPlayer.PERSISTED_NBT_TAG, saved);
            ItemHandlerHelper.giveItemToPlayer(e.player, new ItemStack(Registry.BLASTER));
            ItemHandlerHelper.giveItemToPlayer(e.player, new ItemStack(Registry.BALLOON, 5));
            ItemHandlerHelper.giveItemToPlayer(e.player, new ItemStack(Registry.CAPSULE));
        }
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent e) {
        NBTTagCompound tag = e.getEntityLiving().getEntityData();
        if (tag.getBoolean("gaNoFall")) {
            tag.setBoolean("gaNoFall", false);
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onExtract(LivingEvent.LivingUpdateEvent e) {
        EntityLivingBase mob = e.getEntityLiving();
        if (mob.world.isRemote || !mob.getEntityData().hasKey("gaExtract")) {
            return;
        }
        int left = mob.getEntityData().getInteger("gaExtract") - 1;
        mob.getEntityData().setInteger("gaExtract", left);
        WorldServer world = (WorldServer) mob.world;
        if (left % 5 == 0) {
            world.spawnParticle(EnumParticleTypes.VILLAGER_HAPPY, mob.posX, mob.posY + mob.height / 2,
                    mob.posZ, 12, 0.4, 0.4, 0.4, 0.0);
        }
        if (left <= 0) {
            world.spawnParticle(EnumParticleTypes.END_ROD, mob.posX, mob.posY + mob.height / 2,
                    mob.posZ, 40, 0.2, 0.3, 0.2, 0.08);
            mob.entityDropItem(new ItemStack(Registry.CRYSTAL, 3 + world.rand.nextInt(4)), 0.5F);
            world.playSound(null, mob.posX, mob.posY, mob.posZ, SoundEvents.ENTITY_PLAYER_LEVELUP,
                    SoundCategory.BLOCKS, 0.6F, 1.6F);
            mob.setDead();
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase == TickEvent.Phase.END && !e.player.world.isRemote && e.player.ticksExisted % 100 == 0) {
            e.player.addPotionEffect(new PotionEffect(MobEffects.NIGHT_VISION, 400, 0, true, false));
        }
    }
}

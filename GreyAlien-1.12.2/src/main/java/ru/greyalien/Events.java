package ru.greyalien;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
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
    public static void onPlayerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase == TickEvent.Phase.END && !e.player.world.isRemote && e.player.ticksExisted % 100 == 0) {
            e.player.addPotionEffect(new PotionEffect(MobEffects.NIGHT_VISION, 400, 0, true, false));
        }
    }
}

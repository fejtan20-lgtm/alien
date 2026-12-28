package ru.greyalien;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ItemShoes extends ItemArmor {
    public ItemShoes() {
        super(ItemArmor.ArmorMaterial.DIAMOND, 0, EntityEquipmentSlot.FEET);
        setRegistryName(GreyAlien.ID, "shoes");
        setTranslationKey(GreyAlien.ID + ".shoes");
        setCreativeTab(GreyAlien.TAB);
        setMaxDamage(0);
    }

    @Override
    public void onArmorTick(World world, EntityPlayer player, ItemStack stack) {
        if (world.isRemote) {
            double a = player.ticksExisted * 0.35;
            for (int i = 0; i < 2; i++) {
                double angle = a + i * Math.PI;
                world.spawnParticle(EnumParticleTypes.END_ROD, player.posX + Math.cos(angle) * 0.7,
                        player.getEntityBoundingBox().minY + (player.ticksExisted % 40) * 0.05,
                        player.posZ + Math.sin(angle) * 0.7, 0.0, 0.01, 0.0);
            }
        } else if (player.ticksExisted % 20 == 0) {
            give(player, MobEffects.SPEED, 3);
            give(player, MobEffects.JUMP_BOOST, 2);
            give(player, MobEffects.STRENGTH, 2);
            give(player, MobEffects.RESISTANCE, 1);
            give(player, MobEffects.REGENERATION, 1);
            give(player, MobEffects.GLOWING, 0);
            player.getEntityData().setBoolean("gaNoFall", true);
        }
    }

    private static void give(EntityPlayer player, Potion potion, int level) {
        player.addPotionEffect(new PotionEffect(potion, 100, level, true, false));
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EntityEquipmentSlot slot, String type) {
        return "greyalien:textures/entity/shoes.png";
    }

    @Override
    @SideOnly(Side.CLIENT)
    public ModelBiped getArmorModel(EntityLivingBase entity, ItemStack stack, EntityEquipmentSlot slot,
                                    ModelBiped original) {
        return ModelShoes.INSTANCE;
    }
}

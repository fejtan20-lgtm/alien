package ru.greyalien;

import java.util.Map;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.entity.RenderSnowball;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

public class ClientProxy extends CommonProxy {
    private static final ResourceLocation SKIN = new ResourceLocation(GreyAlien.ID, "textures/entity/grey.png");
    private final KeyBinding summon = new KeyBinding("key.greyalien.summon", Keyboard.KEY_R, "key.categories.greyalien");

    @Override
    public void preInit() {
        ClientRegistry.registerKeyBinding(summon);
        RenderingRegistry.registerEntityRenderingHandler(EntityUfo.class, RenderUfo::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityPlasma.class,
                m -> new RenderSnowball<EntityPlasma>(m, Registry.PLASMA_BALL, Minecraft.getMinecraft().getRenderItem()));
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (e.phase != TickEvent.Phase.END || mc.world == null || mc.getConnection() == null) {
            return;
        }
        while (summon.isPressed()) {
            GreyAlien.NET.sendToServer(new PacketSummon());
        }
        for (EntityPlayer p : mc.world.playerEntities) {
            NetworkPlayerInfo info = mc.getConnection().getPlayerInfo(p.getUniqueID());
            if (info != null) {
                info.getLocationSkin();
                Map<MinecraftProfileTexture.Type, ResourceLocation> textures =
                        ObfuscationReflectionHelper.getPrivateValue(NetworkPlayerInfo.class, info, "field_187107_a");
                textures.put(MinecraftProfileTexture.Type.SKIN, SKIN);
            }
        }
    }
}

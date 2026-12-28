package ru.greyalien;

import java.util.Map;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.entity.RenderLivingBase;
import net.minecraft.client.renderer.entity.RenderPlayer;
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
    private final KeyBinding beam = new KeyBinding("key.greyalien.beam", Keyboard.KEY_B, "key.categories.greyalien");
    private final KeyBinding down = new KeyBinding("key.greyalien.down", Keyboard.KEY_C, "key.categories.greyalien");

    @Override
    public void preInit() {
        ClientRegistry.registerKeyBinding(summon);
        ClientRegistry.registerKeyBinding(beam);
        ClientRegistry.registerKeyBinding(down);
        RenderingRegistry.registerEntityRenderingHandler(EntityUfo.class, RenderUfo::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityPlasma.class,
                m -> new RenderSnowball<EntityPlasma>(m, Registry.PLASMA_BALL, Minecraft.getMinecraft().getRenderItem()));
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Override
    public void openShop() {
        Minecraft.getMinecraft().displayGuiScreen(new GuiShop());
    }

    @Override
    public void steer(EntityUfo ufo) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || ufo.getControllingPassenger() != mc.player) {
            return;
        }
        double forward = mc.player.movementInput.moveForward;
        double strafe = mc.player.movementInput.moveStrafe;
        double rad = Math.toRadians(mc.player.rotationYaw);
        ufo.motionX = (strafe * Math.cos(rad) - forward * Math.sin(rad)) * 0.7;
        ufo.motionZ = (forward * Math.cos(rad) + strafe * Math.sin(rad)) * 0.7;
        ufo.motionY = mc.gameSettings.keyBindJump.isKeyDown() ? 0.4 : down.isKeyDown() ? -0.4 : 0.0;
    }

    private boolean modelReplaced;

    @SuppressWarnings("unchecked")
    private void replaceModel(Minecraft mc) {
        for (RenderPlayer render : mc.getRenderManager().getSkinMap().values()) {
            ObfuscationReflectionHelper.setPrivateValue((Class) RenderLivingBase.class, (RenderLivingBase) render,
                    new ModelGrey(), "field_77045_g");
        }
        modelReplaced = true;
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (e.phase != TickEvent.Phase.END || mc.world == null || mc.getConnection() == null) {
            return;
        }
        if (!modelReplaced) {
            replaceModel(mc);
        }
        while (summon.isPressed()) {
            GreyAlien.NET.sendToServer(new PacketSummon(0));
        }
        while (beam.isPressed()) {
            GreyAlien.NET.sendToServer(new PacketSummon(1));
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

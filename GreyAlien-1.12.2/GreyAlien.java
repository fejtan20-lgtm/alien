package ru.greyalien;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraft.world.DimensionType;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

@Mod(modid = GreyAlien.ID, name = "Grey Alien", version = "1.0", acceptedMinecraftVersions = "[1.12.2]")
public class GreyAlien {
    public static final String ID = "greyalien";
    public static final int DIM = 7777;
    public static DimensionType SHIP;
    public static SimpleNetworkWrapper NET;

    @Mod.Instance(ID)
    public static GreyAlien instance;

    @SidedProxy(clientSide = "ru.greyalien.ClientProxy", serverSide = "ru.greyalien.CommonProxy")
    public static CommonProxy proxy;

    public static final CreativeTabs TAB = new CreativeTabs(ID) {
        @Override
        public ItemStack createIcon() {
            return new ItemStack(Registry.BLASTER);
        }
    };

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        SHIP = DimensionType.register("greyalien_ship", "_greyship", DIM, ShipProvider.class, false);
        DimensionManager.registerDimension(DIM, SHIP);
        NET = NetworkRegistry.INSTANCE.newSimpleChannel(ID);
        NET.registerMessage(PacketSummon.Handler.class, PacketSummon.class, 0, Side.SERVER);
        NET.registerMessage(PacketBuy.Handler.class, PacketBuy.class, 1, Side.SERVER);
        proxy.preInit();
    }
}

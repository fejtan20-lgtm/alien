package ru.greyalien;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.EntityEntryBuilder;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = GreyAlien.ID)
public class Registry {
    public static final Item BLASTER = new ItemBlaster();
    public static final Item BALLOON = new ItemBalloon();
    public static final Item CAPSULE = new ItemCapsule();
    public static final Item CRYSTAL = new ItemBase("crystal");
    public static final Item SHOES = new ItemShoes();
    public static final Item PLASMA_BALL = new ItemBase("plasma_ball");
    public static final Block HULL = new BlockShip("hull");
    public static final Block LAB_TABLE = new BlockShip("lab_table");
    public static final Block EXIT_PANEL = new BlockShip("exit_panel");
    public static final Block FLASK = new BlockFlask();
    public static final Block OP_TABLE = new BlockOpTable();
    public static final Block OP_BUTTON = new BlockOpButton();
    public static final Block SHOP = new BlockShop();

    public static final SoundEvent INHALE =
            new SoundEvent(new ResourceLocation(GreyAlien.ID, "inhale")).setRegistryName(GreyAlien.ID, "inhale");

    @SubscribeEvent
    public static void registerSounds(RegistryEvent.Register<SoundEvent> e) {
        e.getRegistry().register(INHALE);
    }

    private static Item[] items() {
        return new Item[]{BLASTER, BALLOON, CAPSULE, CRYSTAL, PLASMA_BALL, SHOES};
    }

    private static Block[] blocks() {
        return new Block[]{HULL, LAB_TABLE, EXIT_PANEL, FLASK, OP_TABLE, OP_BUTTON, SHOP};
    }

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> e) {
        e.getRegistry().registerAll(blocks());
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> e) {
        e.getRegistry().registerAll(items());
        for (Block b : blocks()) {
            e.getRegistry().register(new ItemBlock(b).setRegistryName(b.getRegistryName()));
        }
    }

    @SubscribeEvent
    public static void registerEntities(RegistryEvent.Register<EntityEntry> e) {
        e.getRegistry().register(EntityEntryBuilder.create().entity(EntityUfo.class)
                .id(new ResourceLocation(GreyAlien.ID, "ufo"), 0).name("greyalien.ufo")
                .factory(EntityUfo::new).tracker(64, 3, true).build());
        e.getRegistry().register(EntityEntryBuilder.create().entity(EntityPlasma.class)
                .id(new ResourceLocation(GreyAlien.ID, "plasma"), 1).name("greyalien.plasma")
                .factory(EntityPlasma::new).tracker(64, 1, true).build());
    }

    @Mod.EventBusSubscriber(modid = GreyAlien.ID, value = Side.CLIENT)
    public static class Models {
        @SubscribeEvent
        public static void registerModels(ModelRegistryEvent e) {
            for (Item i : items()) {
                model(i);
            }
            for (Block b : blocks()) {
                model(Item.getItemFromBlock(b));
            }
        }

        private static void model(Item item) {
            ModelLoader.setCustomModelResourceLocation(item, 0,
                    new ModelResourceLocation(item.getRegistryName(), "inventory"));
        }
    }
}

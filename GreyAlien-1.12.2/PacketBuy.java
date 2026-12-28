package ru.greyalien;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.items.ItemHandlerHelper;

public class PacketBuy implements IMessage {
    private ItemStack wanted = ItemStack.EMPTY;

    public PacketBuy() {
    }

    public PacketBuy(ItemStack wanted) {
        this.wanted = wanted;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        wanted = ByteBufUtils.readItemStack(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        ByteBufUtils.writeItemStack(buf, wanted);
    }

    public static class Handler implements IMessageHandler<PacketBuy, IMessage> {
        @Override
        public IMessage onMessage(PacketBuy message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> buy(player, message.wanted));
            return null;
        }

        private static void buy(EntityPlayerMP player, ItemStack wanted) {
            if (player.dimension != GreyAlien.DIM) {
                return;
            }
            for (ItemStack offer : Shop.stock()) {
                if (!ItemStack.areItemStacksEqual(offer, wanted)) {
                    continue;
                }
                int price = Shop.price(offer);
                int have = 0;
                for (ItemStack s : player.inventory.mainInventory) {
                    if (s.getItem() == Registry.CRYSTAL) {
                        have += s.getCount();
                    }
                }
                if (have < price) {
                    player.sendStatusMessage(new TextComponentTranslation("greyalien.poor"), true);
                    return;
                }
                player.inventory.clearMatchingItems(Registry.CRYSTAL, -1, price, null);
                ItemHandlerHelper.giveItemToPlayer(player, offer.copy());
                player.inventoryContainer.detectAndSendChanges();
                return;
            }
        }
    }
}

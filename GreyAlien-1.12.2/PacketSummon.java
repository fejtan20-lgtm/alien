package ru.greyalien;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketSummon implements IMessage {
    private int action;

    public PacketSummon() {
    }

    public PacketSummon(int action) {
        this.action = action;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        action = buf.readByte();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeByte(action);
    }

    public static class Handler implements IMessageHandler<PacketSummon, IMessage> {
        @Override
        public IMessage onMessage(PacketSummon message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
                if (message.action == 0) {
                    EntityUfo.summon(player);
                } else if (player.getRidingEntity() instanceof EntityUfo) {
                    ((EntityUfo) player.getRidingEntity()).toggleBeam();
                }
            });
            return null;
        }
    }
}

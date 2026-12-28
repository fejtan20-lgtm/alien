package ru.greyalien;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

public class BlockOpButton extends BlockShip {
    public BlockOpButton() {
        super("op_button");
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (world.isRemote || hand != EnumHand.MAIN_HAND) {
            return true;
        }
        for (EntityLiving mob : BlockOpTable.patients(world, pos.west())) {
            if (!mob.getEntityData().hasKey("gaExtract")) {
                mob.getEntityData().setInteger("gaExtract", 60);
                world.playSound(null, pos, SoundEvents.BLOCK_PORTAL_TRIGGER, SoundCategory.BLOCKS, 0.4F, 2.0F);
            }
            return true;
        }
        player.sendStatusMessage(new TextComponentTranslation("greyalien.no_patient"), true);
        return true;
    }
}

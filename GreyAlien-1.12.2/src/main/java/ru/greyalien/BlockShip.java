package ru.greyalien;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BlockShip extends Block {
    public BlockShip(String name) {
        super(Material.IRON);
        setRegistryName(GreyAlien.ID, name);
        setUnlocalizedName(GreyAlien.ID + "." + name);
        setCreativeTab(GreyAlien.TAB);
        setBlockUnbreakable();
        setResistance(6000000.0F);
        setLightLevel(0.9F);
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (this == Registry.EXIT_PANEL) {
            if (!world.isRemote && hand == EnumHand.MAIN_HAND && player.dimension == GreyAlien.DIM) {
                Ship.leave((EntityPlayerMP) player);
            }
            return true;
        }
        if (this == Registry.LAB_TABLE) {
            if (!world.isRemote && hand == EnumHand.MAIN_HAND) {
                Experiment.run(world, pos, player);
            }
            return true;
        }
        return false;
    }
}

package ru.shabanin.realwater;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraftforge.fluids.ForgeFlowingFluid;

public final class RealWaterFluid {
    private RealWaterFluid() {}

    public static class Source extends ForgeFlowingFluid.Source {
        public Source(Properties properties) { super(properties); }

        @Override
        public void tick(Level level, BlockPos pos, FluidState state) {
            simulate(level, pos);
        }
    }

    public static class Flowing extends ForgeFlowingFluid.Flowing {
        public Flowing(Properties properties) { super(properties); }

        @Override
        public void tick(Level level, BlockPos pos, FluidState state) {
            simulate(level, pos);
        }
    }

    private static boolean isOurs(Fluid fluid) {
        return fluid == RealWater.SOURCE.get() || fluid == RealWater.FLOWING.get();
    }

    private static void simulate(Level level, BlockPos pos) {
        int belowBefore = read(level, pos.below());
        WaterSim.step(new WorldGrid(level), pos.getX(), pos.getY(), pos.getZ(), level.random.nextInt(4));

        // Брызги, когда струя ударяется о поверхность
        if (belowBefore == 0 && read(level, pos.below()) > 0 && level instanceof ServerLevel server) {
            int under = read(level, pos.below(2));
            if (under < 0 || under >= WaterSim.FULL / 2) {
                server.sendParticles(ParticleTypes.SPLASH, pos.getX() + 0.5, pos.getY() - 0.1, pos.getZ() + 0.5,
                        12, 0.35, 0.05, 0.35, 0.1);
                if (level.random.nextInt(4) == 0) {
                    level.playSound(null, pos, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS,
                            0.25F, 0.9F + level.random.nextFloat() * 0.3F);
                }
            }
        }
    }

    private static int read(Level level, BlockPos pos) {
        if (level.isOutsideBuildHeight(pos) || !level.isLoaded(pos)) return WaterSim.BLOCKED;
        BlockState block = level.getBlockState(pos);
        FluidState fluid = block.getFluidState();
        if (isOurs(fluid.getType())) return fluid.getAmount();
        if (fluid.isEmpty() && (block.isAir() || block.canBeReplaced())) return 0;
        return WaterSim.BLOCKED;
    }

    private record WorldGrid(Level level) implements WaterSim.Grid {
        @Override
        public int get(int x, int y, int z) {
            return read(level, new BlockPos(x, y, z));
        }

        @Override
        public void set(int x, int y, int z, int amount) {
            BlockPos pos = new BlockPos(x, y, z);
            BlockState next;
            if (amount <= 0) {
                next = Blocks.AIR.defaultBlockState();
            } else if (amount >= WaterSim.FULL) {
                next = RealWater.SOURCE.get().defaultFluidState().createLegacyBlock();
            } else {
                next = RealWater.FLOWING.get().defaultFluidState()
                        .setValue(net.minecraft.world.level.material.FlowingFluid.LEVEL, amount)
                        .setValue(net.minecraft.world.level.material.FlowingFluid.FALLING, false)
                        .createLegacyBlock();
            }
            BlockState old = level.getBlockState(pos);
            if (!old.isAir() && old.getFluidState().isEmpty()) level.destroyBlock(pos, true);
            level.setBlock(pos, next, 3);
        }
    }
}

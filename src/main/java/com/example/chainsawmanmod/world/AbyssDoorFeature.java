package com.example.chainsawmanmod.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Закрытая дверь, парящая в небе: одиночная или двойная. */
public class AbyssDoorFeature extends Feature<NoneFeatureConfiguration> {
    public AbyssDoorFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos pos = context.origin();
        Block[] doors = {Blocks.OAK_DOOR, Blocks.SPRUCE_DOOR, Blocks.DARK_OAK_DOOR, Blocks.IRON_DOOR};
        Block door = doors[random.nextInt(doors.length)];
        Direction facing = Direction.Plane.HORIZONTAL.getRandomDirection(random);

        door(level, pos, door, facing, DoorHingeSide.LEFT);
        if (random.nextBoolean()) {
            door(level, pos.relative(facing.getClockWise()), door, facing, DoorHingeSide.RIGHT);
        }
        return true;
    }

    private static void door(WorldGenLevel level, BlockPos pos, Block door, Direction facing, DoorHingeSide hinge) {
        BlockState state = door.defaultBlockState()
                .setValue(DoorBlock.FACING, facing).setValue(DoorBlock.HINGE, hinge);
        // без обновления соседей, иначе дверь без опоры сразу сломается
        int flags = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
        level.setBlock(pos, state.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER), flags);
        level.setBlock(pos.above(), state.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), flags);
    }
}

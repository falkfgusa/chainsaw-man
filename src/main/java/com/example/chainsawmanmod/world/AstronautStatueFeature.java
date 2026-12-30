package com.example.chainsawmanmod.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Статуя астронавта из белого и светло-серого бетона. */
public class AstronautStatueFeature extends Feature<NoneFeatureConfiguration> {
    public AstronautStatueFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        if (level.isEmptyBlock(origin.below())) return false;
        Direction front = Direction.Plane.HORIZONTAL.getRandomDirection(context.random());
        Block white = Blocks.WHITE_CONCRETE;
        Block gray = Blocks.LIGHT_GRAY_CONCRETE;

        for (int x = -1; x <= 1; x += 2) {
            box(level, origin, front, x, x, 0, 0, 0, 1, gray);        // ботинки
            box(level, origin, front, x, x, 1, 2, 0, 0, white);       // ноги
            box(level, origin, front, 2 * x, 2 * x, 3, 3, 0, 0, gray); // перчатки
            box(level, origin, front, 2 * x, 2 * x, 4, 5, 0, 0, white); // руки
        }
        box(level, origin, front, -1, 1, 3, 5, 0, 0, white);  // корпус
        box(level, origin, front, 0, 0, 4, 4, 0, 0, gray);    // нагрудная панель
        box(level, origin, front, -1, 1, 4, 5, -1, -1, gray); // ранец
        box(level, origin, front, -1, 1, 6, 8, -1, 1, white); // шлем
        box(level, origin, front, -1, 1, 7, 7, 1, 1, gray);   // визор
        return true;
    }

    /** Координаты статуи: x вбок, y вверх, z вперёд. */
    private void box(WorldGenLevel level, BlockPos origin, Direction front, int x1, int x2, int y1, int y2,
                     int z1, int z2, Block block) {
        Direction side = front.getClockWise();
        for (int x = x1; x <= x2; x++) {
            for (int y = y1; y <= y2; y++) {
                for (int z = z1; z <= z2; z++) {
                    level.setBlock(origin.relative(side, x).relative(front, z).above(y),
                            block.defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            }
        }
    }
}

package com.example.chainsawmanmod.world;

import com.example.chainsawmanmod.ChainsawManMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** Переходы между Обычным миром и Бездной. */
public final class AbyssTravel {
    public static final ResourceKey<Level> ABYSS = ResourceKey.create(Registries.DIMENSION,
            new ResourceLocation(ChainsawManMod.MOD_ID, "abyss_dimension"));
    private static final String RETURN_TAG = ChainsawManMod.MOD_ID + "_abyss_return";

    private AbyssTravel() {}

    public static boolean enter(ServerPlayer player) {
        ServerLevel abyss = player.server.getLevel(ABYSS);
        if (abyss == null) return false;
        CompoundTag persisted = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        CompoundTag back = new CompoundTag();
        back.putDouble("x", player.getX());
        back.putDouble("y", player.getY());
        back.putDouble("z", player.getZ());
        persisted.put(RETURN_TAG, back);
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, persisted);
        move(player, abyss, Vec3.atBottomCenterOf(surface(abyss, player.blockPosition())));
        return true;
    }

    /** Назад туда, откуда пришёл; без сохранённых координат на точку спавна. */
    public static void leave(ServerPlayer player) {
        CompoundTag persisted = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        if (!persisted.contains(RETURN_TAG)) {
            toSpawn(player);
            return;
        }
        CompoundTag back = persisted.getCompound(RETURN_TAG);
        ServerLevel overworld = player.server.overworld();
        Vec3 target = new Vec3(back.getDouble("x"), back.getDouble("y"), back.getDouble("z"));
        BlockPos pos = BlockPos.containing(target);
        overworld.getChunkAt(pos);
        if (!free(overworld, pos) || !free(overworld, pos.above())) {
            target = Vec3.atBottomCenterOf(top(overworld, pos));
        }
        move(player, overworld, target);
    }

    public static void toSpawn(ServerPlayer player) {
        ServerLevel overworld = player.server.overworld();
        BlockPos bed = player.getRespawnPosition();
        if (bed != null && player.getRespawnDimension() == Level.OVERWORLD) {
            overworld.getChunkAt(bed);
            Vec3 spot = Player.findRespawnPositionAndUseSpawnBlock(overworld, bed, player.getRespawnAngle(),
                    player.isRespawnForced(), true).orElse(null);
            if (spot != null) {
                move(player, overworld, spot);
                return;
            }
        }
        BlockPos spawn = overworld.getSharedSpawnPos();
        overworld.getChunkAt(spawn);
        move(player, overworld, Vec3.atBottomCenterOf(top(overworld, spawn)));
    }

    private static BlockPos top(ServerLevel level, BlockPos pos) {
        return level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos);
    }

    private static boolean free(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()
                && level.getFluidState(pos).isEmpty();
    }

    /** Ищет место снизу вверх (карта высот поймала бы парящую дверь), иначе строит платформу. */
    private static BlockPos surface(ServerLevel level, BlockPos near) {
        level.getChunkAt(near);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(near.getX(), 0, near.getZ());
        for (int y = 1; y < 64; y++) {
            pos.setY(y);
            if (!free(level, pos.below()) && free(level, pos) && free(level, pos.above())) {
                return pos.immutable();
            }
        }
        BlockPos stand = new BlockPos(near.getX(), 5, near.getZ());
        for (BlockPos floor : BlockPos.betweenClosed(stand.offset(-1, -1, -1), stand.offset(1, -1, 1))) {
            level.setBlockAndUpdate(floor, Blocks.OBSIDIAN.defaultBlockState());
        }
        level.setBlockAndUpdate(stand, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(stand.above(), Blocks.AIR.defaultBlockState());
        return stand;
    }

    private static void move(ServerPlayer player, ServerLevel level, Vec3 to) {
        player.stopRiding();
        player.teleportTo(level, to.x, to.y, to.z, player.getYRot(), player.getXRot());
        player.setDeltaMovement(Vec3.ZERO);
        player.fallDistance = 0F;
        level.playSound(null, to.x, to.y, to.z, SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 0.3F, 0.6F);
    }
}

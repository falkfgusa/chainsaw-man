package com.example.chainsawmanmod.entity;

import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.network.ModNetwork;
import com.example.chainsawmanmod.registry.ModEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

import javax.annotation.Nullable;
import java.util.UUID;

/** Сфера крови: вылетает из жертвы и летит к тому гибриду, который её выбил. */
public class BloodOrbEntity extends Entity {
    private static final int BLOOD = 15;
    private static final float HEAL = 2.0F;
    private static final int LIFETIME = 600;
    private static final int PICKUP_DELAY = 10;
    private static final double RANGE = 16.0;

    @Nullable
    private UUID owner;

    public BloodOrbEntity(EntityType<? extends BloodOrbEntity> type, Level level) {
        super(type, level);
    }

    public static void spawn(LivingEntity victim, ServerPlayer owner) {
        BloodOrbEntity orb = new BloodOrbEntity(ModEntities.BLOOD_ORB.get(), victim.level());
        orb.owner = owner.getUUID();
        orb.setPos(victim.getX(), victim.getY() + victim.getBbHeight() * 0.6, victim.getZ());
        orb.setDeltaMovement((orb.random.nextDouble() - 0.5) * 0.4, 0.3, (orb.random.nextDouble() - 0.5) * 0.4);
        victim.level().addFreshEntity(orb);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            return; // позиция приходит с сервера
        }
        if (tickCount > LIFETIME) {
            discard();
            return;
        }
        ServerPlayer player = owner == null ? null : (ServerPlayer) level().getPlayerByUUID(owner);
        boolean homing = tickCount > PICKUP_DELAY && player != null && player.isAlive()
                && !player.isSpectator() && distanceToSqr(player) < RANGE * RANGE;

        Vec3 motion = getDeltaMovement();
        noPhysics = homing; // летящая к игроку сфера не застревает в блоках
        if (homing) {
            Vec3 to = player.position().add(0, player.getBbHeight() * 0.5, 0).subtract(position());
            if (to.length() < 1.0) {
                pickUp(player);
                return;
            }
            motion = motion.scale(0.75).add(to.normalize().scale(0.22));
        } else {
            motion = motion.add(0, -0.04, 0).scale(0.92);
        }
        setDeltaMovement(motion);
        move(MoverType.SELF, motion);
        if (onGround()) {
            setDeltaMovement(getDeltaMovement().multiply(0.6, 0, 0.6));
        }
    }

    private void pickUp(ServerPlayer player) {
        player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA).ifPresent(data -> {
            data.setBlood(data.getBlood() + BLOOD);
            ModNetwork.sync(player);
        });
        player.heal(HEAL);
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.EXPERIENCE_ORB_PICKUP,
                SoundSource.PLAYERS, 0.4F, 0.5F);
        discard();
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}

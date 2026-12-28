package com.example.chainsawmanmod.item;
import com.example.chainsawmanmod.registry.ModEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.effect.MobEffectInstance;
public class HunterKnifeItem extends SwordItem {
 public HunterKnifeItem(){super(Tiers.DIAMOND,1,3.2F,new Item.Properties().durability(1800));}
 @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){ItemStack stack=player.getItemInHand(hand); boolean fan=player.isShiftKeyDown(); int cd=fan?160:100; if(player.getCooldowns().isOnCooldown(this))return InteractionResultHolder.fail(stack); player.getCooldowns().addCooldown(this,cd); Vec3 look=player.getLookAngle(); if(!fan){player.setDeltaMovement(player.getDeltaMovement().add(look.scale(1.65).add(0,.12,0))); if(!level.isClientSide){AABB area=player.getBoundingBox().inflate(3,1.5,3).expandTowards(look.scale(3)); for(LivingEntity target:level.getEntitiesOfClass(LivingEntity.class,area,e->e!=player&&e.isAlive())){if(target.distanceToSqr(player)<16){target.hurt(player.damageSources().playerAttack(player),8);target.addEffect(new MobEffectInstance(ModEffects.BLEEDING.get(),100,0));}}}} else if(!level.isClientSide){for(int i=-1;i<=1;i++){Vec3 dir=look.yRot(i*.22F); AABB area=player.getBoundingBox().inflate(5).expandTowards(dir.scale(5)); for(LivingEntity target:level.getEntitiesOfClass(LivingEntity.class,area,e->e!=player&&e.isAlive())){if(target.getBoundingBox().getCenter().subtract(player.getEyePosition()).normalize().dot(dir)>.75){target.hurt(player.damageSources().playerAttack(player),6);target.addEffect(new MobEffectInstance(ModEffects.BLEEDING.get(),80,0));}}} if(level instanceof ServerLevel sl)sl.sendParticles(net.minecraft.core.particles.ParticleTypes.SWEEP_ATTACK,player.getX(),player.getY()+1,player.getZ(),8,.6,.5,.6,.1); } return InteractionResultHolder.sidedSuccess(stack,level.isClientSide); }
}

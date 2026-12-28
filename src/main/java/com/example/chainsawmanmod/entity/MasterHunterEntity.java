package com.example.chainsawmanmod.entity;

import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;

import com.example.chainsawmanmod.registry.ModItems;
import com.example.chainsawmanmod.ChainsawManMod;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.*;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID)
public class MasterHunterEntity extends Monster implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private boolean duelActive, duelFinished;
    private int dodgeCooldown, parryCooldown;
    public MasterHunterEntity(EntityType<? extends Monster> type, Level level) { super(type, level); setPersistenceRequired(); }
    public static AttributeSupplier.Builder attributes() { return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 80).add(Attributes.MOVEMENT_SPEED, .34).add(Attributes.ATTACK_DAMAGE, 7).add(Attributes.ARMOR, 12).add(Attributes.FOLLOW_RANGE, 24); }
    @Override protected void registerGoals() { goalSelector.addGoal(0,new FloatGoal(this)); goalSelector.addGoal(1,new MeleeAttackGoal(this,1.25,true)); goalSelector.addGoal(2,new WaterAvoidingRandomStrollGoal(this,.8)); goalSelector.addGoal(3,new LookAtPlayerGoal(this,Player.class,12)); goalSelector.addGoal(4,new RandomLookAroundGoal(this)); targetSelector.addGoal(1,new HurtByTargetGoal(this)); targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,true)); }
    @Override public void tick() { super.tick(); if (!level().isClientSide) { if (dodgeCooldown>0) dodgeCooldown--; if (parryCooldown>0) parryCooldown--; boolean projectileNear=!level().getEntitiesOfClass(Projectile.class,getBoundingBox().inflate(3), projectile->projectile.getOwner()!=this).isEmpty(); if (duelActive && getTarget() instanceof Player player && (projectileNear || random.nextInt(12)==0) && dodgeCooldown==0) { Vec3 side=new Vec3(-getLookAngle().z,0,getLookAngle().x).normalize().scale(random.nextBoolean()?1.5:-1.5); setDeltaMovement(getDeltaMovement().add(side).add(0,.12,0)); dodgeCooldown=18; } } }
    @Override public InteractionResult mobInteract(Player player, InteractionHand hand) { if(level().isClientSide) return InteractionResult.SUCCESS; ItemStack held=player.getItemInHand(hand); if (held.is(Items.EMERALD)) { if (held.getCount()>=8) { held.shrink(8); player.getInventory().add(new ItemStack(ModItems.HUNTER_KNIFE.get())); player.displayClientMessage(Component.literal("Мастер-Охотник: Тактический нож — 8 изумрудов."),false); } else player.displayClientMessage(Component.literal("Нужно 8 изумрудов за Тактический нож."),false); return InteractionResult.CONSUME; }
        if (held.is(Items.GOLD_INGOT)) { if (held.getCount()>=48) { held.shrink(48); player.getInventory().add(new ItemStack(ModItems.BUREAU_HELMET.get())); player.getInventory().add(new ItemStack(ModItems.BUREAU_CHESTPLATE.get())); player.getInventory().add(new ItemStack(ModItems.BUREAU_LEGGINGS.get())); player.getInventory().add(new ItemStack(ModItems.BUREAU_BOOTS.get())); player.displayClientMessage(Component.literal("Получен полный комплект Униформы Бюро."),false); } else player.displayClientMessage(Component.literal("Полный комплект Бюро стоит 48 золотых слитков."),false); return InteractionResult.CONSUME; }
        if (held.is(Items.GOLD_NUGGET)) { if (held.getCount()>=5) { held.shrink(5); player.getInventory().add(new ItemStack(ModItems.VETERAN_FLASK.get())); player.displayClientMessage(Component.literal("Фляга Ветерана куплена за 5 золотых самородков."),false); } else player.displayClientMessage(Component.literal("Фляга стоит 5 золотых самородков."),false); return InteractionResult.CONSUME; }
        if (!duelFinished) { duelActive=true; setTarget(player); player.displayClientMessage(Component.literal("Мастер-Охотник: Начинаем спарринг. Покажи, чему научился."),false); } else player.displayClientMessage(Component.literal("Магазин: нож — 8 изумрудов; полный комплект — 48 золотых; фляга — 5 золотых самородков."),false);
        return InteractionResult.SUCCESS; }
    public boolean isDuelActive(){return duelActive;}
    public boolean tryParry(){ if(!duelActive || parryCooldown>0 || random.nextInt(4)!=0)return false; parryCooldown=25; return true; }
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) { controllers.add(new AnimationController<>(this,"main",3,state->{ if(dodgeCooldown>12) state.setAnimation(RawAnimation.begin().thenPlay("animation.master_hunter.dodge")); else if(state.isMoving()) state.setAnimation(RawAnimation.begin().thenLoop("animation.master_hunter.walk")); else state.setAnimation(RawAnimation.begin().thenLoop("animation.master_hunter.idle")); return PlayState.CONTINUE; })); }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache(){return cache;}
    @SubscribeEvent public static void duelStop(LivingHurtEvent event) { if (!(event.getEntity() instanceof MasterHunterEntity hunter) || hunter.level().isClientSide || hunter.duelFinished) return; if (!hunter.duelActive && event.getSource().getEntity() instanceof Player challenger) { hunter.duelActive=true; hunter.setTarget(challenger); } if (!hunter.duelActive) return; if(hunter.tryParry()){ event.setCanceled(true); if(event.getSource().getEntity() instanceof LivingEntity attacker){ attacker.knockback(.55, hunter.getX()-attacker.getX(), hunter.getZ()-attacker.getZ()); } hunter.playSound(SoundEvents.SHIELD_BLOCK, .8F, 1.4F); return; } float remaining=hunter.getHealth()-event.getAmount(); if (remaining<=1.0F) { event.setCanceled(true); hunter.setHealth(1.0F); hunter.duelActive=false; hunter.duelFinished=true; hunter.setInvulnerable(true); hunter.setTarget(null); hunter.getNavigation().stop(); hunter.level().players().forEach(p->p.displayClientMessage(Component.literal("Мастер-Охотник: Неплохо... но я дрался не всерьёз"),false)); if(event.getSource().getEntity() instanceof Player player){ player.setHealth(1.0F); player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.BLINDNESS,80,0)); player.knockback(.8, hunter.getX()-player.getX(), hunter.getZ()-player.getZ()); } hunter.playSound(SoundEvents.PLAYER_ATTACK_CRIT,1,0.7F); } }
}

package com.example.chainsawmanmod.event;
import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.*;
import com.example.chainsawmanmod.registry.ModItems;
import com.example.chainsawmanmod.network.ModNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.UUID;
@Mod.EventBusSubscriber(modid=ChainsawManMod.MOD_ID)
public class BureauArmorEvents {
 private static final UUID SPEED=UUID.fromString("afaf4a10-1100-4a10-9000-000000000001"), ATTACK_SPEED=UUID.fromString("afaf4a10-1100-4a10-9000-000000000005"), HEALTH=UUID.fromString("afaf4a10-1100-4a10-9000-000000000003"), DAMAGE=UUID.fromString("afaf4a10-1100-4a10-9000-000000000004");
 private static boolean full(Player p){return p.getInventory().armor.get(0).is(ModItems.BUREAU_BOOTS.get())&&p.getInventory().armor.get(1).is(ModItems.BUREAU_LEGGINGS.get())&&p.getInventory().armor.get(2).is(ModItems.BUREAU_CHESTPLATE.get())&&p.getInventory().armor.get(3).is(ModItems.BUREAU_HELMET.get());}
 @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){if(e.phase!=TickEvent.Phase.END||e.player.level().isClientSide)return; Player p=e.player; boolean set=full(p); boolean hunter=p.getCapability(ModCapabilities.PLAYER_DEVIL_DATA).map(d->d.hasContract(DevilContract.MASTER_HUNTER)).orElse(false); boolean hybrid=p.getCapability(ModCapabilities.PLAYER_DEVIL_DATA).map(PlayerDevilData::isHybrid).orElse(false); p.getCapability(ModCapabilities.PLAYER_DEVIL_DATA).ifPresent(d->{int old=d.getMaxBlood(); d.setMaxBlood(set&&hybrid?250:100); if(old!=d.getMaxBlood()&&p instanceof ServerPlayer sp)ModNetwork.sync(sp);});
 AttributeInstance speed=p.getAttribute(Attributes.MOVEMENT_SPEED), hp=p.getAttribute(Attributes.MAX_HEALTH), attack=p.getAttribute(Attributes.ATTACK_DAMAGE), attackSpeed=p.getAttribute(Attributes.ATTACK_SPEED);
 if(speed!=null){speed.removeModifier(SPEED); if(hunter)speed.addTransientModifier(new AttributeModifier(SPEED,"Hunter speed",set?.30:.25,AttributeModifier.Operation.MULTIPLY_TOTAL)); else if(set&&!hybrid)speed.addTransientModifier(new AttributeModifier(SPEED,"Bureau speed",.15,AttributeModifier.Operation.MULTIPLY_TOTAL));}
 if(attackSpeed!=null){attackSpeed.removeModifier(ATTACK_SPEED); if(hunter)attackSpeed.addTransientModifier(new AttributeModifier(ATTACK_SPEED,"Hunter attack speed",.20,AttributeModifier.Operation.MULTIPLY_TOTAL));}
 if(hp!=null){hp.removeModifier(HEALTH); if(set&&hunter)hp.addTransientModifier(new AttributeModifier(HEALTH,"Bureau hunter heart",2,AttributeModifier.Operation.ADDITION));}
 if (attack != null) {
    UUID hunterPowerUuid = UUID.fromString("afaf4a10-1100-4a10-9000-000000000006");
    attack.removeModifier(DAMAGE);
    attack.removeModifier(hunterPowerUuid);

    if (hunter) {
        attack.addTransientModifier(new AttributeModifier(
            DAMAGE,
            "Hunter damage",
            p.getMainHandItem().is(ModItems.HUNTER_KNIFE.get()) ? 8 : 4,
            AttributeModifier.Operation.ADDITION
        ));
    }
    if (set && hunter) {
        attack.addTransientModifier(new AttributeModifier(
            hunterPowerUuid,
            "Bureau hunter power",
            0.10,
            AttributeModifier.Operation.MULTIPLY_TOTAL
        ));
    }
}

 if(set&&hunter&&p.tickCount%20==0)p.heal(.1F);
 }
 @SubscribeEvent public static void hurt(LivingHurtEvent e){if(e.getEntity() instanceof Player p&&full(p)){boolean special=p.getCapability(ModCapabilities.PLAYER_DEVIL_DATA).map(d->d.hasContract(DevilContract.MASTER_HUNTER)).orElse(false); boolean hybrid=p.getCapability(ModCapabilities.PLAYER_DEVIL_DATA).map(PlayerDevilData::isHybrid).orElse(false); if(!special&&!hybrid)e.setAmount(e.getAmount()*.9F);}}
}

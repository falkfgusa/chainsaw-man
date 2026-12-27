package com.example.chainsawmanmod.client.render;

import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;
import software.bernie.geckolib.util.RenderUtils;

/** Анимируемая деталь облика (голова или наруч). */
public class DevilPart implements GeoAnimatable {
    private static final RawAnimation ENGINE = RawAnimation.begin().thenLoop("animation.devil.engine");

    private final String name;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public DevilPart(String name) {
        this.name = name;
    }

    public String name() {
        return name;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "engine", 0, state -> state.setAndContinue(ENGINE)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public double getTick(Object object) {
        return RenderUtils.getCurrentTick();
    }
}

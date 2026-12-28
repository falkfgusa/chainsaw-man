package com.example.chainsawmanmod.client.anim;

import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.core.util.Vec3f;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;

/** Слой анимации одного игрока: удары с двух рук, таран и бросок цепи. */
public class DevilAnimation implements IAnimation {
    private static final int SLASH_TICKS = 6;
    private static final int DASH_TICKS = 11;

    private final AbstractClientPlayer player;
    private int slash;
    private boolean slashRight;
    private int dash;
    private int chain;
    private float partial;

    public DevilAnimation(AbstractClientPlayer player) {
        this.player = player;
    }

    /** Руки чередуются. Пока взмах не дошёл до середины, новый не начинается. */
    public void slash() {
        if (slash <= SLASH_TICKS / 2 && dash == 0) {
            slash = SLASH_TICKS;
            slashRight = !slashRight;
        }
    }

    public void dash() {
        dash = DASH_TICKS;
        slash = 0;
        chain = 0;
    }

    public void chain(boolean active) {
        chain = active ? 40 : 0;
    }

    public boolean slashRight() {
        return slashRight;
    }

    /** @return 0..1, либо -1, когда взмаха нет */
    public float slashProgress(float partialTick) {
        return slash == 0 ? -1F : Mth.clamp((SLASH_TICKS - slash + partialTick) / SLASH_TICKS, 0F, 1F);
    }

    @Override
    public void tick() {
        if (slash > 0) slash--;
        if (dash > 0) dash--;
        if (chain > 0) chain--;
    }

    @Override
    public boolean isActive() {
        return slash > 0 || dash > 0 || chain > 0;
    }

    @Override
    public void setupAnim(float tickDelta) {
        partial = tickDelta;
    }

    @Override
    public Vec3f get3DTransform(String part, TransformType type, float tickDelta, Vec3f original) {
        if (type != TransformType.ROTATION) {
            return original;
        }
        if (dash > 0) {
            // Быстрый вход и плавный выход
            float weight = Mth.clamp(Math.min((DASH_TICKS - dash + partial) / 2F, (dash - partial) / 3F), 0F, 1F);
            return switch (part) {
                case "body" -> blend(original, -1.45F, 0F, 0F, weight);
                case "head" -> blend(original, -1.4F, 0F, 0F, weight); // лезвие лба смотрит вперёд
                case "rightArm" -> blend(original, 0.3F, 0F, 0.2F, weight);
                case "leftArm" -> blend(original, 0.3F, 0F, -0.2F, weight);
                case "rightLeg", "leftLeg" -> blend(original, 0F, 0F, 0F, weight);
                default -> original;
            };
        }
        if (slash > 0 && part.equals(slashRight ? "rightArm" : "leftArm")) {
            float p = slashProgress(partial);
            float side = slashRight ? 1F : -1F;
            float eased = p * p * (3F - 2F * p);
            float weight = Mth.clamp(Mth.sin(p * Mth.PI) * 2F, 0F, 1F);
            return blend(original, Mth.lerp(eased, -2.1F, -0.8F), side * Mth.lerp(eased, 1.3F, -0.9F),
                    side * 0.2F, weight);
        }
        if (chain > 0 && part.equals("rightArm")) {
            float headYaw = Mth.wrapDegrees(player.getViewYRot(partial)
                    - Mth.rotLerp(partial, player.yBodyRotO, player.yBodyRot));
            return new Vec3f(-Mth.HALF_PI + player.getViewXRot(partial) * Mth.DEG_TO_RAD,
                    headYaw * Mth.DEG_TO_RAD, 0F);
        }
        return original;
    }

    private static Vec3f blend(Vec3f from, float x, float y, float z, float weight) {
        return new Vec3f(Mth.lerp(weight, from.getX(), x), Mth.lerp(weight, from.getY(), y),
                Mth.lerp(weight, from.getZ(), z));
    }
}

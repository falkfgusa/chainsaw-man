package com.example.chainsawmanmod.client.anim;

import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.core.util.Vec3f;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;

/** Слой анимации одного игрока: удары с двух рук, вихрь и бросок цепи. */
public class DevilAnimation implements IAnimation {
    private static final int SLASH_TICKS = 6;
    private static final float SPIN_SPEED = Mth.PI / 3F; // оборот за 6 тиков
    private static final float LEAN = -0.45F;

    private final AbstractClientPlayer player;
    private int slash;
    private boolean slashRight;
    private boolean vortex;
    private int spinTicks;
    private int chain;
    private boolean flight;
    private boolean barrage;
    private boolean stance;
    private int ring;
    private int blades;
    private static final int FINISH_TICKS = 6;  // 0,3 с
    private int lunge;
    private int lungeTotal;
    private int finish;
    private boolean iaido;
    private float partial;

    public DevilAnimation(AbstractClientPlayer player) {
        this.player = player;
    }

    /** Руки чередуются. Пока взмах не дошёл до середины, новый не начинается. */
    public void slash() {
        if (slash <= SLASH_TICKS / 2 && !vortex) {
            slash = SLASH_TICKS;
            slashRight = !slashRight;
        }
    }

    public void vortex(boolean active) {
        vortex = active;
        spinTicks = 0;
        if (active) {
            slash = 0;
            chain = 0;
        }
    }

    public boolean isVortex() {
        return vortex;
    }

    /** Угол вращения в радианах. */
    public float spinAngle(float partialTick) {
        return (spinTicks + partialTick) * SPIN_SPEED;
    }

    public void chain(boolean active) {
        chain = active ? 40 : 0;
    }

    public void flight(boolean active) {
        flight = active;
        if (active) {
            slash = 0;
            chain = 0;
        }
    }

    public void barrage(boolean active) {
        barrage = active;
    }

    public void stance(boolean active) {
        stance = active;
    }

    public void lunge(int ticks) {
        lunge = lungeTotal = ticks;
    }

    /** Выпад, затем широкий замах. */
    public void iaido() {
        stance = false;
        lunge(6);
        iaido = true;
    }

    public void ring() {
        ring = 8;
    }

    /** Призрачные клинки залпа, ещё висящие за спиной. */
    public int blades() {
        return blades;
    }

    public void blades(int count) {
        blades = Math.max(0, count);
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
        if (ring > 0) ring--;
        if (finish > 0) finish--;
        if (lunge > 0 && --lunge == 0 && iaido) {
            iaido = false;
            finish = FINISH_TICKS;
        }
        if (vortex) spinTicks++;
        if (chain > 0) chain--;
    }

    @Override
    public boolean isActive() {
        return slash > 0 || vortex || chain > 0 || flight || barrage || stance || ring > 0 || lunge > 0 || finish > 0;
    }

    @Override
    public void setupAnim(float tickDelta) {
        partial = tickDelta;
    }

    @Override
    public Vec3f get3DTransform(String part, TransformType type, float tickDelta, Vec3f original) {
        if (type == TransformType.POSITION && stance && part.equals("body")) {
            return new Vec3f(original.getX(), original.getY() - 0.28F, original.getZ());
        }
        if (type != TransformType.ROTATION) {
            return original;
        }
        if (lunge > 0) {
            // Плавный вход и выход из горизонтального выпада
            float done = lungeTotal - lunge + partial;
            float w = Mth.clamp(Math.min(done / 2F, (lungeTotal - done) / 3F + (iaido ? 1F : 0F)), 0F, 1F);
            return switch (part) {
                case "body" -> blend(original, -1.4F, 0F, 0F, w);
                case "head" -> blend(original, -1.1F, 0F, 0F, w);
                case "rightArm" -> blend(original, 0.15F, 0F, 0.12F, w);
                case "leftArm" -> blend(original, 0.15F, 0F, -0.12F, w);
                case "rightLeg" -> blend(original, 0.25F, 0F, 0F, w);
                case "leftLeg" -> blend(original, -0.1F, 0F, 0F, w);
                default -> original;
            };
        }
        if (finish > 0) {
            float p = Mth.clamp((FINISH_TICKS - finish + partial) / FINISH_TICKS, 0F, 1F);
            float e = 1F - (1F - p) * (1F - p) * (1F - p);
            return switch (part) {
                case "body" -> new Vec3f(-0.3F, Mth.lerp(e, 0.9F, -0.9F), 0F);
                case "rightArm" -> new Vec3f(-1.55F, Mth.lerp(e, -1.3F, 1.5F), 0.3F);
                case "leftArm" -> new Vec3f(0.6F, 0F, -0.5F);
                case "rightLeg" -> new Vec3f(-0.7F, 0F, 0.1F);
                case "leftLeg" -> new Vec3f(0.6F, 0F, -0.1F);
                default -> original;
            };
        }
        if (vortex) {
            float weight = Mth.clamp((spinTicks + partial) / 3F, 0F, 1F);
            return switch (part) {
                case "body" -> spin(spinAngle(partial), LEAN * weight);
                case "rightArm" -> blend(original, -0.2F, 0F, 1.55F, weight); // клинки в стороны
                case "leftArm" -> blend(original, -0.2F, 0F, -1.55F, weight);
                case "rightLeg" -> blend(original, 0.2F, 0F, 0.15F, weight);
                case "leftLeg" -> blend(original, -0.2F, 0F, -0.15F, weight);
                case "head" -> blend(original, -0.2F, 0F, 0F, weight);
                default -> original;
            };
        }
        if (ring > 0) {
            float p = Mth.clamp((8 - ring + partial) / 8F, 0F, 1F);
            return switch (part) {
                case "body" -> new Vec3f(0F, p * Mth.TWO_PI, 0F);
                case "rightArm" -> new Vec3f(-0.3F, 0F, 1.5F);
                case "leftArm" -> new Vec3f(-0.3F, 0F, -1.5F);
                default -> original;
            };
        }
        if (stance) {
            // Низкий присед, правая рука на рукояти у левого бедра
            return switch (part) {
                case "body" -> new Vec3f(-0.45F, 0.4F, 0F);
                case "head" -> new Vec3f(0.1F, -0.3F, 0F);
                case "rightArm" -> new Vec3f(-0.6F, -0.95F, -0.1F);
                case "leftArm" -> new Vec3f(0.5F, 0.2F, -0.3F);
                case "rightLeg" -> new Vec3f(-0.95F, 0.15F, 0.1F);
                case "leftLeg" -> new Vec3f(0.85F, 0F, -0.15F);
                default -> original;
            };
        }
        if (barrage) {
            float shake = Mth.sin((player.tickCount + partial) * 2.5F) * 0.08F;
            return switch (part) {
                case "rightArm" -> new Vec3f(-0.5F + shake, 0F, 1.4F);
                case "leftArm" -> new Vec3f(-0.5F - shake, 0F, -1.4F);
                case "rightLeg" -> new Vec3f(0.15F, 0F, 0.15F);
                case "leftLeg" -> new Vec3f(-0.1F, 0F, -0.15F);
                default -> original;
            };
        }
        if (flight) {
            // Наклон по взгляду: горизонтально летим почти лёжа
            float lean = -Mth.clamp(1.2F + player.getViewXRot(partial) * Mth.DEG_TO_RAD, 0.2F, 2.0F);
            return switch (part) {
                case "body" -> new Vec3f(lean, 0F, 0F);
                case "head" -> new Vec3f(-0.9F, original.getY(), 0F);
                case "rightArm" -> new Vec3f(0.5F, 0F, 0.2F);
                case "leftArm" -> new Vec3f(0.5F, 0F, -0.2F);
                case "rightLeg", "leftLeg" -> new Vec3f(0.15F, 0F, 0F);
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

    /**
     * Наклон вперёд, внутри которого тело крутится вокруг своей оси: Rx(lean) * Ry(spin).
     * playerAnimator применяет углы в порядке Z, Y, X, поэтому раскладываем заново.
     */
    private static Vec3f spin(float spin, float lean) {
        float cs = Mth.cos(spin);
        float ss = Mth.sin(spin);
        float ct = Mth.cos(lean);
        float st = Mth.sin(lean);
        float x = (float) Mth.atan2(st, ct * cs);
        float y = (float) Math.asin(Mth.clamp(ct * ss, -1F, 1F));
        float z = (float) Mth.atan2(st * ss, cs);
        return new Vec3f(x, y, z);
    }

    private static Vec3f blend(Vec3f from, float x, float y, float z, float weight) {
        return new Vec3f(Mth.lerp(weight, from.getX(), x), Mth.lerp(weight, from.getY(), y),
                Mth.lerp(weight, from.getZ(), z));
    }
}

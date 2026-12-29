package com.example.chainsawmanmod.client;

import net.minecraft.client.Minecraft;

/** Последние КД с сервера; между пакетами клиент отсчитывает сам. */
public final class ClientAbilityState {
    private static int v;
    private static int g;
    private static int charges = -1;
    private static long received;

    private ClientAbilityState() {
    }

    public static void accept(int vTicks, int gTicks, int gCharges) {
        v = vTicks;
        g = gTicks;
        charges = gCharges;
        received = now();
    }

    static int vTicks() {
        return (int) Math.max(0, v - (now() - received));
    }

    static int gTicks() {
        return (int) Math.max(0, g - (now() - received));
    }

    static int charges() {
        return charges;
    }

    private static long now() {
        return Minecraft.getInstance().level == null ? 0 : Minecraft.getInstance().level.getGameTime();
    }
}

package com.dmzrevamp.client;

import com.dmzrevamp.DmzRevampMod;
import com.dmzrevamp.network.DmzRevampNetwork;
import com.dmzrevamp.network.DynamicGrowthInputC2SPacket;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.Set;

/** Reports keyboard/mouse button activity, including held buttons, without using movement as a proxy. */
@Mod.EventBusSubscriber(modid = DmzRevampMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class DynamicGrowthInputEvents {
    private static final Set<Long> HELD_BUTTONS = new HashSet<>();
    private static long lastPacketAt;

    private DynamicGrowthInputEvents() {}

    @SubscribeEvent
    public static void onKey(InputEvent.Key event) {
        long token = event.getKey();
        updateHeldButton(token, event.getAction());
        if (event.getAction() == GLFW.GLFW_PRESS || event.getAction() == GLFW.GLFW_REPEAT) reportInput();
    }

    @SubscribeEvent
    public static void onMouseButton(InputEvent.MouseButton event) {
        long token = Long.MIN_VALUE + event.getButton();
        updateHeldButton(token, event.getAction());
        if (event.getAction() == GLFW.GLFW_PRESS || event.getAction() == GLFW.GLFW_REPEAT) reportInput();
    }

    @SubscribeEvent
    public static void onMouseScroll(InputEvent.MouseScrollingEvent event) {
        reportInput();
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || HELD_BUTTONS.isEmpty()) return;
        reportInput();
    }

    private static void updateHeldButton(long token, int action) {
        if (action == GLFW.GLFW_PRESS || action == GLFW.GLFW_REPEAT) HELD_BUTTONS.add(token);
        else if (action == GLFW.GLFW_RELEASE) HELD_BUTTONS.remove(token);
    }

    private static void reportInput() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.getConnection() == null) return;
        long now = System.currentTimeMillis();
        if (now - lastPacketAt < 1000L) return;
        lastPacketAt = now;
        DmzRevampNetwork.CHANNEL.sendToServer(new DynamicGrowthInputC2SPacket());
    }
}

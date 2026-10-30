package com.dmzrevamp.network;

import com.dmzrevamp.revamp.growth.DynamicGrowthAfkTracker;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record DynamicGrowthInputC2SPacket() {
    public static void encode(DynamicGrowthInputC2SPacket packet, FriendlyByteBuf buffer) {}

    public static DynamicGrowthInputC2SPacket decode(FriendlyByteBuf buffer) {
        return new DynamicGrowthInputC2SPacket();
    }

    public static void handle(DynamicGrowthInputC2SPacket packet, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) DynamicGrowthAfkTracker.recordInput(player);
        });
        context.setPacketHandled(true);
    }
}

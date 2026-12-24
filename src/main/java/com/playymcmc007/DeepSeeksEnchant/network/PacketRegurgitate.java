package com.playymcmc007.DeepSeeksEnchant.network;

import com.playymcmc007.DeepSeeksEnchant.DeepSeeksEnchant;
import com.playymcmc007.DeepSeeksEnchant.server.ServerEvents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record PacketRegurgitate() implements CustomPacketPayload {
    public static final Type<PacketRegurgitate> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(DeepSeeksEnchant.MOD_ID, "regurgitate"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketRegurgitate> CODEC =
            StreamCodec.unit(new PacketRegurgitate());

    @Override
    public Type<PacketRegurgitate> type() {
        return TYPE;
    }

    public static void handle(PacketRegurgitate payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                ServerEvents.handleRegurgitation(player);
            }
        });
    }
}

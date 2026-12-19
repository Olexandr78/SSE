package com.sasha.survival.network;

import com.sasha.survival.entity.VolgaEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fmllegacy.network.NetworkEvent;

import java.util.function.Supplier;

public class VolgaControlPacket {
    private final float throttle;
    private final float brake;
    private final float steering;
    private final float clutch;
    private final int gear;

    public VolgaControlPacket(float throttle, float brake, float steering, float clutch, int gear) {
        this.throttle = throttle;
        this.brake = brake;
        this.steering = steering;
        this.clutch = clutch;
        this.gear = gear;
    }

    public static void encode(VolgaControlPacket packet, FriendlyByteBuf buffer) {
        buffer.writeFloat(packet.throttle);
        buffer.writeFloat(packet.brake);
        buffer.writeFloat(packet.steering);
        buffer.writeFloat(packet.clutch);
        buffer.writeInt(packet.gear);
    }

    public static VolgaControlPacket decode(FriendlyByteBuf buffer) {
        return new VolgaControlPacket(buffer.readFloat(), buffer.readFloat(),
            buffer.readFloat(), buffer.readFloat(), buffer.readInt());
    }

    public static void handle(VolgaControlPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null && player.getVehicle() instanceof VolgaEntity) {
                ((VolgaEntity) player.getVehicle()).applyDriverControls(
                    packet.throttle, packet.brake, packet.steering, packet.clutch, packet.gear);
            }
        });
        context.setPacketHandled(true);
    }
}

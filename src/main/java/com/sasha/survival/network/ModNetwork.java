package com.sasha.survival.network;

import com.sasha.survival.SashaMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fmllegacy.network.NetworkRegistry;
import net.minecraftforge.fmllegacy.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        new ResourceLocation(SashaMod.MOD_ID, "main"),
        () -> VERSION, VERSION::equals, VERSION::equals);

    private static boolean registered;

    private ModNetwork() {}

    public static void setup(net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            if (registered) return;
            CHANNEL.registerMessage(0, VolgaControlPacket.class,
                VolgaControlPacket::encode, VolgaControlPacket::decode, VolgaControlPacket::handle);
            registered = true;
        });
    }
}

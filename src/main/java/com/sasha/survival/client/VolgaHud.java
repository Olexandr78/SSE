package com.sasha.survival.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sasha.survival.SashaMod;
import com.sasha.survival.entity.VolgaEntity;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Locale;

/** Compact in-game dashboard shown only while driving the Volga. */
@Mod.EventBusSubscriber(modid = SashaMod.MOD_ID, value = Dist.CLIENT)
public final class VolgaHud {
    private VolgaHud() {}

    @SubscribeEvent
    public static void renderDashboard(RenderGameOverlayEvent.Text event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || !(minecraft.player.getVehicle() instanceof VolgaEntity)) return;

        VolgaEntity car = (VolgaEntity) minecraft.player.getVehicle();
        int gear = car.getGear();
        String gearText = gear == -1 ? "R" : Integer.toString(gear);
        double blocksPerSecond = car.getDeltaMovement().horizontalDistance() * 20.0D;
        int speedKmh = (int)Math.round(blocksPerSecond * 3.6D);
        int y = minecraft.getWindow().getGuiScaledHeight() - 34;
        PoseStack pose = event.getMatrixStack();

        minecraft.font.drawShadow(pose, "GAZ-24-10  |  " + speedKmh + " km/h", 8.0F, (float)y, 0xFFFFFF);
        minecraft.font.drawShadow(pose, "GEAR: " + gearText, 8.0F, (float)(y + 12), 0xFFE08A);
    }
}

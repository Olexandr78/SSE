package com.sasha.survival.client;

import com.sasha.survival.SashaMod;
import com.sasha.survival.entity.VolgaEntity;
import com.sasha.survival.network.ModNetwork;
import com.sasha.survival.network.VolgaControlPacket;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fmlclient.registry.ClientRegistry;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraft.client.util.InputConstants;
import org.lwjgl.glfw.GLFW;

import java.nio.FloatBuffer;

@Mod.EventBusSubscriber(modid = SashaMod.MOD_ID, value = Dist.CLIENT)
public final class VolgaControls {
    private static final String CATEGORY = "key.categories.sashasurvival.volga";
    private static final KeyMapping CLUTCH = new KeyMapping(
        "key.sashasurvival.volga_clutch", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_CONTROL, CATEGORY);
    private static final KeyMapping GEAR_1 = new KeyMapping(
        "key.sashasurvival.volga_gear1", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Z, CATEGORY);
    private static final KeyMapping GEAR_2 = new KeyMapping(
        "key.sashasurvival.volga_gear2", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_X, CATEGORY);
    private static final KeyMapping GEAR_3 = new KeyMapping(
        "key.sashasurvival.volga_gear3", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, CATEGORY);
    private static final KeyMapping GEAR_4 = new KeyMapping(
        "key.sashasurvival.volga_gear4", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, CATEGORY);
    private static final KeyMapping GEAR_R = new KeyMapping(
        "key.sashasurvival.volga_reverse", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, CATEGORY);

    private static int selectedGear = 1;
    private static int sendTimer;
    private static boolean configLoaded;
    private static int steeringAxis = 0;
    private static int throttleAxis = 1;
    private static int brakeAxis = 2;
    private static int clutchAxis = 3;
    private static boolean invertThrottle;
    private static boolean invertBrake;
    private static boolean invertClutch;

    private VolgaControls() {}

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ClientRegistry.registerKeyBinding(CLUTCH);
            ClientRegistry.registerKeyBinding(GEAR_1);
            ClientRegistry.registerKeyBinding(GEAR_2);
            ClientRegistry.registerKeyBinding(GEAR_3);
            ClientRegistry.registerKeyBinding(GEAR_4);
            ClientRegistry.registerKeyBinding(GEAR_R);
        });
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || minecraft.screen != null || !(player.getVehicle() instanceof VolgaEntity)) {
            sendTimer = 0;
            return;
        }

        loadConfig();
        boolean clutchKey = CLUTCH.isDown();
        if (clutchKey) {
            if (GEAR_1.consumeClick()) selectedGear = 1;
            if (GEAR_2.consumeClick()) selectedGear = 2;
            if (GEAR_3.consumeClick()) selectedGear = 3;
            if (GEAR_4.consumeClick()) selectedGear = 4;
            if (GEAR_R.consumeClick()) selectedGear = -1;
        } else {
            // Drain clicks while the clutch is not pressed: gear changes require clutch input.
            GEAR_1.consumeClick(); GEAR_2.consumeClick(); GEAR_3.consumeClick();
            GEAR_4.consumeClick(); GEAR_R.consumeClick();
        }

        float throttle;
        float brake;
        float steering;
        float clutch;
        int joystick = findJoystick();
        if (joystick >= 0) {
            FloatBuffer axes = GLFW.glfwGetJoystickAxes(joystick);
            steering = readAxis(axes, steeringAxis, 0.0F);
            throttle = pedal(axes, throttleAxis, invertThrottle);
            brake = pedal(axes, brakeAxis, invertBrake);
            clutch = clutchAxis >= 0 && axes != null && axes.limit() > clutchAxis
                ? pedal(axes, clutchAxis, invertClutch) : (clutchKey ? 1.0F : 0.0F);
        } else {
            throttle = minecraft.options.keyUp.isDown() ? 1.0F : 0.0F;
            brake = minecraft.options.keyDown.isDown() ? 1.0F : 0.0F;
            steering = (minecraft.options.keyRight.isDown() ? 1.0F : 0.0F)
                - (minecraft.options.keyLeft.isDown() ? 1.0F : 0.0F);
            clutch = clutchKey ? 1.0F : 0.0F;
        }

        if (++sendTimer >= 1) {
            sendTimer = 0;
            ModNetwork.CHANNEL.sendToServer(
                new VolgaControlPacket(throttle, brake, steering, clutch, selectedGear));
        }
    }

    private static int findJoystick() {
        for (int id = GLFW.GLFW_JOYSTICK_1; id <= GLFW.GLFW_JOYSTICK_LAST; id++) {
            if (GLFW.glfwJoystickPresent(id)) return id;
        }
        return -1;
    }

    private static float readAxis(FloatBuffer axes, int index, float fallback) {
        if (axes == null || index < 0 || axes.limit() <= index) return fallback;
        float value = axes.get(index);
        return Math.abs(value) < 0.06F ? 0.0F : Math.max(-1.0F, Math.min(1.0F, value));
    }

    private static float pedal(FloatBuffer axes, int index, boolean inverted) {
        if (axes == null || index < 0 || axes.limit() <= index) return 0.0F;
        float raw = Math.max(-1.0F, Math.min(1.0F, axes.get(index)));
        float value = (raw + 1.0F) * 0.5F;
        if (inverted) value = 1.0F - value;
        return value < 0.04F ? 0.0F : value;
    }

    private static void loadConfig() {
        if (configLoaded) return;
        configLoaded = true;
        java.nio.file.Path path = net.minecraftforge.fml.loading.FMLPaths.CONFIGDIR.get()
            .resolve("sashasurvival-volga.properties");
        java.util.Properties properties = new java.util.Properties();
        try {
            if (java.nio.file.Files.exists(path)) {
                try (java.io.InputStream input = java.nio.file.Files.newInputStream(path)) {
                    properties.load(input);
                }
            } else {
                properties.setProperty("steering_axis", "0");
                properties.setProperty("throttle_axis", "1");
                properties.setProperty("brake_axis", "2");
                properties.setProperty("clutch_axis", "3");
                properties.setProperty("invert_throttle", "false");
                properties.setProperty("invert_brake", "false");
                properties.setProperty("invert_clutch", "false");
                java.nio.file.Files.createDirectories(path.getParent());
                try (java.io.OutputStream output = java.nio.file.Files.newOutputStream(path)) {
                    properties.store(output, "SSE Volga wheel axes. Set an axis to -1 to use keyboard input.");
                }
            }
            steeringAxis = Integer.parseInt(properties.getProperty("steering_axis", "0"));
            throttleAxis = Integer.parseInt(properties.getProperty("throttle_axis", "1"));
            brakeAxis = Integer.parseInt(properties.getProperty("brake_axis", "2"));
            clutchAxis = Integer.parseInt(properties.getProperty("clutch_axis", "3"));
            invertThrottle = Boolean.parseBoolean(properties.getProperty("invert_throttle", "false"));
            invertBrake = Boolean.parseBoolean(properties.getProperty("invert_brake", "false"));
            invertClutch = Boolean.parseBoolean(properties.getProperty("invert_clutch", "false"));
        } catch (Exception ignored) {
            steeringAxis = 0; throttleAxis = 1; brakeAxis = 2; clutchAxis = 3;
        }
    }
}

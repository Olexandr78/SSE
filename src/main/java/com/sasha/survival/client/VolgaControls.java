package com.sasha.survival.client;

import com.mojang.blaze3d.platform.InputConstants;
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
import org.lwjgl.glfw.GLFW;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;

/** Keyboard + DirectInput/GLFW wheel support for the GAZ-24-10. */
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
    private static boolean wasDriving;
    private static boolean configLoaded;
    private static int steeringAxis = 0;
    private static String pedalMode = "combined";
    private static int pedalAxis = 1;
    private static int throttleAxis = -1;
    private static int brakeAxis = -1;
    private static int clutchButton = 4;
    private static int gearDownButton = 6;
    private static int gearUpButton = 7;
    private static int joystickId = -1;
    private static boolean invertSteering;
    private static boolean invertCombinedPedals;
    private static boolean invertThrottle;
    private static boolean invertBrake;
    private static boolean invertClutch;
    private static boolean previousGearUp;
    private static boolean previousGearDown;

    private VolgaControls() {}

    public static void registerKeyBindings() {
        net.minecraftforge.fmlclient.registry.ClientRegistry.registerKeyBinding(CLUTCH);
        net.minecraftforge.fmlclient.registry.ClientRegistry.registerKeyBinding(GEAR_1);
        net.minecraftforge.fmlclient.registry.ClientRegistry.registerKeyBinding(GEAR_2);
        net.minecraftforge.fmlclient.registry.ClientRegistry.registerKeyBinding(GEAR_3);
        net.minecraftforge.fmlclient.registry.ClientRegistry.registerKeyBinding(GEAR_4);
        net.minecraftforge.fmlclient.registry.ClientRegistry.registerKeyBinding(GEAR_R);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || minecraft.screen != null || !(player.getVehicle() instanceof VolgaEntity)) {
            wasDriving = false;
            previousGearUp = false;
            previousGearDown = false;
            return;
        }

        VolgaEntity car = (VolgaEntity) player.getVehicle();
        if (!wasDriving) selectedGear = car.getGear();
        wasDriving = true;
        loadConfig();

        int joystick = findJoystick();
        FloatBuffer axes = joystick >= 0 ? GLFW.glfwGetJoystickAxes(joystick) : null;
        ByteBuffer buttons = joystick >= 0 ? GLFW.glfwGetJoystickButtons(joystick) : null;

        float keyboardSteering = (minecraft.options.keyRight.isDown() ? 1.0F : 0.0F)
            - (minecraft.options.keyLeft.isDown() ? 1.0F : 0.0F);
        float steering = axes != null && steeringAxis >= 0
            ? readAxis(axes, steeringAxis, keyboardSteering) : keyboardSteering;
        if (invertSteering) steering = -steering;

        float throttle;
        float brake;
        if (axes != null && pedalMode.equalsIgnoreCase("combined") && pedalAxis >= 0
                && axes.limit() > pedalAxis) {
            // On the EGW102 DirectInput profile the two pedals share one axis.
            float combined = axes.get(pedalAxis);
            if (invertCombinedPedals) combined = -combined;
            throttle = Math.max(0.0F, -combined);
            brake = Math.max(0.0F, combined);
        } else if (axes != null && pedalMode.equalsIgnoreCase("split")) {
            throttle = throttleAxis >= 0
                ? pedal(axes, throttleAxis, invertThrottle)
                : (minecraft.options.keyUp.isDown() ? 1.0F : 0.0F);
            brake = brakeAxis >= 0
                ? pedal(axes, brakeAxis, invertBrake)
                : (minecraft.options.keyDown.isDown() ? 1.0F : 0.0F);
        } else {
            throttle = minecraft.options.keyUp.isDown() ? 1.0F : 0.0F;
            brake = minecraft.options.keyDown.isDown() ? 1.0F : 0.0F;
        }

        boolean hasWheelClutch = buttons != null && clutchButton >= 0 && buttons.limit() > clutchButton;
        float clutch = hasWheelClutch
            ? (isButtonDown(buttons, clutchButton) ? 1.0F : 0.0F)
            : (CLUTCH.isDown() ? 1.0F : 0.0F);
        if (invertClutch) clutch = 1.0F - clutch;

        boolean gearUp = isButtonDown(buttons, gearUpButton);
        boolean gearDown = isButtonDown(buttons, gearDownButton);
        if (clutch > 0.65F) {
            if (rising(gearUp, previousGearUp)) {
                selectedGear = selectedGear == -1 ? 1 : Math.min(4, selectedGear + 1);
            }
            if (rising(gearDown, previousGearDown)) {
                selectedGear = selectedGear <= 1 ? -1 : selectedGear - 1;
            }
            if (GEAR_1.consumeClick()) selectedGear = 1;
            if (GEAR_2.consumeClick()) selectedGear = 2;
            if (GEAR_3.consumeClick()) selectedGear = 3;
            if (GEAR_4.consumeClick()) selectedGear = 4;
            if (GEAR_R.consumeClick()) selectedGear = -1;
        } else {
            GEAR_1.consumeClick();
            GEAR_2.consumeClick();
            GEAR_3.consumeClick();
            GEAR_4.consumeClick();
            GEAR_R.consumeClick();
        }
        previousGearUp = gearUp;
        previousGearDown = gearDown;

        ModNetwork.CHANNEL.sendToServer(
            new VolgaControlPacket(throttle, brake, steering, clutch, selectedGear));
    }

    private static boolean rising(boolean current, boolean previous) {
        return current && !previous;
    }

    private static boolean isButtonDown(ByteBuffer buttons, int index) {
        return buttons != null && index >= 0 && buttons.limit() > index
            && buttons.get(index) == GLFW.GLFW_PRESS;
    }

    private static int findJoystick() {
        if (joystickId >= 0) return GLFW.glfwJoystickPresent(joystickId) ? joystickId : -1;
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
                properties.setProperty("pedal_mode", "combined");
                properties.setProperty("pedal_axis", "1");
                properties.setProperty("throttle_axis", "-1");
                properties.setProperty("brake_axis", "-1");
                properties.setProperty("clutch_button", "4");
                properties.setProperty("gear_down_button", "6");
                properties.setProperty("gear_up_button", "7");
                properties.setProperty("joystick_id", "-1");
                properties.setProperty("invert_steering", "false");
                properties.setProperty("invert_combined_pedals", "false");
                properties.setProperty("invert_throttle", "false");
                properties.setProperty("invert_brake", "false");
                properties.setProperty("invert_clutch", "false");
                java.nio.file.Files.createDirectories(path.getParent());
                try (java.io.OutputStream output = java.nio.file.Files.newOutputStream(path)) {
                    properties.store(output, "EGW102 DirectInput defaults. Button numbers are zero-based; -1 selects keyboard/auto.");
                }
            }
            steeringAxis = Integer.parseInt(properties.getProperty("steering_axis", "0"));
            pedalMode = properties.getProperty("pedal_mode", "combined");
            pedalAxis = Integer.parseInt(properties.getProperty("pedal_axis", "1"));
            throttleAxis = Integer.parseInt(properties.getProperty("throttle_axis", "-1"));
            brakeAxis = Integer.parseInt(properties.getProperty("brake_axis", "-1"));
            clutchButton = Integer.parseInt(properties.getProperty("clutch_button", "4"));
            gearDownButton = Integer.parseInt(properties.getProperty("gear_down_button", "6"));
            gearUpButton = Integer.parseInt(properties.getProperty("gear_up_button", "7"));
            joystickId = Integer.parseInt(properties.getProperty("joystick_id", "-1"));
            invertSteering = Boolean.parseBoolean(properties.getProperty("invert_steering", "false"));
            invertCombinedPedals = Boolean.parseBoolean(properties.getProperty("invert_combined_pedals", "false"));
            invertThrottle = Boolean.parseBoolean(properties.getProperty("invert_throttle", "false"));
            invertBrake = Boolean.parseBoolean(properties.getProperty("invert_brake", "false"));
            invertClutch = Boolean.parseBoolean(properties.getProperty("invert_clutch", "false"));
        } catch (Exception ignored) {
            steeringAxis = 0;
            pedalMode = "combined";
            pedalAxis = 1;
            clutchButton = 4;
            gearDownButton = 6;
            gearUpButton = 7;
            joystickId = -1;
        }
    }
}

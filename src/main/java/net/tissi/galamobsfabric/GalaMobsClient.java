package net.tissi.galamobsfabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class GalaMobsClient implements ClientModInitializer {
    public static KeyBinding toggleShellwiseESPKey;
    public static KeyBinding toggleHideonleafESPKey;
    public static KeyBinding toggleJawbusESPKey;
    public static KeyBinding toggleBoxKey;
    public static KeyBinding toggleInvisibugESPKey;
    static boolean shellwiseEspEnabled = false;
    static boolean hideonleafEspEnabled = false;
    static boolean jawbusEspEnabled = false;
    static boolean boxesEnabled = true;
    static boolean invisibugEspEnabled = false;

    @Override
    public void onInitializeClient() {
        // Register keybinding
        toggleShellwiseESPKey = new KeyBinding(
                "key.galamobs.toggle_shellwise_esp",                  // translation key for the keybind description
                InputUtil.Type.KEYSYM,                               // type of input (keyboard keys)
                GLFW.GLFW_KEY_F6,                                    // keycode value for F6
                "category.galamobs"                                           // category for grouping keybinds in controls menu
        );

        KeyBindingHelper.registerKeyBinding(toggleShellwiseESPKey);
        // Hook into the client tick to listen for key presses
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (toggleShellwiseESPKey.wasPressed() && client.player != null) {
                shellwiseEspEnabled = !shellwiseEspEnabled;
                System.out.println("Shellwise ESP toggled: " + (shellwiseEspEnabled ? "ON" : "OFF"));
                client.player.sendMessage(Text.literal("§7[GalaMobs] §5Shellwise §fESP toggle: " + (shellwiseEspEnabled ? "§aEnabled" : "§cDisabled")), false);
            }
        });

        toggleHideonleafESPKey = new KeyBinding(
                "key.galamobs.toggle_hideonleaf_esp",                  // translation key for the keybind description
                InputUtil.Type.KEYSYM,                               // type of input (keyboard keys)
                GLFW.GLFW_KEY_F7,                                    // keycode value for F7
                "category.galamobs"                                           // category for grouping keybinds in controls menu
        );

        KeyBindingHelper.registerKeyBinding(toggleHideonleafESPKey);
        // Hook into the client tick to listen for key presses
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (toggleHideonleafESPKey.wasPressed() && client.player != null) {
                hideonleafEspEnabled = !hideonleafEspEnabled;
                System.out.println("Hideonleaf ESP toggled: " + (hideonleafEspEnabled ? "ON" : "OFF"));
                client.player.sendMessage(Text.literal("§7[GalaMobs] §fHideonleaf §fESP toggle: " + (hideonleafEspEnabled ? "§aEnabled" : "§cDisabled")), false);
            }
        });

        toggleJawbusESPKey = new KeyBinding(
                "key.galamobs.toggle_jawbus_esp",                  // translation key for the keybind description
                InputUtil.Type.KEYSYM,                               // type of input (keyboard keys)
                GLFW.GLFW_KEY_F8,                                    // keycode value for F6
                "category.galamobs"                                           // category for grouping keybinds in controls menu
        );

        KeyBindingHelper.registerKeyBinding(toggleJawbusESPKey);
        // Hook into the client tick to listen for key presses
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (toggleJawbusESPKey.wasPressed() && client.player != null) {
                jawbusEspEnabled = !jawbusEspEnabled;
                System.out.println("Jawbus ESP toggled: " + (jawbusEspEnabled ? "ON" : "OFF"));
                client.player.sendMessage(Text.literal("§7[GalaMobs] §dJawbus §fESP toggle: " + (jawbusEspEnabled ? "§aEnabled" : "§cDisabled")), false);
            }
        });

        toggleBoxKey = new KeyBinding(
                "key.galamobs.toggle_box",                  // translation key for the keybind description
                InputUtil.Type.KEYSYM,                               // type of input (keyboard keys)
                GLFW.GLFW_KEY_F9,                                    // keycode value for F6
                "category.galamobs"                                           // category for grouping keybinds in controls menu
        );

        KeyBindingHelper.registerKeyBinding(toggleBoxKey);
        // Hook into the client tick to listen for key presses
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (toggleBoxKey.wasPressed() && client.player != null) {
                boxesEnabled = !boxesEnabled;
                System.out.println("Boxes toggled: " + (boxesEnabled ? "ON" : "OFF"));
                client.player.sendMessage(Text.literal("§7[GalaMobs] §fBox toggle: " + (boxesEnabled ? "§aEnabled" : "§cDisabled")), false);
            }
        });

        toggleInvisibugESPKey = new KeyBinding(
                "key.galamobs.toggle_invisibug_esp",                  // translation key for the keybind description
                InputUtil.Type.KEYSYM,                               // type of input (keyboard keys)
                GLFW.GLFW_KEY_F10,                                    // keycode value for F6
                "category.galamobs"                                           // category for grouping keybinds in controls menu
        );

        KeyBindingHelper.registerKeyBinding(toggleInvisibugESPKey);
        // Hook into the client tick to listen for key presses
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (toggleInvisibugESPKey.wasPressed() && client.player != null) {
                invisibugEspEnabled = !invisibugEspEnabled;
                System.out.println("Invisibug ESP toggled: " + (invisibugEspEnabled ? "ON" : "OFF"));
                client.player.sendMessage(Text.literal("§7[GalaMobs] §1Invisibug §fESP toggle: " + (invisibugEspEnabled ? "§aEnabled" : "§cDisabled")), false);
            }
        });

        ClientTickHandler.register();
    }
}

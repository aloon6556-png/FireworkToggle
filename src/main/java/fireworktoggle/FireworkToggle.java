package fireworktoggle;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.options.KeyBinding;
import net.ornithemc.osl.entrypoints.api.client.ClientModInitializer;
import net.ornithemc.osl.keybinds.api.KeybindEvents;
import net.ornithemc.osl.keybinds.api.KeybindRegistry;
import net.ornithemc.osl.lifecycle.api.client.MinecraftClientEvents;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class FireworkToggle implements ClientModInitializer {
    private static final Logger LOGGER = LogManager.getLogger("Firework Toggle");
    private static final String KEY = "show_particles";

    private static KeyBinding toggleKey;
    private static boolean showParticles = true;
    private static Runnable oneConfigSync;

    @Override
    public void initClient() {
        load();
        KeybindEvents.REGISTER_KEYBINDS.register(() ->
                toggleKey = KeybindRegistry.register("Toggle Firework Particles", Keyboard.KEY_J, "Firework Toggle"));
        MinecraftClientEvents.TICK_END.register(FireworkToggle::tick);
        if (FabricLoader.getInstance().isModLoaded("oneconfig")) {
            oneConfigSync = addToOneConfig();
        }
    }

    public static boolean showParticles() {
        return showParticles;
    }

    public static void setShowParticles(boolean show) {
        if (show != showParticles) {
            showParticles = show;
            save();
        }
    }

    private static void tick(Minecraft minecraft) {
        if (oneConfigSync != null) {
            oneConfigSync.run();
        }
        while (toggleKey != null && toggleKey.consumeClick()) {
            setShowParticles(!showParticles);
            minecraft.gui.setOverlayMessage(
                    "Firework Particles: " + (showParticles ? "\u00a7aON" : "\u00a7cOFF"), false);
        }
    }

    // Loaded by name, so OneConfig's classes are never touched when it is not installed.
    private static Runnable addToOneConfig() {
        try {
            return (Runnable) Class.forName("fireworktoggle.oneconfig.FireworkToggleConfig")
                    .getMethod("register").invoke(null);
        } catch (ReflectiveOperationException | LinkageError e) {
            LOGGER.warn("Could not add Firework Toggle to OneConfig", e);
            return null;
        }
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("fireworktoggle.properties");
    }

    private static void load() {
        if (!Files.exists(file())) {
            return;
        }
        try (Reader in = Files.newBufferedReader(file(), StandardCharsets.UTF_8)) {
            Properties properties = new Properties();
            properties.load(in);
            showParticles = !"false".equals(properties.getProperty(KEY));
        } catch (IOException | IllegalArgumentException e) {
            LOGGER.warn("Could not read {}", file(), e);
        }
    }

    private static void save() {
        Properties properties = new Properties();
        properties.setProperty(KEY, Boolean.toString(showParticles));
        try (Writer out = Files.newBufferedWriter(file(), StandardCharsets.UTF_8)) {
            properties.store(out, null);
        } catch (IOException e) {
            LOGGER.warn("Could not save {}", file(), e);
        }
    }
}

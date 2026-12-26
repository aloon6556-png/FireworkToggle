package fireworktoggle.oneconfig;

import fireworktoggle.FireworkToggle;
import org.polyfrost.oneconfig.api.config.v1.Config;
import org.polyfrost.oneconfig.api.config.v1.Property;
import org.polyfrost.oneconfig.api.config.v1.Tree;
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch;

/** The page in the OneConfig menu. The mod's own file stays the source of truth. */
public final class FireworkToggleConfig extends Config {
    private static FireworkToggleConfig instance;

    // OneConfig also puts a switch called "enabled" on the mod's card in its list of mods.
    @Switch(title = "Firework Particles", description = "Show firework sparks and flashes. Also on a key, J by default.")
    public boolean enabled = true;

    private FireworkToggleConfig() {
        super("fireworktoggle-oneconfig.json", "Firework Toggle", Category.QOL);
    }

    public static Runnable register() {
        instance = new FireworkToggleConfig();
        return FireworkToggleConfig::sync;
    }

    // Copies a change made with the key into the page.
    private static void sync() {
        if (instance.tree != null && instance.enabled != FireworkToggle.showParticles()) {
            instance.pull();
        }
    }

    @Override
    protected void onInitialized(Tree tree) {
        pull();
        Property<Boolean> property = Property.recast(getProperty("enabled"));
        property.addCallback(value -> {
            FireworkToggle.setShowParticles(value);
            return false;
        });
    }

    private void pull() {
        Property<?> property = getProperty("enabled");
        if (property != null) {
            property.setAsSilently(FireworkToggle.showParticles());
        }
    }
}

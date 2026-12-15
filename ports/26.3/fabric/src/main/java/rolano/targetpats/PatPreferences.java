package rolano.targetpats;

import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.LoggerFactory;

public final class PatPreferences {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("patpat-fgm-support.properties");
    private static boolean allowed = true, sound = true, hand = true;
    private PatPreferences() {}

    static void load() {
        if (!Files.isRegularFile(FILE)) return;
        try {
            var raw = Files.readString(FILE).strip();
            if (raw.equals("true") || raw.equals("false")) {
                allowed = Boolean.parseBoolean(raw);
                return;
            }
            var options = new Properties();
            options.load(new StringReader(raw));
            allowed = Boolean.parseBoolean(options.getProperty("allowed", "true"));
            sound = Boolean.parseBoolean(options.getProperty("sound", "true"));
            hand = Boolean.parseBoolean(options.getProperty("hand", "true"));
        } catch (IOException | IllegalArgumentException e) {
            LoggerFactory.getLogger("patpat_fgm_support").warn("Could not read settings", e);
        }
    }

    public static boolean allowed() { return allowed; }
    public static boolean sound() { return sound; }
    public static boolean hand() { return hand; }
    static void toggleAllowed() { allowed = !allowed; save(); }
    static void toggleSound() { sound = !sound; save(); }
    static void toggleHand() { hand = !hand; save(); }

    private static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, "allowed=" + allowed + "\nsound=" + sound + "\nhand=" + hand + "\n");
        } catch (IOException e) {
            LoggerFactory.getLogger("patpat_fgm_support").warn("Could not save settings", e);
        }
    }
}

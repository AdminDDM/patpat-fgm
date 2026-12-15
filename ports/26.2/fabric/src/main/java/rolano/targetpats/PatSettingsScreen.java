package rolano.targetpats;

import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class PatSettingsScreen extends Screen {
    private final Screen parent;

    public PatSettingsScreen(Screen parent) {
        super(Component.translatable("settings.patpat_fgm_support.title"));
        this.parent = parent;
    }

    @Override public boolean isPauseScreen() { return false; }
    @Override public void onClose() { if (minecraft != null) minecraft.gui.setScreen(parent); }

    @Override protected void init() {
        int y = Math.max(34, height / 2 - 44);
        addToggle("allowed", PatPreferences::allowed, PatClient::toggle, y);
        addToggle("sound", PatPreferences::sound, PatPreferences::toggleSound, y + 24);
        addToggle("hand", PatPreferences::hand, PatPreferences::toggleHand, y + 48);
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
            .bounds(width / 2 - 60, y + 80, 120, 20).build());
    }

    private void addToggle(String key, BooleanSupplier value, Runnable toggle, int y) {
        int w = Math.min(290, width - 16);
        addRenderableWidget(Button.builder(label(key, value.getAsBoolean()), b -> {
            toggle.run();
            b.setMessage(label(key, value.getAsBoolean()));
        }).bounds((width - w) / 2, y, w, 20).build());
    }

    private static Component label(String key, boolean value) {
        return Component.translatable("settings.patpat_fgm_support." + key,
            Component.translatable(value ? "options.on" : "options.off"));
    }

    @Override public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(font, title, width / 2, Math.max(34, height / 2 - 44) - 19, 0xFFFFFFFF);
    }
}

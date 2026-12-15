package rolano.targetpats;

import net.lopymine.patpat.client.config.PatPatClientConfig;
import net.lopymine.patpat.client.config.resourcepack.PlayerConfig;
import net.lopymine.patpat.client.resourcepack.PatPatClientSoundManager;
import net.lopymine.patpat.entity.PatEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

final class TargetedPatSound {
    private TargetedPatSound() {
    }

    static void play(Player target) {
        var client = Minecraft.getInstance();
        if (!PatPreferences.sound() || client.player == null || client.level == null) return;
        var settings = PatPatClientConfig.getInstance().getSoundsConfig();
        PatPatClientSoundManager.playSound(
                new PatEntity(target, PlayerConfig.currentSession()),
                client.player,
                settings.getSoundsVolume()
        );
    }
}

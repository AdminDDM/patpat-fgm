package rolano.targetpats;
import java.util.List;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.*;
public final class MixinGate implements IMixinConfigPlugin {
    public void onLoad(String p) {}
    public String getRefMapperConfig() { return null; }
    public boolean shouldApplyMixin(String t,String m) { return hasClientMods(); }
    public static boolean hasClientMods() {
        var loader=FabricLoader.getInstance();
        return loader.getModContainer("female_gender_mod").map(x->Set.of("5.0.0","5.1.0").contains(x.getMetadata().getVersion().getFriendlyString())).orElse(false)
            && loader.getModContainer("patpat").map(x->x.getMetadata().getVersion().getFriendlyString().equals("1.3.2+26.3+fabric")).orElse(false);
    }
    public void acceptTargets(Set<String> a,Set<String> b) {}
    public List<String> getMixins() { return null; }
    public void preApply(String t,ClassNode n,String m,IMixinInfo i) {}
    public void postApply(String t,ClassNode n,String m,IMixinInfo i) {}
}


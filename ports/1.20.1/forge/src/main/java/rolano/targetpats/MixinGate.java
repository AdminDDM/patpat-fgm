package rolano.targetpats;
import java.util.List;
import java.util.Set;
import net.minecraftforge.fml.loading.FMLLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.*;
public final class MixinGate implements IMixinConfigPlugin {
    public void onLoad(String p) {}
    public String getRefMapperConfig() { return null; }
    public boolean shouldApplyMixin(String t,String m) { return hasClientMods(); }
    public static boolean hasClientMods() {
        var loading=FMLLoader.getLoadingModList();
        return FMLLoader.getDist().isClient() && loading != null
            && loading.getMods().stream().anyMatch(x->x.getModId().equals("wildfire_gender")&&x.getVersion().toString().equals("1.20.1-3.0.1"))
            && loading.getMods().stream().anyMatch(x->x.getModId().equals("patpat")&&x.getVersion().toString().equals("1.3.1+1.20.1+forge"));
    }
    public void acceptTargets(Set<String> a,Set<String> b) {}
    public List<String> getMixins() { return null; }
    public void preApply(String t,ClassNode n,String m,IMixinInfo i) {}
    public void postApply(String t,ClassNode n,String m,IMixinInfo i) {}
}

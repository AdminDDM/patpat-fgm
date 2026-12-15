package rolano.targetpats;
import java.util.List;
import java.util.Set;
import net.neoforged.fml.loading.FMLLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.*;
public final class MixinGate implements IMixinConfigPlugin {
    public void onLoad(String p) {}
    public String getRefMapperConfig() { return null; }
    public boolean shouldApplyMixin(String t,String m) { return hasClientMods(); }
    public static boolean hasClientMods() {
        var loader=FMLLoader.getCurrent();
        if(!loader.getDist().isClient())return false;
        return version("female_gender_mod").matches("5\\.[01]\\.0") && version("patpat").equals("1.3.2+26.3+neoforge");
    }
    private static String version(String id) {
        var file=FMLLoader.getCurrent().getLoadingModList().getModFileById(id);
        if(file==null)return "";
        return file.getMods().stream().filter(mod->mod.getModId().equals(id))
            .map(mod->mod.getVersion().toString()).findFirst().orElse("");
    }
    public void acceptTargets(Set<String> a,Set<String> b) {}
    public List<String> getMixins() { return null; }
    public void preApply(String t,ClassNode n,String m,IMixinInfo i) {}
    public void postApply(String t,ClassNode n,String m,IMixinInfo i) {}
}

import de.macirisfix.MacIrisCrashFix;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GLCapabilities;
import com.mojang.blaze3d.systems.RenderSystem;
import org.spongepowered.asm.mixin.injection.Inject;
import testapi.State;
import java.util.List;

public class TestFix {
    private static void expect(String... events) {
        if (!State.events.equals(List.of(events))) throw new AssertionError(State.events.toString());
        State.events.clear();
    }
    public static void main(String[] args) throws Exception {
        if (args[0].equals("linux")) {
            MacIrisCrashFix.beforeRendererDeletion(); expect();
            System.out.println("PASS: non-macOS no-op"); return;
        }
        MacIrisCrashFix.beforeRendererDeletion(); expect("finish","drain");
        RenderSystem.recurse = true;
        MacIrisCrashFix.beforeRendererDeletion(); expect("finish","drain");
        RenderSystem.recurse = false;
        GL.caps = null;
        MacIrisCrashFix.beforeRendererDeletion(); expect();
        GL.caps = new GLCapabilities(); GL.caps.glFinish = 0;
        MacIrisCrashFix.beforeRendererDeletion(); expect();
        GL.caps.glFinish = 1;
        RenderSystem.renderThread = false;
        MacIrisCrashFix.beforeRendererDeletion(); expect();
        RenderSystem.renderThread = true;
        MacIrisCrashFix.beforeRendererDeletion(); expect("finish","drain");
        var cls = Class.forName("de.macirisfix.mixin.SodiumWorldRendererMixin");
        var method = cls.getDeclaredMethod("macirisfix$drainFencesBeforeDeletion", org.spongepowered.asm.mixin.injection.callback.CallbackInfo.class);
        Inject ann = method.getAnnotation(Inject.class);
        if (!ann.method()[0].equals("deleteRendererState()V") || !ann.at()[0].value().equals("HEAD") || ann.remap() || ann.require()!=1) throw new AssertionError("Mixin metadata");
        System.out.println("PASS: GL finish then fence drain, reentry guard, absent GL context, invalid GL pointer, non-render thread, repeat call, injection metadata");
    }
}

package de.macirisfix;

import com.mojang.blaze3d.systems.RenderSystem;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11C;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Locale;

/**
 * Experimental client-side mitigation for Iris issue #3529.
 * Run on the render thread before Sodium destroys the current renderer.
 */
public final class MacIrisCrashFix {
    private static final Logger LOG = LoggerFactory.getLogger("MacIrisCrashFix");
    private static final boolean MAC = System.getProperty("os.name", "")
        .toLowerCase(Locale.ROOT).startsWith("mac");
    private static boolean draining;

    private MacIrisCrashFix() {}

    public static void beforeRendererDeletion() {
        if (!MAC || draining || !RenderSystem.isOnRenderThread()) return;
        // A Vulkan-only renderer has no OpenGL capabilities on this thread.
        try {
            if (GL.getCapabilities().glFinish == 0L) return;
        } catch (IllegalStateException unavailable) {
            return;
        }
        draining = true;
        try {
            LOG.info("[MacIrisCrashFix] Before Sodium renderer deletion: finishing GL work");
            GL11C.glFinish();
            RenderSystem.executePendingTasks();
            LOG.info("[MacIrisCrashFix] Fenced tasks drained; continuing renderer deletion");
        } finally {
            draining = false;
        }
    }
}

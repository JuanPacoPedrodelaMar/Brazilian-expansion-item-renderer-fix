package io.github.itemrendererfix;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.atomic.AtomicBoolean;

/** Holds a plain (unmodified-class) ItemEntityRenderer built from the same Context a replacing renderer received. */
public final class StockItemRenderer {
    private static final Logger LOGGER = LogManager.getLogger("ItemRendererFix");
    /** At most ONE log line per game session, no matter how many reloads or renderers. */
    private static final AtomicBoolean LOGGED = new AtomicBoolean(false);

    private static volatile EntityRenderer<?> stock;
    private static volatile EntityRendererProvider.Context lastContext;

    private StockItemRenderer() {}

    /** Called when a subclass of ItemEntityRenderer finishes constructing. Not on any per-frame path. */
    public static void onSubclassConstructed(EntityRendererProvider.Context context, Class<?> subclass) {
        if (context == null || context == lastContext) {
            return; // one Context per resource reload; build the stock renderer once per reload
        }
        lastContext = context;
        // Exact class is ItemEntityRenderer, so the constructor hook does not recurse.
        stock = new ItemEntityRenderer(context);
        if (LOGGED.compareAndSet(false, true)) {
            LOGGER.info("Found ItemEntityRenderer subclass {}; non-allowlisted dropped items will use the stock renderer.",
                    subclass.getName());
        }
    }

    public static EntityRenderer<?> get() {
        return stock;
    }
}

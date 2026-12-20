package io.github.itemrendererfix;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class ItemRendererFixConfig {
    public static final ForgeConfigSpec SPEC;
    private static final ForgeConfigSpec.BooleanValue ENABLED;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> ALLOWLIST;

    private static final List<String> DEFAULT_ALLOWLIST = List.of("brazilian_expansion:mapinguari_heart");

    /** Resolved items; rebuilt lazily after every config (re)load so the per-frame check is a plain Set lookup. */
    private static volatile Set<Item> cache;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        ENABLED = b.comment("Master switch. If false, the mod's replaced item renderers are left untouched.")
                .define("enabled", true);
        ALLOWLIST = b.comment(
                        "Item ids that KEEP the custom dropped-item renderer another mod installed.",
                        "Every other dropped item is rendered by the stock ItemEntityRenderer, so mods that hook it",
                        "(e.g. Fast Items) apply to them. Format: modid:item_name",
                        "Default: Brazilian Expansion's Mapinguari Heart (its beam effect).")
                .defineListAllowEmpty("allowlist", DEFAULT_ALLOWLIST,
                        o -> o instanceof String s && ResourceLocation.tryParse(s) != null);
        SPEC = b.build();
    }

    private ItemRendererFixConfig() {}

    static void invalidate() {
        cache = null;
    }

    public static boolean isEnabled() {
        try {
            return ENABLED.get();
        } catch (IllegalStateException e) { // config not loaded yet
            return true;
        }
    }

    /** True if this item should keep the other mod's custom renderer. */
    public static boolean isAllowlisted(Item item) {
        Set<Item> set = cache;
        if (set == null) {
            set = build();
            cache = set;
        }
        return set.contains(item);
    }

    private static Set<Item> build() {
        List<? extends String> ids;
        try {
            ids = ALLOWLIST.get();
        } catch (IllegalStateException e) {
            ids = DEFAULT_ALLOWLIST;
        }
        Set<Item> out = new HashSet<>();
        for (String id : ids) {
            ResourceLocation rl = ResourceLocation.tryParse(id);
            if (rl != null && ForgeRegistries.ITEMS.containsKey(rl)) {
                out.add(ForgeRegistries.ITEMS.getValue(rl));
            }
        }
        return out;
    }
}

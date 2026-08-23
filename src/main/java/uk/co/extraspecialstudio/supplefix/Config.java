package uk.co.extraspecialstudio.supplefix;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;

import java.util.List;

@Mod.EventBusSubscriber(modid = Supplefix.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class Config {

    public enum SafetyMode {
        AUTO, ALWAYS, OFF
    }

    public static boolean enabled;
    public static boolean debugLogging;
    public static boolean dumpDetectedMods;

    public static boolean preventEmbeddiumTaint;
    public static List<String> protectedTargets;
    public static List<String> blockedMixins;

    public static SafetyMode bookPileSafetyMode;
    public static boolean bookPileClickGuard;
    public static boolean bookPileRenderFallback;

    public static SafetyMode defensiveInitGuards;
    public static boolean failSoftIntegration;
    public static boolean dispenserRestorationGuard;

    public static SafetyMode quiverStackSafety;

    public static SafetyMode createInitGuards;
    public static boolean cannonPreviewFallback;

    public static boolean netheriteConfigResync;
    public static SafetyMode stasisBookGuards;

    public static boolean plundererAdvancementFix;

    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    private static final ForgeConfigSpec.BooleanValue ENABLED;
    private static final ForgeConfigSpec.BooleanValue DEBUG_LOGGING;
    private static final ForgeConfigSpec.BooleanValue DUMP_DETECTED_MODS;
    private static final ForgeConfigSpec.BooleanValue PREVENT_EMBEDDIUM_TAINT;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> PROTECTED_TARGETS;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> BLOCKED_MIXINS;
    private static final ForgeConfigSpec.EnumValue<SafetyMode> BOOK_PILE_SAFETY_MODE;
    private static final ForgeConfigSpec.BooleanValue BOOK_PILE_CLICK_GUARD;
    private static final ForgeConfigSpec.BooleanValue BOOK_PILE_RENDER_FALLBACK;
    private static final ForgeConfigSpec.EnumValue<SafetyMode> DEFENSIVE_INIT_GUARDS;
    private static final ForgeConfigSpec.BooleanValue FAIL_SOFT_INTEGRATION;
    private static final ForgeConfigSpec.BooleanValue DISPENSER_RESTORATION_GUARD;
    private static final ForgeConfigSpec.EnumValue<SafetyMode> QUIVER_STACK_SAFETY;
    private static final ForgeConfigSpec.EnumValue<SafetyMode> CREATE_INIT_GUARDS;
    private static final ForgeConfigSpec.BooleanValue CANNON_PREVIEW_FALLBACK;
    private static final ForgeConfigSpec.BooleanValue NETHERITE_CONFIG_RESYNC;
    private static final ForgeConfigSpec.EnumValue<SafetyMode> STASIS_BOOK_GUARDS;
    private static final ForgeConfigSpec.BooleanValue PLUNDERER_ADVANCEMENT_FIX;

    static {
        BUILDER.comment("SuppleFix - Supplementaries compatibility shim").push("general");
        ENABLED = BUILDER.define("enabled", true);
        DEBUG_LOGGING = BUILDER.define("debug_logging", false);
        DUMP_DETECTED_MODS = BUILDER.define("dump_detected_mods", false);
        BUILDER.pop();

        BUILDER.comment("Renderer Peacekeeper").push("renderer");
        PREVENT_EMBEDDIUM_TAINT = BUILDER.define("prevent_embeddium_taint", true);
        PROTECTED_TARGETS = BUILDER.defineList("protected_targets",
                List.of("me.jellysquid.mods.sodium.client.render.chunk.compile.pipeline.FluidRenderer"), o -> o instanceof String);
        BUILDER.comment("Mixin class names to block when Renderer Peacekeeper is active (requires Mixin Blacklist or similar; mitigates Embeddium taint warning)");
        BLOCKED_MIXINS = BUILDER.defineList("blocked_mixins",
                List.of("net.mehvahdjukaar.supplementaries.mixins.forge.CompatEmbFluidRendererMixin"),
                o -> o instanceof String);
        BUILDER.pop();

        BUILDER.comment("Book Pile Safety").push("bookpile");
        BOOK_PILE_SAFETY_MODE = BUILDER.defineEnum("book_pile_safety_mode", SafetyMode.AUTO);
        BOOK_PILE_CLICK_GUARD = BUILDER.define("book_pile_click_guard", true);
        BOOK_PILE_RENDER_FALLBACK = BUILDER.define("book_pile_render_fallback", true);
        BUILDER.pop();

        BUILDER.comment("Defensive Guards").push("defensive");
        DEFENSIVE_INIT_GUARDS = BUILDER.defineEnum("defensive_init_guards", SafetyMode.AUTO);
        FAIL_SOFT_INTEGRATION = BUILDER.define("fail_soft_integration", true);
        BUILDER.comment("Downgrade DispenserHelper restoration errors to warnings (e.g. lunch_basket compat)");
        DISPENSER_RESTORATION_GUARD = BUILDER.define("dispenser_restoration_guard", true);
        BUILDER.pop();

        BUILDER.comment("Item Safety").push("items");
        QUIVER_STACK_SAFETY = BUILDER.defineEnum("quiver_stack_safety", SafetyMode.AUTO);
        BUILDER.pop();

        BUILDER.push("create");
        CREATE_INIT_GUARDS = BUILDER.defineEnum("create_init_guards", SafetyMode.AUTO);
        CANNON_PREVIEW_FALLBACK = BUILDER.define("cannon_preview_fallback", true);
        BUILDER.pop();

        BUILDER.push("blocks");
        NETHERITE_CONFIG_RESYNC = BUILDER.define("netherite_config_resync", true);
        STASIS_BOOK_GUARDS = BUILDER.defineEnum("stasis_book_guards", SafetyMode.AUTO);
        BUILDER.pop();

        BUILDER.push("advancements");
        PLUNDERER_ADVANCEMENT_FIX = BUILDER.define("plunderer_advancement_fix", true);
        BUILDER.pop();

        SPEC = BUILDER.build();
    }

    public static final ForgeConfigSpec SPEC;

    @SubscribeEvent
    @SuppressWarnings("unchecked")
    static void onLoad(ModConfigEvent event) {
        if (!event.getConfig().getModId().equals(Supplefix.MODID)) return;
        enabled = ENABLED.get();
        debugLogging = DEBUG_LOGGING.get();
        dumpDetectedMods = DUMP_DETECTED_MODS.get();
        preventEmbeddiumTaint = PREVENT_EMBEDDIUM_TAINT.get();
        protectedTargets = (List<String>) (List<?>) PROTECTED_TARGETS.get();
        blockedMixins = (List<String>) (List<?>) BLOCKED_MIXINS.get();
        bookPileSafetyMode = BOOK_PILE_SAFETY_MODE.get();
        bookPileClickGuard = BOOK_PILE_CLICK_GUARD.get();
        bookPileRenderFallback = BOOK_PILE_RENDER_FALLBACK.get();
        defensiveInitGuards = DEFENSIVE_INIT_GUARDS.get();
        failSoftIntegration = FAIL_SOFT_INTEGRATION.get();
        dispenserRestorationGuard = DISPENSER_RESTORATION_GUARD.get();
        quiverStackSafety = QUIVER_STACK_SAFETY.get();
        createInitGuards = CREATE_INIT_GUARDS.get();
        cannonPreviewFallback = CANNON_PREVIEW_FALLBACK.get();
        netheriteConfigResync = NETHERITE_CONFIG_RESYNC.get();
        stasisBookGuards = STASIS_BOOK_GUARDS.get();
        plundererAdvancementFix = PLUNDERER_ADVANCEMENT_FIX.get();
    }
}

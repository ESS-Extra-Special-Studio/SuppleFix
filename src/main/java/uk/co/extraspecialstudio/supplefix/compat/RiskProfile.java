package uk.co.extraspecialstudio.supplefix.compat;

import uk.co.extraspecialstudio.supplefix.Config;

/**
 * Risk profiles control which SuppleFix patches activate.
 * All checks respect Config.enabled as master switch.
 */
public final class RiskProfile {

    public static boolean isRendererPeacekeeperActive() {
        if (!Config.enabled || !Config.preventEmbeddiumTaint) return false;
        return ModDetect.isEmbeddiumLoaded() && ModDetect.isSupplementariesLoaded();
    }

    public static boolean isBookPileSafetyActive() {
        if (!Config.enabled) return false;
        return switch (Config.bookPileSafetyMode) {
            case ALWAYS -> true;
            case OFF -> false;
            case AUTO -> Config.bookPileClickGuard && (ModDetect.isEmbeddiumLoaded() || Config.bookPileRenderFallback);
        };
    }

    public static boolean isBookPileClickGuardActive() {
        if (!Config.enabled || !Config.bookPileClickGuard) return false;
        return switch (Config.bookPileSafetyMode) {
            case ALWAYS -> true;
            case OFF -> false;
            case AUTO -> ModDetect.isEmbeddiumLoaded();
        };
    }

    public static boolean isBookPileRenderFallbackActive() {
        return Config.enabled && Config.bookPileRenderFallback;
    }

    public static boolean isDefensiveInitActive() {
        if (!Config.enabled) return false;
        return switch (Config.defensiveInitGuards) {
            case ALWAYS -> true;
            case OFF -> false;
            case AUTO -> Config.failSoftIntegration;
        };
    }

    public static boolean isDispenserRestorationGuardActive() {
        return Config.enabled && Config.dispenserRestorationGuard && ModDetect.isSupplementariesLoaded();
    }

    public static boolean isQuiverStackSafetyActive() {
        if (!Config.enabled) return false;
        return switch (Config.quiverStackSafety) {
            case ALWAYS -> true;
            case OFF -> false;
            case AUTO -> ModDetect.isSupplementariesLoaded();
        };
    }

    public static boolean isCreateInitGuardsActive() {
        if (!Config.enabled) return false;
        return switch (Config.createInitGuards) {
            case ALWAYS -> true;
            case OFF -> false;
            case AUTO -> ModDetect.isCreateLoaded() && ModDetect.isSupplementariesLoaded();
        };
    }

    public static boolean isNetheriteConfigResyncActive() {
        return Config.enabled && Config.netheriteConfigResync && ModDetect.isSupplementariesLoaded();
    }

    public static boolean isStasisBookGuardsActive() {
        if (!Config.enabled) return false;
        return switch (Config.stasisBookGuards) {
            case ALWAYS -> true;
            case OFF -> false;
            case AUTO -> ModDetect.isSupplementariesLoaded();
        };
    }

    public static boolean isPlundererAdvancementFixActive() {
        return Config.enabled && Config.plundererAdvancementFix && ModDetect.isSupplementariesLoaded();
    }

    public static boolean isCannonPreviewFallbackActive() {
        return Config.enabled && Config.cannonPreviewFallback && ModDetect.isCreateLoaded() && ModDetect.isSupplementariesLoaded();
    }
}

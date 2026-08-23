package uk.co.extraspecialstudio.supplefix.compat;

import com.mojang.logging.LogUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.config.Configuration;
import org.apache.logging.log4j.core.config.LoggerConfig;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.filter.AbstractFilter;
import org.slf4j.Logger;

/**
 * Log4j2 filter that suppresses Embeddium taint messages when Renderer Peacekeeper is active.
 * Suppresses Supplementaries-specific messages and shows our replacement. Suppresses the generic
 * "Mod mixin into Embeddium internals detected" only if we've already seen a Supplementaries taint
 * (that message doesn't name the mod, so we gate on prior state). Other mods' taint warns pass through.
 */
public final class EmbeddiumTaintLogFilter extends AbstractFilter {

    private static final Logger LOGGER = LogUtils.getLogger();

    private static final String TAINT_DETECTED = "Mod mixin into Embeddium internals detected";
    private static final String MODIFYING_CLASS = "modifying Embeddium class";
    private static final String EXPLAINIUM_TAINT = "[Explainium] Embeddium taint";
    private static final String SUPPLEMENTARIES = "supplementaries";

    private static volatile boolean replacementLogged;
    /** Set when we suppress a Supplementaries-specific taint; gates suppression of the generic message. */
    private static volatile boolean sawSupplementariesTaint;

    public EmbeddiumTaintLogFilter() {
        super(Result.DENY, Result.NEUTRAL);
    }

    @Override
    public Result filter(LogEvent event) {
        if (!RiskProfile.isRendererPeacekeeperActive()) {
            return Result.NEUTRAL;
        }
        String msg = event.getMessage().getFormattedMessage();
        if (msg == null) return Result.NEUTRAL;

        boolean isSupplementariesTaint = msg.toLowerCase().contains(SUPPLEMENTARIES)
                && (msg.contains(TAINT_DETECTED) || msg.contains(MODIFYING_CLASS) || msg.contains(EXPLAINIUM_TAINT));
        boolean isGenericTaint = msg.contains(TAINT_DETECTED);

        if (isSupplementariesTaint) {
            sawSupplementariesTaint = true;
            logReplacementOnce();
            return Result.DENY;
        }
        if (isGenericTaint && sawSupplementariesTaint) {
            return Result.DENY;
        }
        return Result.NEUTRAL;
    }

    private static void logReplacementOnce() {
        if (!replacementLogged) {
            replacementLogged = true;
            LOGGER.info("[SuppleFix] Supplementaries is no longer tainting Embeddium - SuppleFix Renderer Peacekeeper is managing FluidRenderer compatibility.");
        }
    }

    /**
     * Installs this filter on the root logger. Call from client setup when Renderer Peacekeeper is active.
     */
    public static void install() {
        try {
            var ctx = (LoggerContext) LogManager.getContext(false);
            Configuration config = ctx.getConfiguration();
            LoggerConfig root = config.getRootLogger();
            EmbeddiumTaintLogFilter filter = new EmbeddiumTaintLogFilter();
            filter.start();
            root.addFilter(filter);
            ctx.updateLoggers(config);
        } catch (Exception e) {
            LOGGER.warn("[SuppleFix] Failed to install Embeddium taint log filter: {}", e.getMessage());
        }
    }
}

package uk.co.extraspecialstudio.supplefix.mixin.dispenser;

import net.mehvahdjukaar.moonlight.api.util.DispenserHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import uk.co.extraspecialstudio.supplefix.Config;
import uk.co.extraspecialstudio.supplefix.compat.RiskProfile;

import java.util.List;

/**
 * Moonlight {@link DispenserHelper} hardening:
 * <ul>
 *   <li>Serialize {@code addListener} list mutations — Forge constructs mods on a ForkJoinPool,
 *       so parallel Amendments/Supplementaries registration races an unsynchronized {@link java.util.ArrayList}
 *       and surfaces as {@code ArrayIndexOutOfBoundsException} during Amendments init.</li>
 *   <li>Downgrade dispenser restoration {@code error} logs when multiple mods override the same behavior.</li>
 * </ul>
 */
@Mixin(DispenserHelper.class)
public abstract class DispenserHelperMixin {

    @Redirect(
            method = "addListener",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/List;add(Ljava/lang/Object;)Z"
            ),
            remap = false
    )
    private static boolean supplefix$syncListenerAdd(List<?> list, Object element) {
        synchronized (list) {
            @SuppressWarnings({"unchecked", "rawtypes"})
            boolean added = ((List) list).add(element);
            return added;
        }
    }

    @Redirect(
            method = "reload",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/slf4j/Logger;error(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V"
            ),
            remap = false,
            require = 0
    )
    private static void supplefix$downgradeRestorationErrorSlf4j(org.slf4j.Logger logger, String msg, Object item, Object current) {
        if (RiskProfile.isDispenserRestorationGuardActive()) {
            if (Config.debugLogging) {
                logger.warn("[SuppleFix] Dispenser restoration (non-fatal): {} - {}", item, current);
            }
        } else {
            logger.error(msg, item, current);
        }
    }

    @Redirect(
            method = "reload",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/apache/logging/log4j/Logger;error(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V"
            ),
            remap = false,
            require = 0
    )
    private static void supplefix$downgradeRestorationErrorLog4j(org.apache.logging.log4j.Logger logger, String msg, Object item, Object current) {
        if (RiskProfile.isDispenserRestorationGuardActive()) {
            if (Config.debugLogging) {
                logger.warn("[SuppleFix] Dispenser restoration (non-fatal): {} - {}", item, current);
            }
        } else {
            logger.error(msg, item, current);
        }
    }
}

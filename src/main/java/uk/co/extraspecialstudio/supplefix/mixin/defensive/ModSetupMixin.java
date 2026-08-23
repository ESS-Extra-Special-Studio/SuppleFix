package uk.co.extraspecialstudio.supplefix.mixin.defensive;

import com.mojang.logging.LogUtils;
import net.mehvahdjukaar.supplementaries.reg.ModSetup;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uk.co.extraspecialstudio.supplefix.compat.RiskProfile;

/**
 * When fail_soft_integration is active, downgrades ClassNotFoundException/NoClassDefFoundError
 * during mod setup to a warning instead of crashing.
 */
@Mixin(value = ModSetup.class, remap = false)
public abstract class ModSetupMixin {

    private static final Logger LOGGER = LogUtils.getLogger();

    @Inject(method = "terminateWhenSetupFails", at = @At("HEAD"), cancellable = true, remap = false)
    private static void supplefix$failSoftOnOptionalIntegration(Exception e, CallbackInfo ci) {
        if (!RiskProfile.isDefensiveInitActive()) return;
        Throwable cause = e;
        while (cause != null) {
            if (cause instanceof ClassNotFoundException || cause instanceof NoClassDefFoundError) {
                LOGGER.warn("[SuppleFix] Optional integration failed (fail-soft): {} - {}", cause.getClass().getSimpleName(), cause.getMessage());
                ci.cancel();
                return;
            }
            cause = cause.getCause();
        }
    }
}

package uk.co.extraspecialstudio.supplefix.mixin.cannon;

import com.mojang.logging.LogUtils;
import net.mehvahdjukaar.supplementaries.client.cannon.CannonController;
import net.mehvahdjukaar.supplementaries.client.cannon.CannonTrajectory;
import net.mehvahdjukaar.supplementaries.client.cannon.ShootingMode;
import net.minecraft.world.phys.Vec2;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import uk.co.extraspecialstudio.supplefix.compat.RiskProfile;

/**
 * Cannon Preview Fallback - guards client-side cannon preview rendering to prevent crashes
 * when Create + Supplementaries are both loaded (e.g. trajectory calculation, clip, etc.).
 * When a crash would occur, stop controlling and fall back to safe behaviour.
 */
@Mixin(value = CannonController.class, remap = false)
public abstract class CannonControllerMixin {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static long lastCannonGuardLog;

    @Redirect(
            method = "setupCamera",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/mehvahdjukaar/supplementaries/client/cannon/CannonTrajectory;findBest(Lnet/minecraft/world/phys/Vec2;FFFLnet/mehvahdjukaar/supplementaries/client/cannon/ShootingMode;FF)Lnet/mehvahdjukaar/supplementaries/client/cannon/CannonTrajectory;"
            ),
            remap = false
    )
    private static CannonTrajectory supplefix$guardFindBest(Vec2 target, float gravity, float drag, float initialPow,
                                                            ShootingMode shootingMode, float minPitch, float maxPitch) {
        if (!RiskProfile.isCannonPreviewFallbackActive()) {
            return CannonTrajectory.findBest(target, gravity, drag, initialPow, shootingMode, minPitch, maxPitch);
        }
        try {
            return CannonTrajectory.findBest(target, gravity, drag, initialPow, shootingMode, minPitch, maxPitch);
        } catch (Throwable t) {
            if (System.currentTimeMillis() - lastCannonGuardLog > 5000) {
                lastCannonGuardLog = System.currentTimeMillis();
                LOGGER.warn("[SuppleFix] Cannon preview entered safe mode after trajectory exception (prevented crash): {}", t.getMessage());
            }
            CannonController.stopControlling();
            return null;
        }
    }
}

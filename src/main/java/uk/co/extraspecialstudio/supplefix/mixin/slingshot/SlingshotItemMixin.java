package uk.co.extraspecialstudio.supplefix.mixin.slingshot;

import com.mojang.logging.LogUtils;
import net.mehvahdjukaar.supplementaries.common.items.SlingshotItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import uk.co.extraspecialstudio.supplefix.compat.RiskProfile;

/**
 * Stasis Slingshot Guards - guards slingshot release to prevent crashes when using
 * stasis-enchanted slingshots with mod-specific projectiles (e.g. Ars Nouveau).
 * Repurposed from stasis_book_guards (Supplementaries stasis is for slingshots, not Ars Nouveau books).
 */
@Mixin(SlingshotItem.class)
public abstract class SlingshotItemMixin {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static long lastSlingshotGuardLog;

    @Redirect(
            method = "shootProjectile",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"
            ),
            require = 0
    )
    private static boolean supplefix$guardAddProjectile(Level level, net.minecraft.world.entity.Entity entity) {
        if (!RiskProfile.isStasisBookGuardsActive()) {
            return level.addFreshEntity(entity);
        }
        try {
            return level.addFreshEntity(entity);
        } catch (Throwable t) {
            if (System.currentTimeMillis() - lastSlingshotGuardLog > 5000) {
                lastSlingshotGuardLog = System.currentTimeMillis();
                LOGGER.warn("[SuppleFix] Slingshot entered safe mode after projectile spawn exception (prevented crash): {}", t.getMessage());
            }
            return false;
        }
    }
}

package uk.co.extraspecialstudio.supplefix.mixin.quiver;

import com.mojang.logging.LogUtils;
import net.mehvahdjukaar.supplementaries.common.items.QuiverItem;
import net.minecraft.world.item.ItemStack;
import uk.co.extraspecialstudio.supplefix.compat.QuiverDataAccess;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import uk.co.extraspecialstudio.supplefix.compat.RiskProfile;
import uk.co.extraspecialstudio.supplefix.compat.SafeQuiverDataFallback;

/**
 * Quiver Stack Safety - guards getQuiverDataOrThrow to prevent crashes when viewing
 * quiver contents or loading terrain with corrupted/invalid quiver NBT (e.g. stacked arrows).
 * See: https://github.com/MehVahdJukaar/Supplementaries/issues/1117
 */
@Mixin(QuiverItem.class)
public abstract class QuiverItemMixin {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static long lastQuiverGuardLog;

    @Redirect(
            method = "getData",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/mehvahdjukaar/supplementaries/common/items/QuiverItem;getQuiverDataOrThrow(Lnet/minecraft/world/item/ItemStack;)Lnet/mehvahdjukaar/supplementaries/common/items/QuiverItem$Data;"
            ),
            remap = false
    )
    private QuiverItem.Data supplefix$guardQuiverData(ItemStack stack) {
        if (!RiskProfile.isQuiverStackSafetyActive()) {
            try {
                return QuiverDataAccess.getQuiverDataOrThrow(stack);
            } catch (Throwable t) {
                throw new RuntimeException(t);
            }
        }
        try {
            return QuiverDataAccess.getQuiverDataOrThrow(stack);
        } catch (Throwable t) {
            if (System.currentTimeMillis() - lastQuiverGuardLog > 5000) {
                lastQuiverGuardLog = System.currentTimeMillis();
                LOGGER.warn("[SuppleFix] Quiver entered safe mode after data access exception (prevented crash): {}", t.getMessage());
            }
            return SafeQuiverDataFallback.INSTANCE;
        }
    }
}

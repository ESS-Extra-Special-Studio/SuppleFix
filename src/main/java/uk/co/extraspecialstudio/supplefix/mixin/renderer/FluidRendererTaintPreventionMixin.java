package uk.co.extraspecialstudio.supplefix.mixin.renderer;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import uk.co.extraspecialstudio.supplefix.Config;
import uk.co.extraspecialstudio.supplefix.compat.RiskProfile;

/**
 * Neutralizes Supplementaries' FluidRenderer mixin to prevent Embeddium taint.
 * When active, Lumisene fluid special handling is disabled - renders as normal fluid.
 */
@SuppressWarnings("deprecation")
@Mixin(Fluid.class)
public abstract class FluidRendererTaintPreventionMixin {

    @Inject(method = "isSame", at = @At("HEAD"), cancellable = true, remap = true)
    private void supplefix$preventLumiseneTaint(Fluid other, CallbackInfoReturnable<Boolean> cir) {
        if (!RiskProfile.isRendererPeacekeeperActive() || !Config.preventEmbeddiumTaint) return;
        if (other == null) return;
        ResourceLocation otherKey = BuiltInRegistries.FLUID.getKey(other);
        if (otherKey == null || !"supplementaries".equals(otherKey.getNamespace()) || !"lumisene".equals(otherKey.getPath()))
            return;
        Fluid self = (Fluid) (Object) this;
        ResourceLocation selfKey = BuiltInRegistries.FLUID.getKey(self);
        if (selfKey != null && "supplementaries".equals(selfKey.getNamespace()) && "lumisene".equals(selfKey.getPath()))
            return;
        cir.setReturnValue(false);
    }
}

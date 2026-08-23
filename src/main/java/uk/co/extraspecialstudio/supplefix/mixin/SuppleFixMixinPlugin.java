package uk.co.extraspecialstudio.supplefix.mixin;

import net.minecraftforge.fml.ModList;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * Mixin gatekeeper - conditionally applies SuppleFix mixins based on mod presence.
 */
public final class SuppleFixMixinPlugin implements IMixinConfigPlugin {

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        var modList = ModList.get();
        if (modList == null) {
            return true;
        }
        if (!modList.isLoaded("supplementaries")) {
            return false;
        }
        if (mixinClassName.contains("FluidRenderer")) {
            return modList.isLoaded("embeddium");
        }
        if (mixinClassName.contains("BookPile") || mixinClassName.contains("BookStack")) {
            return true;
        }
        if (mixinClassName.contains("Quiver")) {
            return true;
        }
        if (mixinClassName.contains("DispenserHelper")) {
            return modList.isLoaded("selene") || modList.isLoaded("moonlight");
        }
        if (mixinClassName.contains("Create") || mixinClassName.contains("Cannon")) {
            return modList.isLoaded("create");
        }
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, org.objectweb.asm.tree.ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, org.objectweb.asm.tree.ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}

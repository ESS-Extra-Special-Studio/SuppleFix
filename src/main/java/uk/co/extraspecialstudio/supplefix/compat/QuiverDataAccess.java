package uk.co.extraspecialstudio.supplefix.compat;

import net.mehvahdjukaar.supplementaries.common.items.QuiverItem;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.Method;

/**
 * Reflection-based access to QuiverItem.getQuiverDataOrThrow (ExpectPlatform-injected).
 */
public final class QuiverDataAccess {

    private static final Method GET_OR_THROW;

    static {
        try {
            GET_OR_THROW = QuiverItem.class.getMethod("getQuiverDataOrThrow", ItemStack.class);
        } catch (NoSuchMethodException e) {
            throw new IllegalStateException("SuppleFix: could not find QuiverItem.getQuiverDataOrThrow", e);
        }
    }

    @SuppressWarnings("unchecked")
    public static QuiverItem.Data getQuiverDataOrThrow(ItemStack stack) throws Throwable {
        return (QuiverItem.Data) GET_OR_THROW.invoke(null, stack);
    }
}

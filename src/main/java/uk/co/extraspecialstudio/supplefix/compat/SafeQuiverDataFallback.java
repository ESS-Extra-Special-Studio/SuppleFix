package uk.co.extraspecialstudio.supplefix.compat;

import net.mehvahdjukaar.supplementaries.common.items.QuiverItem;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

/**
 * Safe fallback when QuiverItem capability/data throws (e.g. corrupted NBT, stacked arrows).
 * Prevents crashes when viewing quiver contents or loading terrain with a broken quiver.
 */
public final class SafeQuiverDataFallback implements QuiverItem.Data {

    public static final SafeQuiverDataFallback INSTANCE = new SafeQuiverDataFallback();

    private static final int SLOTS = 7;
    private final NonNullList<ItemStack> emptyContent = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
    private int selectedSlot;

    private SafeQuiverDataFallback() {
    }

    @Override
    public int getSelectedSlot() {
        return selectedSlot;
    }

    @Override
    public void setSelectedSlot(int slot) {
        this.selectedSlot = Math.max(0, Math.min(slot, SLOTS - 1));
    }

    @Override
    @NotNull
    public List<ItemStack> getContentView() {
        return emptyContent;
    }

    @Override
    public boolean canAcceptItem(ItemStack toInsert) {
        return false;
    }

    @Override
    public ItemStack tryAdding(ItemStack stack, boolean onlyOnExisting) {
        return stack;
    }

    @Override
    public Optional<ItemStack> removeOneStack() {
        return Optional.empty();
    }

    @Override
    public void consumeSelected() {
    }
}

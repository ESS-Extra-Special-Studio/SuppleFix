package uk.co.extraspecialstudio.supplefix.mixin.bookpile;

import com.mojang.logging.LogUtils;
import net.mehvahdjukaar.supplementaries.common.block.blocks.BookPileBlock;
import net.mehvahdjukaar.supplementaries.common.block.tiles.BookPileBlockTile;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import uk.co.extraspecialstudio.supplefix.compat.RiskProfile;

/**
 * Book Pile Safety - guards interaction to prevent left-click/pull crash.
 */
@Mixin(BookPileBlock.class)
public abstract class BookPileBlockMixin {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static long lastBookPileGuardLog;

    @Redirect(
            method = "use(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/InteractionResult;",
            at = @At(value = "INVOKE", target = "Lnet/mehvahdjukaar/supplementaries/common/block/tiles/BookPileBlockTile;interact(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;I)Lnet/minecraft/world/InteractionResult;"),
            remap = false,
            require = 0
    )
    private InteractionResult supplefix$guardBookPileInteract(BookPileBlockTile tile, Player player, InteractionHand hand, int slot) {
        if (!RiskProfile.isBookPileClickGuardActive()) {
            return tile.interact(player, hand, slot);
        }
        try {
            return tile.interact(player, hand, slot);
        } catch (Throwable t) {
            if (System.currentTimeMillis() - lastBookPileGuardLog > 5000) {
                lastBookPileGuardLog = System.currentTimeMillis();
                LOGGER.warn("[SuppleFix] Book Pile entered safe mode after interaction exception (prevented crash): {}", t.getMessage());
            }
            return InteractionResult.FAIL;
        }
    }
}

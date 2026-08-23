package uk.co.extraspecialstudio.supplefix.compat;

import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Placeholder for netherite_config_resync. Supplementaries netherite door/trapdoor recipes
 * depend on config; full resync would require Supplementaries to re-apply recipe conditions
 * when config changes. TagsUpdatedEvent/datapack sync already trigger recipe re-evaluation
 * on world load and datapack reload.
 */
@Mod.EventBusSubscriber(modid = "supplefix", bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class NetheriteConfigResyncHandler {

    @SubscribeEvent
    public static void onTagsUpdated(TagsUpdatedEvent event) {
        if (!RiskProfile.isNetheriteConfigResyncActive()) return;
        // Recipe manager re-evaluates on tags update. Placeholder for future config→recipe sync.
    }
}

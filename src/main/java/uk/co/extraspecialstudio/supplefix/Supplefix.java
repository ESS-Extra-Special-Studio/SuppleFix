package uk.co.extraspecialstudio.supplefix;

import com.mojang.logging.LogUtils;
import uk.co.extraspecialstudio.supplefix.compat.EmbeddiumTaintLogFilter;
import uk.co.extraspecialstudio.supplefix.compat.ModDetect;
import uk.co.extraspecialstudio.supplefix.compat.RiskProfile;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(Supplefix.MODID)
public class Supplefix {

    public static final String MODID = "supplefix";
    private static final Logger LOGGER = LogUtils.getLogger();

    public Supplefix(FMLJavaModLoadingContext context) {
        var modEventBus = context.getModEventBus();
        modEventBus.addListener(this::commonSetup);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            modEventBus.addListener(this::clientSetup);
        }
        MinecraftForge.EVENT_BUS.register(this);
        @SuppressWarnings("removal")
        var ctx = ModLoadingContext.get();
        ctx.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        if (!Config.enabled) {
            if (Config.debugLogging) {
                LOGGER.info("[SuppleFix] Disabled via config; patches inactive.");
            }
            return;
        }
        if (Config.debugLogging) {
            LOGGER.info("[SuppleFix] Common setup - mod compatibility shim active");
        }
        if (Config.dumpDetectedMods) {
            ModDetect.logDetectedMods(LOGGER);
        }
        if (ModDetect.isEmbeddiumLoaded() && ModDetect.isSupplementariesLoaded() && Config.preventEmbeddiumTaint) {
            LOGGER.info("[SuppleFix] Renderer Peacekeeper enabled (Embeddium detected).");
        }
        if (ModDetect.isAmendmentsLoaded()) {
            LOGGER.info("[SuppleFix] Amendments detected - compatibility active.");
        }
        if (Config.preventEmbeddiumTaint && !Config.blockedMixins.isEmpty()) {
            LOGGER.info("[SuppleFix] blocked_mixins configured (Renderer Peacekeeper); Embeddium taint warning may still appear without Mixin Blacklist.");
        }
    }

    private void clientSetup(final FMLClientSetupEvent event) {
        if (!Config.enabled || !RiskProfile.isRendererPeacekeeperActive()) return;
        EmbeddiumTaintLogFilter.install();
    }

}

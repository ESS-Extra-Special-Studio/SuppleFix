package uk.co.extraspecialstudio.supplefix.compat;

import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Runtime mod presence detection for soft compatibility.
 */
public final class ModDetect {

    private static Boolean embeddiumLoaded;
    private static Boolean supplementariesLoaded;
    private static Boolean amendmentsLoaded;
    private static Boolean createLoaded;
    private static Boolean arsAdditionsLoaded;

    public static boolean isLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    public static boolean isEmbeddiumLoaded() {
        if (embeddiumLoaded == null) {
            embeddiumLoaded = isLoaded("embeddium");
        }
        return embeddiumLoaded;
    }

    public static boolean isSupplementariesLoaded() {
        if (supplementariesLoaded == null) {
            supplementariesLoaded = isLoaded("supplementaries");
        }
        return supplementariesLoaded;
    }

    public static boolean isAmendmentsLoaded() {
        if (amendmentsLoaded == null) {
            amendmentsLoaded = isLoaded("amendments");
        }
        return amendmentsLoaded;
    }

    public static boolean isCreateLoaded() {
        if (createLoaded == null) {
            createLoaded = isLoaded("create");
        }
        return createLoaded;
    }

    public static boolean isArsAdditionsLoaded() {
        if (arsAdditionsLoaded == null) {
            arsAdditionsLoaded = isLoaded("ars_additions") || isLoaded("ars_nouveau");
        }
        return arsAdditionsLoaded;
    }

    public static boolean isClient() {
        return FMLEnvironment.dist.isClient();
    }

    public static void logDetectedMods(Logger logger) {
        Set<String> relevant = ModList.get().getMods().stream()
                .map(m -> m.getModId())
                .filter(id -> id.equals("supplementaries") || id.equals("amendments") || id.equals("embeddium") || id.equals("create")
                        || id.equals("ars_additions") || id.equals("ars_nouveau"))
                .collect(Collectors.toSet());
        logger.info("[SuppleFix] Detected mods: {}", String.join(", ", relevant));
    }
}

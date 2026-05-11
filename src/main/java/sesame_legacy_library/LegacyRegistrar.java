package sesame_legacy_library;

import helperMethods.ComponentRegistry;

import sesame_legacy_library.NavigationAction.NavigationActionFactoryLegacy;
import sesame_legacy_library.OrderAction.OrderActionFactoryLegacy;


/**
 * Registrar for the legacy library components.
 * <p>
 * This class registers all legacy factory methods into the {@link ComponentRegistry}
 * so that the sesame_library factories can resolve legacy components via the registry
 * WITHOUT any direct compile-time imports from sesame_library to sesame_legacy_library.
 * <p>
 * This class is loaded via reflection by {@link ComponentRegistry#ensureLegacyRegistered()}.
 */
public class LegacyRegistrar {

    static {
        // Register all legacy component factories
        ComponentRegistry.register("LEGACY", ComponentRegistry.ORDER_ACTION,
                (prop, market) -> OrderActionFactoryLegacy.getInstance(prop, market));

        ComponentRegistry.register("LEGACY", ComponentRegistry.NAVIGATION_ACTION,
                (prop, market) -> NavigationActionFactoryLegacy.getInstance(prop, market));

    }

    /**
     * Called by reflection to trigger the static initializer.
     */
    public static void init() {
        // Static initializer does the work
    }
}



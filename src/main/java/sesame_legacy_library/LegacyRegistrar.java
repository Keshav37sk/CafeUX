package sesame_legacy_library;

import helperMethods.ComponentRegistry;

import sesame_legacy_library.CustomizationAction.CustomizationActionFactoryLegacy;
import sesame_legacy_library.KVSAction.KVSActionFactoryLegacy;
import sesame_legacy_library.MobileOrderAction.MobileOrderActionFactoryLegacy;
import sesame_legacy_library.NavigationAction.NavigationActionFactoryLegacy;
import sesame_legacy_library.OrderAction.OrderActionFactoryLegacy;
import sesame_legacy_library.PaymentAction.PaymentActionFactoryLegacy;
import sesame_legacy_library.PromotionAction.PromotionActionFactoryLegacy;
import sesame_legacy_library.ScreenAction.ScreenActionFactoryLegacy;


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

        ComponentRegistry.register("LEGACY", ComponentRegistry.SCREEN_ACTION,
                (prop, market) -> ScreenActionFactoryLegacy.getInstance(prop, market));

        ComponentRegistry.register("LEGACY", ComponentRegistry.CUSTOMIZATION_ACTION,
                (prop, market) -> CustomizationActionFactoryLegacy.getInstance(prop, market));

        ComponentRegistry.register("LEGACY", ComponentRegistry.KVS_ACTION,
                (prop, market) -> KVSActionFactoryLegacy.getInstance(prop, market));

        ComponentRegistry.register("LEGACY", ComponentRegistry.MOBILE_ORDER_ACTION,
                (prop, market) -> MobileOrderActionFactoryLegacy.getInstance(prop, market));

        ComponentRegistry.register("LEGACY", ComponentRegistry.PAYMENT_ACTION,
                (prop, market) -> PaymentActionFactoryLegacy.getInstance(prop, market));

        ComponentRegistry.register("LEGACY", ComponentRegistry.PROMOTION_ACTION,
                (prop, market) -> PromotionActionFactoryLegacy.getInstance(prop, market));

    }

    /**
     * Called by reflection to trigger the static initializer.
     */
    public static void init() {
        // Static initializer does the work
    }
}



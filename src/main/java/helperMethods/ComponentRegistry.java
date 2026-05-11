package helperMethods;

import java.util.Properties;
import java.util.function.BiFunction;
import java.util.HashMap;
import java.util.Map;

/**
 * ComponentRegistry - A central registry that decouples sesame_library and sesame_legacy_library.
 * <p>
 * Each library registers its own factory functions during class loading (via static initializers).
 * The factories in sesame_library use this registry to resolve legacy components WITHOUT
 * directly importing from sesame_legacy_library, eliminating the bidirectional coupling.
 * <p>
 * Registration happens in each library's package-level initializer class:
 * - sesame_library registers its factories for "SESAME" type
 * - sesame_legacy_library registers its factories for "LEGACY" type
 */
public class ComponentRegistry {

    /**
     * Component names used as registry keys.
     */
    public static final String ORDER_ACTION = "OrderAction";
    public static final String NAVIGATION_ACTION = "NavigationAction";
    public static final String PAYMENT_ACTION = "PaymentAction";
    public static final String CUSTOMIZATION_ACTION = "CustomizationAction";
    public static final String KVS_ACTION = "KVSAction";
    public static final String SCREEN_ACTION = "ScreenAction";
    public static final String PROMOTION_ACTION = "PromotionAction";
    public static final String MOBILE_ORDER_ACTION = "MobileOrderAction";
    public static final String POS_ACTIONS = "POSActions";

    /**
     * Registry of factory functions keyed by "LEGACY:{componentName}" or "SESAME:{componentName}".
     * Each factory takes (Properties, String market) and returns an Object (the base class instance).
     */
    private static final Map<String, BiFunction<Properties, String, Object>> registry = new HashMap<>();

    /**
     * Registers a factory function for a specific library type and component.
     *
     * @param libraryType   "LEGACY" or "SESAME"
     * @param componentName one of the component name constants (e.g., ORDER_ACTION)
     * @param factory       a function that creates the component instance
     */
    public static void register(String libraryType, String componentName,
                                BiFunction<Properties, String, Object> factory) {
        String key = libraryType.toUpperCase() + ":" + componentName;
        registry.put(key, factory);
    }

    /**
     * Retrieves a factory function for a specific library type and component.
     *
     * @param libraryType   "LEGACY" or "SESAME"
     * @param componentName one of the component name constants
     * @return the registered factory, or null if not registered
     */
    @SuppressWarnings("unchecked")
    public static <T> T getInstance(String libraryType, String componentName,
                                    Properties prop, String market) {
        String key = libraryType.toUpperCase() + ":" + componentName;
        BiFunction<Properties, String, Object> factory = registry.get(key);
        if (factory == null) {
            throw new IllegalStateException(
                    "No factory registered for " + key + ". Ensure the library's Registrar class is loaded. " +
                    "Call ComponentRegistry.ensureLegacyRegistered() or add the Registrar to your classpath.");
        }
        return (T) factory.apply(prop, market);
    }

    /**
     * Checks if a factory is registered for the given library type and component.
     */
    public static boolean isRegistered(String libraryType, String componentName) {
        return registry.containsKey(libraryType.toUpperCase() + ":" + componentName);
    }

    /**
     * Ensures the legacy library registrar is loaded.
     * Uses reflection so there is NO compile-time dependency on sesame_legacy_library.
     */
    public static void ensureLegacyRegistered() {
        if (!isRegistered("LEGACY", ORDER_ACTION)) {
            try {
                Class.forName("sesame_legacy_library.LegacyRegistrar");
            } catch (ClassNotFoundException e) {
                // Legacy library not on classpath - that's OK if not needed
                LoggerHelper.info("Legacy library not found on classpath. Legacy components will not be available.");
            }
        }
    }
}


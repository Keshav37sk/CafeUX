package helperMethods;

/**
 * ComponentRouter - Determines which component library to use based on the properties file name.
 * <p>
 * Routing rules:
 * <ul>
 *   <li>If the properties file name contains "legacy" (e.g., us_legacy.properties) → LEGACY</li>
 *   <li>Otherwise (e.g., us.properties, us-postmvp.properties) → SESAME</li>
 * </ul>
 * <p>
 * Usage: Call {@code ComponentRouter.isLegacy(market)} from Keywords/Factory classes
 * to decide which action classes to instantiate.
 */
public class ComponentRouter {

    public enum LibraryType {
        SESAME,
        LEGACY
    }

    /**
     * Determines the library type based on the market/properties identifier.
     *
     * @param market the market identifier (e.g., "us", "us_legacy", "us-postmvp")
     * @return LibraryType.LEGACY if the market contains "legacy", otherwise LibraryType.SESAME
     */
    public static LibraryType getLibraryType(String market) {
        if (market == null || market.trim().isEmpty()) {
            return LibraryType.SESAME;
        }
        return market.toLowerCase().contains("legacy") ? LibraryType.LEGACY : LibraryType.SESAME;
    }

    /**
     * Convenience method to check if the market/properties file indicates legacy mode.
     *
     * @param market the market identifier (e.g., "us_legacy", "us", "us-postmvp")
     * @return true if legacy library should be used
     */
    public static boolean isLegacy(String market) {
        return getLibraryType(market) == LibraryType.LEGACY;
    }

    /**
     * Extracts the base market code from a market identifier.
     * E.g., "us_legacy" → "US", "us-postmvp" → "US", "us" → "US"
     *
     * @param market the full market identifier
     * @return the base market code in uppercase
     */
    public static String getBaseMarket(String market) {
        if (market == null || market.trim().isEmpty()) {
            return "US";
        }
        // Remove common suffixes: _legacy, -postmvp, etc.
        String base = market.toLowerCase()
                .replace("_legacy", "")
                .replaceAll("-\\w+", "")  // removes -postmvp, -xxx etc.
                .trim();
        return base.toUpperCase();
    }
}


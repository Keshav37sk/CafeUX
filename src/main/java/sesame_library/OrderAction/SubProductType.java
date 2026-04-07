package sesame_library.OrderAction;

/**
 * Enum for identifying different sub-product types based on UI text
 * Provides simple keyword-based matching for sub-product selection routing
 *
 * This enum is used to determine which handler method to call based on
 * the sub-product text displayed in the POS UI (e.g., "Select 2 sauces", "Choose your drink")
 *
 * @author CafeUX Team
 * @since March 18, 2026
 */
public enum SubProductType {

    /**
     * Sauce selection - handles multiple sauce choices
     * Example: "Select 2 sauces"
     */
    SAUCE("sauce"),

    /**
     * Drink temperature selection - handles hot/cold drink options with optional flavor
     * Example: "Select drink temp type"
     * Note: Must be checked before DRINK to avoid false matches
     */
    DRINK_TEMP("drink temp type"),

    /**
     * Drink selection - handles beverage choices
     * Example: "Choose your drink"
     */
    DRINK("drink"),

    /**
     * Toy selection - handles Happy Meal toy choices with accompanying drink
     * Example: "Select Toy"
     */
    TOY("toy"),

    /**
     * Cookie selection - handles multiple cookie quantity selection
     * Example: "Select Cookie"
     */
    COOKIE("cookie"),

    /**
     * Flavor selection - handles flavor choices with optional temperature
     * Example: "Select flavor"
     */
    FLAVOR("flavor");

    // ========== Fields ==========

    private final String keyword;

    // ========== Constructor ==========

    /**
     * Constructor for SubProductType enum
     * @param keyword - The keyword to match in UI text (case-insensitive)
     */
    SubProductType(String keyword) {
        this.keyword = keyword;
    }

    // ========== Public Methods ==========

    /**
     * Finds the appropriate SubProductType based on text content from UI
     *
     * Priority handling:
     * - DRINK_TEMP is checked first to avoid false match with DRINK
     *   (since "drink temp type" contains "drink")
     *
     * @param text - The sub-product text to analyze (e.g., "Select 2 sauces")
     * @return SubProductType enum constant or null if no match found
     *
     * @example
     * <pre>
     * SubProductType.fromText("Select 2 sauces") → SAUCE
     * SubProductType.fromText("Choose your drink") → DRINK
     * SubProductType.fromText("Select drink temp type") → DRINK_TEMP (not DRINK!)
     * SubProductType.fromText("Unknown text") → null
     * </pre>
     */
    public static SubProductType fromText(String text) {
        if (text == null || text.isEmpty()) {
            return null;
        }

        String normalized = text.toLowerCase();

        // Priority check: DRINK_TEMP must be checked before DRINK
        // to avoid false match since "drink temp type" contains "drink"
        if (normalized.contains("drink temp type")) {
            return DRINK_TEMP;
        }

        // Check other types in order
        for (SubProductType type : values()) {
            if (type != DRINK_TEMP && normalized.contains(type.keyword)) {
                return type;
            }
        }

        // No match found
        return null;
    }

    /**
     * Gets the keyword associated with this sub-product type
     * @return The keyword string
     */
    public String getKeyword() {
        return keyword;
    }

    /**
     * Checks if the given text matches this sub-product type
     * @param text - The text to check
     * @return true if text contains this type's keyword (case-insensitive)
     */
    public boolean matches(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        return text.toLowerCase().contains(keyword);
    }
}
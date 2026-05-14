package helperMethods.interfaces;

/**
 * Interface defining the contract for Promotion Action operations.
 * Both sesame_library and sesame_legacy_library implement this independently.
 */
public interface IPromotionAction {

    default void validatePromotionNotCombinedWithMeal(String mealType) {}

    default void promotionPriceSalesPanel(String number, String productName) {}

    default void validateMcPickPromotionStructure(String promotionName) {}

    default void validateMcPickPromotionWithCustomization(String promotionName, String firstItemCustomization, String itemName, int itemCount) {}

    default void validateMcPickPromotion(String promotionName, String itemName, int itemCount) {}

    default void promotionNotApplied(String number, String productName) {}

    default void promotionOnSalesPanel(String number) {}

    default void validateReduceThePromoQuantity() {}

    default void validateAndClickRemovePromotionButtonWhenNoPromotionIsApplied() {}

    default void validateAndClickRemovePromotionButtonWhenPromotionIsApplied(String productName) {}

    default void validatePromotionPriceDisplayedAfterRemovingPromotionViaTenderScreen(String number, String productName) {}
}


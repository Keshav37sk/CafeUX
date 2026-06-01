package helperMethods.interfaces;

/**
 * Interface defining the contract for Customization Action operations.
 * Both sesame_library and sesame_legacy_library implement this independently.
 */
public interface ICustomizationAction {

    default void selectCustomization(String itemOrMeal, String customizationType, String customizationTypeOnSalesPanel, String... customizationOptions) {}

    default void incrementStepperValidationCustomization(String customizationItem, String customizationType, String expectedNewQty) {}

    default void decrementStepperValidationCustomization(String customizationItem, String customizationType) {}

    default void validateCustomizationPanel(String tabPanel, boolean validateShowMore, boolean validatePlain, boolean validateAskMe, boolean validateWellDone) {}

    default void validateMcPickPromotionWithCustomization(String promotionName, String firstItemCustomization, String itemName, int itemCount) {}

    default void clickButtonAndValidateCustomization(String buttonName, String customizedItemName) {}

    default void selectProductFromCustomizationPanel(String productName) {}

    default void validateSizesOnCustomizationPanel() {}

    default void selectCustomizationWithQuantity(String customizationType, String customizationTypeOnSalesPanel, String quantity, String customizationOption) {}

    default void verifyDrinkNotVisibleInDefaultCustomization() {}

    default void navigateToCustomizationSceen(String product) {}

    default void validateDefaultCustomizations(String productName) {}

    default void selectPlainCustomization() {}

    default void togglePlainCustomization() {}

    default void validateCustomizationRemoved(String customizationType) {}

    default void selectAddButtonInCustomizationPanel() {}

    default void selectDrinkToCustomize(String drinkName) {}

    default void removeCustomizationAndValidateStepperRemoved(String itemName) {}

    default void validateCurrentItemOnCustomizationPanel(String productName) {}

    default void validateQuantityStepperDisplayed() {}

    default void validatedRemoveItemButtonIsEnabled() {}

    default void validateResetButtonOnCustomizationPanel() {}

    default void validateAskMeButtonOnCustomizationPanel() {}

    default void selectDrinkSizeAndValidateOnSalesPanel(String size, String sizeDisplayedOnSalesPanel, String productName) {}

    default void validateCustomizationOptionsOnCustomizationPanel() {}

    default void validateDrinkCustomizationScreen() {}

    default void validateCustomizationScreenForHappyMealToy() {}

    default void validateCustomizationScreenForHappyMealDrink() {}

    default void clickQuantityStepper(String property,String property1 ,String property2){}

    default void validateProductCountUpdated(String property,String property1){}

    default void clickResetButton() {}

    default void validateMealDrinkCategory() {}

    default void validateAddButtonRemainsSelected() {}

    default void clickOnQuantityStepper() {}

    default void validateSelectionsRequired(){}

    default void validateMinusButtonDisabledWhenQuantityZero() {}

    default void validateCustomizationNotDisplayed() {}

    default void validateCustomizeSectionDisplayed() {}

    default void selectCustomizationWithoutCurrentItemValidation(String item, String add, String extra, String americanCheese){}

    default void validateGrillCustomizeSandwichToAddOneCompositionItemOnSalesPanel(String property){}

    default void validateSelectSecondProductForCustomizationSalesPanel(String property){}

   default void validateMealItemsWithSizes(){}

    default void validateDecrementQuantityStepperForProduct(String property){}

    default void selectCustomizationFromFloatingScreen(String customizationType , String... customizationOptions){}

    default void selectIngredientActionOnGrillScreen(String ingredientName, String action) {}

    default void clickGrillTabOnFloatingScreen() {}

    default void clickPlainTabOnFloatingScreen() {}

    default void selectGrillInstructionAction(String grillInstruction, String action) {}

    default void validateGrillPanelIngredients(String... expectedIngredients) {}

    default void clickDoneOnGrillScreen() {}

    default void clickCancelOnGrillScreen() {}

    default void clickClearOnGrillScreen() {}

    default void customizeOnGrillFloatingScreen(java.util.Map<String, String> ingredientActions, java.util.Map<String, String> grillInstructionActions) {}

    default void selectGrillItemsFromFloatingScreen(String... grillItems) {}

   default void validateCustomizationGetsReplaced(String itemOrMeal, String previousCustomizationType, String previousCustomizationTypeOnSalesPanel, String newCustomizationType, String newCustomizationTypeOnSalesPanel, String[] customizationOptions){}
}

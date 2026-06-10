package helperMethods.interfaces;

import posOperations.RecallOrderInfo;
import posOperations.SalesPanelInfo;

import java.util.List;

/**
 * Interface defining the contract for Screen Action operations.
 * Both sesame_library and sesame_legacy_library implement this independently,
 * ensuring zero coupling between the two libraries.
 */
public interface IScreenAction {

    SalesPanelInfo extractSalesPanelData();

    RecallOrderInfo extractRecallOrderInfo();

    void validatePOSNodeState(String posNodeName, String posState);

    default void validateDarkTheme() {}

    default void defaultTheme() {}

    default void validateButtonIncrementChoice() {}

    default void validateTenderScreenDisplayed() {}

    default void validateTableTagVisible(String TagID) {}

    default void validateAddItemButtonDisabled() {}

    default void validateHeaderDisplayedWhenNoItemAdded() {}

    String getPreviousOrderInfo();

    default void validatePreviousOrderInfo() {}

    default void clickOnSelectTableTag() {}

    default void validateErrorWhenZeroEnteredOnTableTagSelection() {}

    default void resetFulfilmentChannelIfSelectedAny() {}

    default void validateEatInAndTakeOutButtonDisplayed() {}

    default void validateSelectChannelButton() {}

    default void validateSalesPanelOnceFCLaunched() {}

    default void validateSalesPanelOnceFulfilmentSelected() {}

    default void validatePreviousOrderComponentNotDisplayed() {}

    default void orderRecallScreenUIValidation() {}

    default void selectModifyOrderDTOnOrderRecall() {}

    default void pagePreferenceValidation() {}

    default void validateLeftSidePanel() {}

    default void defaultSideLabel() {}

    default void validateHighContrast() {}

    default void defaultHighContrast() {}

    default void validateLargeText() {}

    default void defaultLargeText() {}

    default void validateSubmitMultiOrderButtonOnSalesPanelFooter() {}

    default void validateMultiOrderSubmissionAlert() {}

    String currentOrderNumber();

    default void checkOrderIncludeSlashMultiOrder() {}

    default void clickOrderHeaderMenuButton() {}

    default void clickEditOrderButton() {}

    default void validatePreselectedQuantityCleared(boolean shouldBeVisible) {}

    default void quantitySelector() {}

    default void validateSmartRemainderAlertFloatingScreen() {}

    default void submitOrderPopupMsg() {}

    default void validateCancelOrderOnRecallOrderPage() {}

    default void removalOfPresetQuantity() {}

    default void clickBackArrowButton() {}

    default void validateMakeMealButtonApplicable(String productName, boolean makeMealApplicable) {}

    default void validateItemRowClickNavigatesToEditPage(String productName) {}

    default void validatePreviousOrderCount(String expectedCount) {}

    default void validatePreviousOrderProductNotDisplayed(String productName) {}

    default void validateLaneSelectionPopupNotDisplayed() {}

    default void validateOrderTakingScreenWithProduct(String productName) {}

    default void validateBreakfastScreenOnselectingLane() {}

    default void expandBagOnOrderRecall() {}

    default void validateItemsOnBagOnOrderRecall(String items) {}

    default void validateBundleReviewPageOfMealHeader(String ProductName) {}

    default void selectCategory(String category) {}

    default void validateMenuCategoriesAndSubCategories() {}

    default void validateOrderDetailsOnRecallScreen(String expectedItems) {}

    default void validateGrayedOutProduct(String productName) {}

    default void selectLaneFromPopUpWindow(String laneNumber) {}

    default void validateSubmitOrderStatusOnPopup() {}

    default void showImagesToggle(boolean enable) {}

    default void validateImagesDisplayedOnProductsGrid(boolean expectedEnabled) {}

    default void selectMultiOrder() {}

    default void clickNumpadBackButton() {}

    default void validateMissingIcon() {}

    default void validateNoOrdersOnOrderRecallScreen() {}

    default void validateWelcomeTextMessage() {}

    default void clickOnInsertOrderAndValidateModel() {}

    default void validateRecallOrderScreen(String expectedProductName) {}

    default void selectOrderTypeFromInsertOrderModel(String orderType) {}

    default void validateSalesAndCustomizationPanelForMultiOrder() {}

    default void validateRMHButtonsInOrderAction() {}

    default void validateRMHPopUp() {}

    default void validateSalesPaneLAll(String expectedLine) {}

    default void verifySmartReminder() {}

    default void validateRMHRoundUp() {}

    default void printerPopup(String buttonToClick){}

    default void validateOrderCompletedMessage(){}

    default void validateCreditDebitGiftCardModel() {}

    default void validatePanelPostGiftCardPartialPayment(String discountedAmount) {}

    default void validateCondimentOnSalesPanel(String condimentText) {}

    default void validateAllProductPrices() {}

    default List<String> validateOrderDetails() {
        return null;
    }

    default void validateDeliveryOptionsNotDisplayedOnTenderScreen() {}

    default void validateShowPriceForProduct(String productName, boolean shouldShowPrice) {}

    default void selectModifyOrderDTOnOrderTakingScreen() {}

    default void LoyaltyCode() {}

    default void clickOnInsertOrder(String orderType) {}

    default void closeLoyaltyCodePopupFromTenderScreen(){}

    default void checkOrderExcludeSlashMultiOrder() {}

    default void validateNoSlashInMultiOrderNumbers() {}

    default void validateSingleOrderHasNoSlash(){}

    default void clearAllOrdersFromOrderRecall() {}

    default void clearSingleRecallOrder() {}

    default void validateOrderRecallScreenForInsertedOrder() {}

    default void validateQuantityResetAfterProductSelection() {}

    default void validateLoyaltyOptionOnTenderMenu() {}

    default void validateDisabledQuantityStepper() {}

    default void validateMinusButtonDisabledWhenQuantityZero() {}

    default void validateDrinksChoicesDisplayed() {}

    default void validateAddItemsButtonDisabled() {}

    default void validateAdditionalDiscountNotAppliedWithCrewMeal(String discountType) {}

    default void validateRemoveItemWithManagerAuth() {}

    default void validatePreviousOrderChange(String expectedPreviousOrderChange) {}

    default void validateMissingItemsAreUnique() {}

    default void validateSelectChannelButtonNotVisible() {}

    default void validateItemRemovedMessageNotDisplayed() {}

    default void validateDonationNotAddedToOrder() {}

    default void verifyPopupAndOrderIDPreviousOrder() {}

    default void extractOrderNumber() {}

    default void validateRMHCDonationPromptNotDisplayed() {}

    default void validateDaypartDisplayed(String daypart) {}

    default void discountConfirmationAlert(String amount) {}

    default void receiptPopup(String yesOrNo) {}

    default void validateSmartReminderAlertForMissingChoice() {}

    default void validateEditOrderUI() {}

    default void validateMultiOrderStateOff() {}

    default void validateMultiOrderStateOn() {}

    default void validateBagDetailsMoreItemsISDisplayed() {}

    default void validateErrorMessageOrderInProgressAndClickOk() {}

     default void validateResetButtonDisabled() {}

     default void validateBagDetailsItemCountNotDisplayed() {}

    default void validateProductGroupedOnSalesPanel(String property, String property1){}

    default void validateMultiOrderDeselectionFromCustomizationPanel(){}

    default void validateInsertOrderScreenOnRecallScreen(){}

    default void validatePromoPopupMessage(){}

    default void clickEatInToggleButton() {}

    default void validateNoRMHCRoundUpForNonLinkedPayment(){}

    default void validateDrinkCategories(){}

    default void storeOrderOT(){}

    default void validateDrinksWithoutSize(){}

    default void clickSideNavMenuButton(){}

    default void clickOnBlurredArea(String side){}

    default void generateExpectedProdWithPackaging(String quantity, String productDisplayName, String productPrice, String packagingType, String tenderType, String packagingDisplayName, String category) {}

    default void validateAccumulatedSalesPanelItems(){}

    default void validateGrayedOutCondiments(String condimentName){}

    default void generateReprintReceipt(){}

    default void calculateTaxWithPackaging(String productName, String packagingType, String tenderType, String category){}

    default void validateTax(){}

    default void clickModifyOrder(){}
}



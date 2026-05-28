package helperMethods.interfaces;

/**
 * Interface defining the contract for Payment Action operations.
 * Both sesame_library and sesame_legacy_library implement this independently.
 */
public interface IPaymentAction {

    default void validateConfirmOrder() {
    }

    default void clickOnConfirmOrder() {
    }

    default void clickContinueToPaymentButtonFC() {
    }

    default void clickConfirmTagId() {
    }

    default void clearTagId() {
    }

    default void payWithExactCash() {
    }

    default void validateRMHCRoundUpOption() {
    }

    default void payWithDollarCash(String dollar) {
    }

    default void selectEatIn() {
    }

    default void handleTableTagIdErrorAndRetry(String validTableNumber) {
    }

    default void enterTableNumber(String tableNumber) {
    }

    default void eatInOrder(String tableNumber) {
    }

    default void cashierButton() {
    }

    default void selectContinueToPaymentDT() {
    }

    default void confirmAndSubmitOrder(boolean enableRMHC) {
    }

    default void selectContinueToPaymentFC(boolean enableRMHC) {
    }

    default void continueToPayementAndConfirm(boolean enableRMHC) {
    }

    default void selectTakeout() {
    }

    default void clickOnCrewMeal(String orderType) {
    }

    default void clickOnManagerMeal() {
    }

    default void clickOrderActionsButton(String actionKey) {
    }

    default void applyGiftCertificate(String giftCertificateValue) {
    }

    default void validateGiftCertificateSelected(String expectedGiftCertificate, String expectedGiftAmount) {
    }

    default void validateOrderTotalValueUpdated() {
    }

    default void validateGiftCertificateNotPresentOnSalesPanel(String expectedGiftCertificate) {
    }

    default void validatePreviousOrderDiscountInfo(String discountType) {
    }

    default void validateRMHCDonationOnSalesPanel() {
    }

    default void validateRMHCDonationPromptAndOptions() {
    }

    default void validateRMHCRoundUpDonationOnSalesPanel() {
    }

    default void selectRMHCRoundUp() {
    }

    default void validateRMHCDonationAmountOnSalesPanel(String expectedAmount) {
    }

    default void selectRMHCFixedDonation(String amount) {
    }

    default void waitForRMHCDonationPromptTimeout(int timeoutSeconds) {
    }

    default void validateAndConfirmCashCustomDiscount(String CustomDiscountAmount) {
    }

    default void validateCouponAppliedExcludingDonationAmount(String couponAmount) {
    }

    default void clickDiscountButton() {
    }

    default void validateSalesPanelOnceFulfilmentSelected() {
    }

    default void discountPopupOkButton() {
    }

    default void discountPopupCancelButton() {
    }

    default void discountPopupMsg() {
    }

    default void validateContinueToPaymentButtonDisplayedAndTableTagNotVisible() {
    }

    default void validateGiftCertificateBtnNotPresent(String giftCertificateValue) {
    }

    default void handleDiscountOrManagerMealPopUP(String type, String discountType) {
    }

    default void validateCrewMealDiscountNotApplied() {
    }

    default void validateMealWithInvalidManagerCredentials(String mealType) {
    }

    default void validateCardPaymentPopup() {
    }

    default void validateTakeOutFulfillmentChannelSelection() {
    }

    default void validateSalesPanelWhenItemAddedBeforeFulfillment(String productName) {
    }

    default void addCoupon(String couponName) {
    }

    default void applyDiscountWhenRMHCDonationExist(String discountAmountOrPercent, String... customAmountOrPercent) {
    }

    default void addAmountOrPercentDiscount(String discountAmountOrPercent, String... customAmountOrPercent) {
    }

    default void validateAutoSubmittedOrderExceedingValue() {
    }

    default void validateNoTaxNotCombinedWithOtherDiscounts(String mealType) {
    }

    default void clickOnNoTax() {
    }

    default void validateMealDiscountNotCombinedWithOtherDiscounts(String mealType) {
    }

    default void validateDiscountDisableButton(String Discount) {
    }

    default void validatePresetCashAmountButtons() {
    }

    default void payWithOrderTotalRoundUp() {
    }

    default void validateGiftCertificate(String expectedDescription, String expectedAmount) {
    }

    default void payWithCashAmount() {
    }

    default void payWithCashAmount(String amount) {
    }

    default void handleHiloHalo() {
    }

    default void validateHILOHALO() {
    }

    default void showPriceToggle(String status) {
    }

    default void tenderScreenDiscountUI() {
    }

    default void validateEditOrderOptionOnTenderMenu() {
    }

    default void continueToPaymentAndConfirm(boolean enableRMHC) {
    }

    default void continueToPaymentCS() {
    }

    default void eatInWithoutTableService() {
    }

    default void validateSubmitOrderStatusOnPopup() {
    }

    default void validateSectionsWithButtonsUsingText() {
    }

    default void clickOnRMHCRoundUp(boolean enableRMHC) {
    }

    default void managerAuthentication(String idMsg, String pwdMsg) {
    }

    default void takeOutTotal() {
    }

    default void selectExactCash() {
    }

    default void clickAndValidateSubmitOrder() {
    }

    default void validateCardPaymentPopupApproved(String approved, String nodeName, boolean isCheckGiftCard) {
    }

    default void clickPresetCashButton(String number) {
    }

    default void validateChangeDuePopupDisplayed(boolean b) {
    }

    default void validateTenderScreenStillActive() {
    }

    default void clickCreditDebitGiftCardButton() {
    }

    default void giftCardApprove(String cs) {
    }

    default void validatePartialPaymentBehavior() {
    }

    default void handleGiftCardPopups(boolean b) {
    }

    default void validateRMHCQuantityStepperNotVisible() {
    }

    default void clickOnExactCashButton() {
    }

    default void validateAlertsAfterExactCash() {}

    default void validateCardPaymentCompletion(boolean value){}

    default void giftCardPartialPaymentApprove(String nodeName, String discountAmount) {}

    default void validateCardPaymentCompletion(String nodeName, boolean value){}

    default void confirmOrder( boolean enableRMHC) {}

    default void payWithHiloHaloCashAmount(String amount) {}

}
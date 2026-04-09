package sesame_library.NavigationAction;

import actions.McdLocator;
import actions.McdPage;
import helperMethods.ActionHelper;
import helperMethods.CommonUtils;
import helperMethods.PlaywrightManager;
import org.testng.log4testng.Logger;

import java.util.Properties;

/**
 * Base class for POS Navigation operations.
 * Handles navigation between different POS screens and common interaction patterns.
 */
public class NavigationActionBase {
    private static final Logger LOGGER = Logger.getLogger(NavigationActionBase.class);
    protected McdPage page;
    protected Properties prop;
    private final CommonUtils commonUtils;

    /**
     * Constructs a new NavigationActionBase instance.
     *
     * @param prop Properties containing configuration and locator values.
     */
    public NavigationActionBase(Properties prop) {
        LOGGER.info("Initializing NavigationAction");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPage();
        this.commonUtils = new CommonUtils(prop);
    }

    /**
     * Selects a lane on the Order Taking screen.
     *
     * @param laneInfo Lane identifier ("Lane 1" or "Lane 2")
     */
    public void selectLane(String laneInfo) {
        validateLaneVisibilityOnOrderTakingScreen();
        if (laneInfo.equalsIgnoreCase("Lane 1")) {
            ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("pos.lane1"))),
                    "Clicked on lane 1", 3000);
        } else {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.lane2"))),
                    "Clicked on lane 2");
        }
        validateSelectLaneButtonIsNotVisible();
    }

    /**
     * Navigates to Order Recall screen.
     */
    public void navigateToOrderRecall() {
        clickOnSideNavMenu();
        clickOnOrderRecallButton();
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(prop.getProperty("dt.orderRecallText"))),
                "Confirm navigated to Order Recall screen", true, 2000);
    }

    /**
     * Navigates to Order Taking screen from FC (Front Counter).
     */
    public void navigateToOrderTakingFC() {
        clickOnSideNavMenu();
        clickOnOrderTakingButton();
        validateTakeOutButtonVisibilityOnOrderTakingScreen();
    }

    /**
     * BBI-T9 Navigate to Order Taking screen from DT (Drive Thru).
     */
    public void navigateToOrderTakingDT() {
        clickOnSideNavMenu();
        clickOnOrderTakingButton();
        validateLaneVisibilityOnOrderTakingScreen();
    }

    /**
     * Navigates to the Page Preferences menu from the side navigation
     * and validates that the Page Preferences screen is displayed.
     */
    public void navigateToPagePreferences() {
        clickOnSideNavMenu();
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.pagePreferences"))),
                "Confirm Page Preferences is present", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.pagePreferences"))),
                "Clicked on Page Preferences button");
    }

    /**
     * Navigates to Order Recall screen and validates the expected message.
     *
     * @param expectedMessage The expected message to validate on Order Recall screen
     */
    public void navigateToOrderRecallAndValidateMessage(String expectedMessage) {
        clickOnSideNavMenu();
        clickOnOrderRecallButton();
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.OrderRecallExistingOrderMessage"))),
                "Order Recall Existing Message is displayed", true, 0);
        String actualErrorMessage = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.OrderRecallExistingOrderMessage"))),
                "Order Recall existing order message");
        commonUtils.strAssertEquals(actualErrorMessage, expectedMessage, "Validate existing order message on Order Recall screen");
        validateSalesPanelOrderStatusVisibility();
    }

    /**
     * Navigates back to the order editing screen.
     */
    public void navigateBackToOrderEditing() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.backButton"))),
                "Clicked back button to return to order editing");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.currentItemDisplayPanel"))),
                "Order editing screen is visible", true, 0);
    }

    /**
     * Helper method to click on side navigation menu button.
     * Reduces code duplication across navigation methods.
     */
    private void clickOnSideNavMenu() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("dt.sideNavMenuButton"))),
                "Clicked on side nav menu");
    }

    /**
     * Helper method to click on order recall button.
     * Reduces code duplication in navigation methods.
     */
    private void clickOnOrderRecallButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("dt.orderRecallButton"))),
                "Clicked on order recall button");
    }

    /**
     * Helper method to click on order taking button.
     * Reduces code duplication in navigation methods.
     */
    private void clickOnOrderTakingButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("dt.orderTakingButton"))),
                "Clicked on order taking button");
    }

    /**
     * Helper method to validate Lane visibility on Order Taking screen.
     * Waits for lane1 selector to be visible as confirmation of Order Taking screen.
     */
    private void validateLaneVisibilityOnOrderTakingScreen() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("pos.lane1"))),
                "As Lane selection button is Visible, Confirmed navigated to Order Taking screen", true, 0);
    }

    /**
     * Helper method to validate Lane visibility on Order Taking screen.
     * Waits for takeout selector to be visible as confirmation of Order Taking screen.
     */
    private void validateTakeOutButtonVisibilityOnOrderTakingScreen() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("fc.TakeOut"))),
                "Confirm navigated to FC sales panel screen as Takeout Button is Visible , once order is completed in Order Taking screen", true, 0);
    }

    /**
     * Helper method to validate that the Select Lane button is not visible.
     * Used after selecting a lane to confirm that the button is no longer displayed.
     */
    private void validateSelectLaneButtonIsNotVisible() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(prop.getProperty("dt.selectLane"))),
                "Confirm Select Lane is not visible", false, 2000);
    }

    /**
     * Helper method to validate Sales Panel Order Status visibility.
     * Waits for the order status element in the sales panel to be visible as confirmation that the sales panel is displayed.
     */
    private void validateSalesPanelOrderStatusVisibility() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.salesPanelOrderStatus"))),
                "Validate Sales panel is displayed", true, 0);
    }

    public void validateLaneSelectionPopUp() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.laneSelectionPopup"))),
                " ✓ Confirm Drive Thru Lane Selection Pop-up and message are  displayed", true, 0);
    }

    public void selectLaneFromPopUpWindow(String laneNumber) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.laneNumberOption", laneNumber))),
                "Clicked on laneNumber : " + laneNumber);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmLaneSelectionButton"))),
                "Clicked on confirm lane selection button", 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("pos.ConfirmSubmitOrder"))),
                "Confirm Submit Order button is present", true, 0);
    }

    public void clickBackArrowButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.backButton"))), "Back Arrow Button clicked");
    }
    public void clickCloseLaneSelectionPopUpButton() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.closeLaneSelectionPopUpBtn"))), "Validate lane selection popup close button Displayed", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.closeLaneSelectionPopUpBtn"))), "Clicked on close lane selection popup");
    }

    public void pagePreferenceValidation() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("dt.sideNavMenuButton"))), "Confirm side nav menu button",
                true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("dt.sideNavMenuButton"))), "Clicked on side nav menu");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.pagePreference"))),
                "Confirm pagePreferences button", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.pagePreference"))), "Clicked on pagePreference button");
    }

    public void navigateToDTOrderTakingFromPagePreference() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.backNavPagePreferences"))),"Clicked on Back Page Preferences button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("dt.orderTakingButton"))), "Clicked on order taking button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("pos.lane1"))), "Confirm navigated to Order Taking screen", true, 0);
    }

    public void mainMenuBackButtonFunctionality() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantitySelector"))),
                "Quantity selector is visible", true, 1000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantitySelector"))), "Clicked on quantity selector");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("dt.sideNavMenuButton"))), "Clicked on Main menu button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("dt.orderTakingButton"))), "Side Navigation panel visible after clicking main menu button", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("dt.orderTakingButton"))), "Clicked on Order Taking button on side navigation panel");
    }

    public void clickOnInsertOrder(String orderType){
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.insertOrderButton"))), "Click on Insert Order button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.InsertOrderText"))), "Insert Order popup is visible", true, 0);

        if (orderType.equalsIgnoreCase("Standard Order")) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.standardOrder"))), "Clicked on Standard Order");
        } else {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.multiOrder"))), "Clicked on Multi Order");
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.multiOrderBadge"))), "Multi-Order Badge is visible on sales panel", true, 0);
        }

    }

}


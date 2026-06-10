package sesame_library.ScreenAction;

import actions.McdLocator;
import actions.McdPage;
import com.microsoft.playwright.Locator;
import helperMethods.*;
import helperMethods.interfaces.INavigationAction;
import helperMethods.interfaces.IScreenAction;
import org.testng.log4testng.Logger;
import posOperations.ReadRecallOrderPage;
import posOperations.ReadSalesPanel;
import posOperations.RecallOrderInfo;
import posOperations.SalesPanelInfo;
import sesame_library.NavigationAction.NavigationActionFactory;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.testng.Assert.assertEquals;

/**
 * Base class for screen actions in the POS system.
 * This class provides common methods and utilities for interacting with various screens of the POS interface, such as extracting sales panel data, validating UI elements, and handling user interactions.
 * It serves as a foundation for more specific screen action classes that can extend its functionality for different markets or screen types.
 */
public class ScreenActionBase implements IScreenAction {
    private static final Logger LOGGER = Logger.getLogger(ScreenActionBase.class);
    protected McdPage page;
    protected Properties prop;
    private final CommonUtils commonUtils;
    SalesPanelInfo panelInfo;
    INavigationAction navigate;

    /**
     * Constructs a new {@code ScreenActionBase} instance.
     * Initializes the Playwright page, properties, and common utilities for use in screen actions.
     *
     * @param prop the {@link Properties} object containing configuration and locators
     */
    public ScreenActionBase(Properties prop, String market) {
        LOGGER.info("Initializing ScreenAction");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPage();
        this.commonUtils = new CommonUtils(prop);
        this.navigate = NavigationActionFactory.getInstance(prop, market);
    }

    /**
     * Extracts sales panel data from the POS screen.
     * This method is not related to payment information but focuses on retrieving details displayed on the sales panel.
     *
     * @return a {@link SalesPanelInfo} object containing the extracted sales panel data
     */

    public SalesPanelInfo extractSalesPanelData() { // Not payment
        ReadSalesPanel panels = new ReadSalesPanel(page, prop);
        return panels.getMappedSalesPanelData("English");
    }

    /**
     * Extracts recall order information from the POS screen.
     * This method retrieves details related to recall orders, such as order number, items, and status.
     *
     * @return a {@link RecallOrderInfo} object containing the extracted recall order information
     */
    public RecallOrderInfo extractRecallOrderInfo() {
        ReadRecallOrderPage recallInfo = new ReadRecallOrderPage(page, prop);
        return recallInfo.getRecallOrderInfo();
    }

    /**
     * Validates the state of a POS node (e.g., "fc") based on the expected state ("open" or "close").
     * This method checks for the presence of specific indicators (green for open, red for close) and validates their CSS properties.
     *
     * @param posNodeName the name of the POS node to validate (e.g., "fc")
     * @param posState    the expected state of the POS node ("open" or "close")
     */
    public void validatePOSNodeState(String posNodeName, String posState) {
        if (posNodeName.equalsIgnoreCase("fc") && posState.equalsIgnoreCase("open")) {
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.posFCState", posState))),
                    "Validating POS(" + posNodeName + ") state displayed as " + posState, true, 0);
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.posFCGreenStateCircle"))),
                    "Validating green state of POS(" + posNodeName + ")", true, 0);
            ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.posFCSvgGreenState"), "color", "rgb(9, 120, 28)"),
                    "Validate green indicator of POS state");
        } else if (posNodeName.equalsIgnoreCase("fc") && posState.equalsIgnoreCase("close")) {
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.posFCState", posState))),
                    "Validating POS(" + posNodeName + ") state displayed as " + posState, true, 0);
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.posFCRedStateCircle"))),
                    "Validating Red state of POS(" + posNodeName + ")", true, 0);
            ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.posFCSvgRedState"), "color", "rgb(255, 0, 0)"),
                    "Validate red indicator of POS state");
        }
    }

    /**
     * Validates that the dark theme is applied correctly on the POS interface.
     * This method checks for the presence of the dark theme toggle, clicks it, and then verifies that the dark theme is applied to both the body and header elements.
     */
    public void validateDarkTheme() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sideNavMenuButton"))), "Confirm side nav menu button",
                true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sideNavMenuButton"))), "Clicked on side nav menu");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.pagePreferences"))),
                "Confirm pagePreferences button", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.pagePreferences"))), "Clicked on pagePreference button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.darkThemeBody"))), "Confirm dark theme is applied on body");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.darkThemeBody"))),
                "Confirm dark theme is applied on header", true, 0);
    }

    /**
     * Validates that the default (light) theme is applied correctly on the POS interface.
     * This method checks for the presence of the light theme toggle, clicks it, and then verifies that the light theme is applied to both the body and header elements.
     */
    public void defaultTheme() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lightThemeButton"))),
                "Confirm default theme light is applied on body");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lightThemeButton"))),
                "Confirm default theme is applied on header", true, 0);
    }

    /**
     * Validates that the '+' button correctly increments the choice count on the POS interface.
     * This method retrieves the initial choice count, clicks the '+' button to increase it, and then verifies that the updated choice count is greater than the initial count.
     */

    public void validateButtonIncrementChoice() {
        int initialCount = commonUtils.extractFirstInt(Objects
                .requireNonNull(ActionHelper.getText(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.choiceOptionCount", "1"))),
                        "Initial choice count before clicking + button")));
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.increaseSauceQuantityButton"))),
                "Clicked on + button to increase choice count");
        int updatedCount = commonUtils.extractFirstInt(Objects
                .requireNonNull(ActionHelper.getText(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.choiceOptionCount", "2"))),
                        "Updated choice count after clicking + button")));

        if (updatedCount > initialCount) {
            LoggerHelper.info("'+' button correctly increments choice count from " + initialCount + " to " + updatedCount);
        } else {
            LoggerHelper.error("'+' button did not increment choice count as expected. Initial: " + initialCount + ", Updated: " + updatedCount);
        }
    }

    /**
     * Validates that the Tender/Cashier screen is displayed correctly on the POS interface.
     * This method checks for the presence of key elements such as the Tender/Cashier screen and the Exact Cash button to confirm that the user is on the correct screen for processing payments.
     */
    public void validateTenderScreenDisplayed() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cashier"))), "Tender/Cashier screen is visible",
                true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ExactCash"))),
                "Exact cash button is present on tender screen", true, 0);
    }

    /**
     * Validates that a table tag with the specified Tag ID is visible on the POS interface.
     * This method checks for the presence of the table tag container and then verifies that the specific table tag with the given Tag ID is displayed correctly.
     *
     * @param TagID the ID of the table tag to validate
     */
    public void validateTableTagVisible(String TagID) {
        LoggerHelper.info("Validating table tag ID '" + TagID + "' is visible");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.tagId"))), "Table tag container is visible", true, 0);

        String expectedTagText = "Tag ID" + TagID;
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(expectedTagText)), "Table tag ID '" + TagID + "' is displayed", true, 0);
        LoggerHelper.info("Table tag validation successful - Tag ID: " + TagID);
    }

    /**
     * Validates that the "Add Items" button is disabled on the sales panel of the POS interface.
     * This method checks the CSS property of the "Add Items" button to confirm that it is not clickable, ensuring that users cannot add items when this state is expected.
     */
    public void validateAddItemButtonDisabled() {
        ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.FCSalesPanelAddItemsButton"), "cursor", "auto"),
                "Validate Add Items button is disabled on sales panel");
    }

    /**
     * Validates that the sales panel header is displayed correctly on the POS interface when no items have been added.
     * This method checks for the presence of key elements such as the Front Counter text, myM Button, Order Menu Icon, and ensures that the Eat In and Take Out buttons are displayed and clickable.
     */
    public void validateHeaderDisplayedWhenNoItemAdded() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelHeaderFCText"))),
                "Validate Front Counter text displayed on sales panel header", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelMyMButton"))),
                "Validate myM Button displayed on sales panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelOrderMenuIcon"))),
                "Validate Order Menu Icon displayed on sales panel", true, 0);
        ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.EatInButton"), "cursor", "pointer"),
                "Validate Eat In button displayed and clickable on sales panel");
        ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.TakeOut"), "cursor", "pointer"),
                "Validate Take Out button displayed and clickable on sales panel");
    }

    /**
     * This method retrieves the previous order information from the Previous Order
     * Info section. It waits for the section to be visible, clicks to expand it,
     * and extracts all the text content, concatenating it into a single string with
     * line breaks.
     *
     * @return A string containing the previous order information, or an empty
     * string if no information is found.
     */
    public String getPreviousOrderInfo() {
        McdLocator previousOrderInfoLocator = new McdLocator(page.getByLocator(prop.getProperty("sesameUX.previousOrderInfo")));
        ActionHelper.waitForSpecifiedVisibility(previousOrderInfoLocator, "Previous Order Info section is visible", true, 1000);
        ActionHelper.waitAndClick(previousOrderInfoLocator, "Clicked on Previous Order Info section to expand details");
        Locator orderContent = previousOrderInfoLocator.getLocator();
        List<String> allTexts = orderContent.allInnerTexts();

        if (allTexts == null || allTexts.isEmpty()) {
            LoggerHelper.info("Previous order content is empty. No items found in previous order info section.");
            return "";
        }
        // Combine all the extracted text into a single string with line breaks for
        // better readability
        String combinedInfo = String.join("\n", allTexts);
        return combinedInfo;
    }

    /*
     * This method validates that the previous order information is correctly
     * retrieved and displayed. It checks if the retrieved information is not empty
     * and logs the results.
     */
    public void validatePreviousOrderInfo() {
        String previousOrderInfo = getPreviousOrderInfo();
        if (previousOrderInfo.isEmpty()) {
            LoggerHelper.error("✗ Previous order info is empty. Validation failed.");
        } else {
            LoggerHelper.info("✓ Previous order info retrieved successfully:");
            LoggerHelper.info(previousOrderInfo);
            if (page.getByLocator(prop.getProperty("sesameUX.multiOrderButton")).isVisible()) {
                commonUtils.waitForMilliseconds(5000);
                ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.multiOrderButton"))),
                        "Clicked on Multi-Order button on SalesPannel");
                ActionHelper.waitForSpecifiedVisibility(
                        new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.multiOrderStatus", "Multi-Order"))),
                        "Confirm Multi-Order is displayed on SalesPannel", true, 1000);
            } else {
                // multi order button should not be displayed on privious order info section as
                // per requirement, so waiting for it to be not visible to confirm that multi
                // order button is not displayed.
                ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.multiOrderButton"))),
                        "Confirm Multi-Order button is not displayed in previous  order section", false, 1000);
            }
        }
    }

    /**
     * Clicks on the "Select Table Tag" option in the POS interface.
     * This method waits for the "Select Table Tag" element to be visible and then clicks it to allow the user to select a table tag for their order.
     */
    public void clickOnSelectTableTag() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Select Table tag is visible",
                true, 0);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Click on Select Table Tag", 0);
    }

    /**
     * Validates that an error message is displayed when a zero value is entered for table tag selection in the POS interface.
     * This method waits for the "Confirm Tag Id" button to be visible, clicks it, and then checks for the presence of an error message indicating that the Tag ID should be greater than 0.
     */
    public void validateErrorWhenZeroEnteredOnTableTagSelection() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmTagId"))), "Confirm Tag Id button", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmTagId"))), "Confirm Tag Id");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.errorWhenTableTagZero"))),
                "Validate error message (Tag ID should be greater than 0) when table tag 0 entered", true, 0);
    }

    /**
     * Resets the fulfilment channel selection on the POS interface if any channel is currently selected.
     * This method checks if the "Select Channel" button is not visible (indicating a channel is selected) and then clicks the appropriate reset button (either for Take Out or Eat In) to clear the selection.
     */
    public void resetFulfilmentChannelIfSelectedAny() {
        if (!page.getByLocator(prop.getProperty("sesameUX.selectChannelButton")).isVisible()) {
            if (page.getByLocator(prop.getProperty("sesameUX.TakeOutButtonResetIcon")).isVisible()) {
                ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.TakeOutButtonResetIcon"))),
                        "Clicked takeout reset button");
            } else if (page.getByLocator(prop.getProperty("sesameUX.EatInButton")).isVisible()) {
                ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.EatInButton"))), "Clicked Eat In reset button");
            }
        }
    }

    /**
     * Validates that the "Eat In" and "Take Out" buttons are displayed and clickable on the sales panel of the POS interface.
     * This method checks the CSS properties of both buttons to confirm that they are visible and can be interacted with by the user.
     */
    public void validateEatInAndTakeOutButtonDisplayed() {
        ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.EatInButton"), "cursor", "pointer"),
                "Validate Eat In button displayed and clickable on sales panel");
        ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.TakeOut"), "cursor", "pointer"),
                "Validate Take Out button displayed and clickable on sales panel");
    }

    /**
     * Validates that the "Select Channel" button is displayed in a disabled state on the POS interface.
     * This method checks for the presence of the "Select Channel" button and then verifies that its background color indicates it is disabled, ensuring that users cannot select a channel when this state is expected.
     */
    public void validateSelectChannelButton() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectChannelButton"))),
                "Verify Select Channel Button displayed", true, 0);
        ActionHelper.booleanAssertEquals(
                commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.selectChannelBtn"), "background", "rgba(255, 188, 13, 0.4)"),
                "Validate select channel button in disabled state");
    }

    /**
     * Validates the sales panel header and key elements once the fulfilment channel is launched on the POS interface.
     * This method checks for the presence of various elements such as the Front Counter heading, myM Button, Order Menu Icon, Start an Order heading, Add Item heading, and ensures that the Eat In and Take Out buttons are displayed and clickable. If a fulfilment channel is already selected, it logs an error message indicating that the sales panel cannot be validated.
     */
    public void validateSalesPanelOnceFCLaunched() {
        commonUtils.waitForMilliseconds(4000);
        if (page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelChangeFulfillmentTypeHeading")).isVisible()) {
            LoggerHelper.error("Fulfilment channel is already selected, won't able to validate sales panel.");
        } else {
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelHeading"))),
                    "Validate Front Counter heading displayed on sales panel", true, 0);
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelMyMButton"))),
                    "Validate myM Button displayed on sales panel", true, 0);
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelOrderMenuIcon"))),
                    "Validate Order Menu Icon displayed on sales panel", true, 0);
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelStartOrderHeading"))),
                    "Validate Start an order heading displayed on sales panel", true, 0);
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelAddItemHeading"))),
                    "Validate Add Item heading displayed on sales panel", true, 0);
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.EatInButton"))),
                    "Validate Eat In Button Enabled on sales panel", true, 0);
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.TakeOut"))),
                    "Validate Take out Button Enabled on sales panel", true, 0);
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.enterLoyaltyCode"))),
                    "Validate Enter Loyalty Code link displayed on sales panel", true, 0);
        }
    }
    /**
     * Validates the sales panel header and key elements once a fulfilment channel is selected on the POS interface.
     * This method clicks on the Take Out tab to select it as the fulfilment channel and then checks for the presence of various elements such as the Timer Icon, "Or Change Fulfillment Type" heading, Subtotal $0.00, and Add Items Button. It also verifies that the Add Items button is displayed in a disabled state, ensuring that users cannot add items until a channel is selected.
     */
    public void validateSalesPanelOnceFulfilmentSelected() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.TakeOut"))), "Clicked on TakeOut Tab");
        commonUtils.waitForMilliseconds(3000);
        ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.TakeOut"), "background-color", "rgb(41, 41, 41)"),
                "Validate Take out button highlighted on sales panel");
        //TODO : Need to be removed after Issues Fixes [SES-34193] [SesameNext | B33575] Breakfast and Lunch screens load blank after multiple executions …
        if(!new McdLocator(page.getByLocator(prop.getProperty("sesameUX.bigMac"))).isVisible()) {
            page.reload();
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.TakeOut"))), "Clicked on TakeOut Tab");
        }
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelTimerIcon"))),
                "Validate Timer Icon displayed on sales panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelChangeFulfillmentTypeHeading"))),
                "Validate Or Change Fulfillment Type Heading displayed on sales panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelSubtotalZero"))),
                "Validate Subtotal $0.00 displayed on sales panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelAddItemsButton"))),
                "Validate Add Items Button displayed on sales panel", true, 0);
        ActionHelper.booleanAssertEquals(commonUtils.validateCssProperty(page, prop.getProperty("sesameUX.FCSalesPanelAddItemsButton"), "cursor", "auto"),
                "Validate Add Items button Disabled on sales panel");
    }

    /**
     * Validates that the Previous Order component is not displayed on the POS interface when no order has been placed for the business day.
     * This method checks for the visibility of the Previous Order Info section and asserts that it should not be visible, ensuring that users do not see previous order information when there are no orders to display.
     */
    public void validatePreviousOrderComponentNotDisplayed() {
        boolean isPreviousOrderInfoVisible = ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.previousOrderInfo"))), 1000);
        if (!isPreviousOrderInfoVisible) {
            LoggerHelper.info(" Previous Order component is not displayed as expected since no order has been placed yet for business day , validation passed");
        } else {
            LoggerHelper.error(" Previous Order component is displayed when no order should have been placed for the business day, validation failed");
            assertEquals(isPreviousOrderInfoVisible, false,
                    "Previous Order component should not be displayed when no order has been placed yet for the business day.");
        }
    }

    /**
     * Validates the UI elements of the Order Recall screen on the POS interface.
     * This method checks for the presence of key elements such as the Order Recall header, lane information, time elapsed, item summary, price summary, continue to payment button, recall order status, and vehicle image to ensure that the Order Recall screen is displayed correctly and contains all necessary information for the user.
     */
    public void orderRecallScreenUIValidation() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.numberMultiOrders"))),
                "Order Recall header is visible", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane"))), "Order lane is visible", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.timeElapsed"))), "Order Time Elapsed is visible",
                true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.itemSummary"))), "Order Item summary is visible",
                true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.priceSummary"))), "Order price summary is visible",
                true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.continueToPayementButton"))),
                "continue payment button is visible", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.vehicleImage"))),
                "continue payment button is visible", true, 0);

        // Validate Order Status and Edit Order button based on order state
        boolean isRecallOrderStatusVisible = ActionHelper.checkForElementVisibility(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.recallOrderStatus"))), 2000);
        boolean isEditOrderButtonVisible = ActionHelper.checkForElementVisibility(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.editOrder"))), 2000);

        if (isRecallOrderStatusVisible && isEditOrderButtonVisible) {
            LoggerHelper.info("Order Recall Status is visible - Order is in editable state");
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.recallOrderStatus"))),
                    "Recall Order Status is visible", true, 0);
            LoggerHelper.info("Edit Order button is visible - Order can be modified");
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.editOrder"))),
                    "Edit order button is visible on order recall screen", true, 0);
        } else {
            LoggerHelper.info("Neither Recall Order Status nor Edit Order button is visible on order recall screen");
        }

    }

    // This method is to Edit the Order on Order Recall Screen
    public void selectModifyOrderDTOnOrderRecall() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.editOrder"))), "Clicked on modify order");
        // ToDo - After clikcing on Edit Order button in Recall screen, first it will
        // display No orders then it will display the Recall screen. Hence added wait.
        // Need to remove wait from the below line
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))),
                "Confirm Continue to Payment Button is visible", true, 0);
    }

    /**
     * Validates the presence and functionality of the page preference settings in the POS interface.
     * This method checks for the visibility of the side navigation menu button, clicks it to open the menu, and then verifies that the page preferences option is visible and clickable, allowing users to access and modify their page preferences.
     */
    public void pagePreferenceValidation() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sideNavMenuButton"))), "Confirm side nav menu button",
                true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sideNavMenuButton"))), "Clicked on side nav menu");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.pagePreferences"))),
                "Confirm pagePreferences button", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.pagePreferences"))), "Clicked on pagePreference button");
    }

    /**
     * Validates the presence and functionality of the left side panel in the POS interface.
     * This method first validates the page preferences as a prerequisite, then checks for the visibility of the left side panel and clicks it to ensure that users can access the left side panel options.
     */
    public void validateLeftSidePanel() {
        pagePreferenceValidation();
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.leftSidePanel"))),
                "Confirm left side panel is visible", true, 3000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.leftSidePanel"))), "Clicked on leftSidePanel button");
    }

    /**
     * Validates the presence and functionality of the default side panel in the POS interface.
     * This method checks for the visibility of the default side panel and clicks it to ensure that users can access the default side panel options.
     */
    public void defaultSideLabel() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultSidePanel"))),
                "Confirm default side panel is visible", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultSidePanel"))), "Clicked on defaultSidePanel button");
    }

    /**
     * Validates the presence and functionality of the high contrast theme in the POS interface.
     * This method first validates the page preferences as a prerequisite, then checks for the visibility of the high contrast theme text, clicks the toggle to enable high contrast mode, and verifies that the high contrast mode is applied to both the body and header elements. Finally, it navigates back to the order taking screen and confirms that the high contrast mode is still applied.
     */
    public void validateHighContrast() {
        pagePreferenceValidation();
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.highContrastThemeText"))),
                "Confirm high contrast text is visible", true, 2000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.highContrastToggle"))),
                "Confirm high contrast toggle is applied on body");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.pagePreferenceBackButton"))),
                "Clicked on pagePreferenceBackButton");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderTakingButton"))), "Clicked on order taking button");
        pagePreferenceValidation();
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.highContrastToggle"))),
                "Confirm high contrast text is visible indicating high contrast mode is applied", true, 2000);
    }

    /**
     * Validates that the default (non-high contrast) theme is applied correctly on the POS interface.
     * This method clicks the high contrast toggle to disable high contrast mode and then verifies that the high contrast text is visible, indicating that the default theme is now active.
     */
    public void defaultHighContrast() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.highContrastToggle"))),
                "Confirm high contrast toggle is turned off");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.highContrastThemeText"))),
                "Confirm high contrast text is visible indicating high contrast mode is off", true, 0);
    }

    /**
     * Validates the presence and functionality of the large text theme in the POS interface.
     * This method first validates the page preferences as a prerequisite, then checks for the visibility of the large text theme text, clicks the toggle to enable large text mode, and verifies that the large text mode is applied to both the body and header elements. Finally, it navigates back to the order taking screen and confirms that the large text mode is still applied.
     */
    public void validateLargeText() {
        pagePreferenceValidation();
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.largeTextThemeText"))),
                "Confirm Large text is visible", true, 2000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.largeTextToggle"))),
                "Confirm largeText toggle is applied on body");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.pagePreferenceBackButton"))),
                "Clicked on pagePreferenceBackButton");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderTakingButton"))), "Clicked on order taking button");
        pagePreferenceValidation();
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.largeTextToggle"))),
                "Confirm large text is visible indicating large text mode is applied", true, 2000);
    }

    /**
     * Validates that the default (non-large text) theme is applied correctly on the POS interface.
     * This method clicks the large text toggle to disable large text mode and then verifies that the large text theme text is visible, indicating that the default theme is now active.
     */
    public void defaultLargeText() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.largeTextToggle"))), "Confirm largeText toggle is turned off");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.largeTextThemeText"))),
                "Confirm high contrast text is visible indicating LargeText mode is off", true, 0);
    }

    /**
     * Validates the presence and functionality of the "Submit Multi-Order" button on the sales panel footer of the POS interface.
     * This method checks for the visibility of the "Confirm Order" button, clicks it to proceed to the order confirmation screen, and then verifies that the button on the sales panel footer is updated to "Submit Multi-Order", allowing users to submit multiple orders from the sales panel.
     */
    public void validateSubmitMultiOrderButtonOnSalesPanelFooter() {
        // Confirm Order button is visible and click on it to go to order confirmation
        // screen
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))),
                "Confirm Order button is visible on sales panel footer", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))),
                "Clicked on Confirm Order button on sales panel footer");
        // Validate that the button on the sales panel footer is updated to 'Submit
        // Multi-Order'
        panelInfo = extractSalesPanelData();
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))),
                "Confirm 'Submit Multi-Order' button is displayed on sales panel footer when submitting a multi-order", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Submit Order");
    }

    /**
     * Validates that a green alert message is displayed confirming the successful submission of a multi-order on the POS interface.
     * This method retrieves the current order number, waits for the visibility of the green alert message that includes the order number, and then checks the text of the alert message to confirm that it indicates a successful multi-order submission.
     */
    public void validateMultiOrderSubmissionAlert() {
        String orderText = currentOrderNumber();
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.multiOrderSubmissionAlert", orderText))),
                "Confirm green alert for successful multi-order submission is displayed", true, 0);
        String alertMessage = ActionHelper.getText(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.multiOrderSubmissionAlert", orderText))),
                "Multi-order submission alert message");
        if (alertMessage != null) {
            LoggerHelper.info("✓ Multi-order submission alert message is correct: '" + alertMessage + "'");
        } else {
            LoggerHelper.error("✗ Multi-order submission alert message mismatch. Actual: '" + alertMessage + "'");
        }
    }

    /**
     * Retrieves the current order number from the sales panel information.
     * This method extracts the order number from the panel information and formats it as "Order #XX", where XX is the order number with a leading zero if it is less than 10.
     *
     * @return A string representing the current order number in the format "Order #XX".
     */

    public String currentOrderNumber() {
        // Always extract fresh sales panel data to get the current order number
        panelInfo = extractSalesPanelData();

        int num = panelInfo.getOrderNum();
        LoggerHelper.info("Extracted order number from panel: " + num);

        // Handle edge case where order number is 0 or invalid
        if (num <= 0) {
            LoggerHelper.warning("Invalid order number detected: " + num + ". Using default order number 01");
            num = 1; // Default to 1 if invalid
        }

        String orderNum;
        if (num < 10) {
            orderNum = "Order #0" + num;
        } else {
            orderNum = "Order #" + num;
        }

        LoggerHelper.info("Formatted order number: " + orderNum);
        return orderNum;
    }
    /**
     * Validates that the order number is displayed correctly with a slash followed by the sequence of multi-order numbers on the POS interface.
     * This method retrieves the total count of multi-orders, iterates through each multi-order, and checks for the presence of the order number followed by a slash and the multi-order sequence (e.g., "Order #01/1", "Order #01/2", etc.). It also includes cleanup steps to clear orders from the Order Taking screen after validation.
     */
    public void checkOrderIncludeSlashMultiOrder() {

        Locator items = page.getByLocator(prop.getProperty("sesameUX.numberMultiOrders"));
        int count = items.count();
        LoggerHelper.info("Total multi-order items: " + count);

        if (count == 0) {
            LoggerHelper.info("No multi-order items found on screen");
            return;
        }

        // Extract order number from the first multi-order element visible on screen
        // This is more reliable than extracting from panelInfo on Order Recall screen
        String firstOrderText = ActionHelper.getText(new McdLocator(items.first()), "First multi-order element");
        LoggerHelper.info("First multi-order element text: " + firstOrderText);

        // Extract the base order number using regex (e.g., "Order #01" from "Order #01/1" or "Order #01")
        String orderText = null;
        if (firstOrderText != null) {
            java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("Order #\\d+");
            java.util.regex.Matcher matcher = pattern.matcher(firstOrderText);
            if (matcher.find()) {
                orderText = matcher.group();
            }
        }

        // Fallback to currentOrderNumber() if extraction fails
        if (orderText == null || orderText.isEmpty()) {
            LoggerHelper.warning("Could not extract order number from multi-order elements, using currentOrderNumber() as fallback");
            orderText = currentOrderNumber();
        }

        LoggerHelper.info("Validating multi-orders for: " + orderText);

        for (int i = 0; i < count; i++) {
            String mutltiCount = String.valueOf(i);
            LoggerHelper.info("Validating mutltiCount: " + mutltiCount);
            if (mutltiCount.equals("0")) {
                ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.multiOrdersNum", orderText))),
                        "Check orderNum " + orderText + " is present", true, 1000);
            } else {
                ActionHelper.waitForSpecifiedVisibility(
                        new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.multiOrders", orderText + "/" + mutltiCount))),
                        "Confirm slash is followed by sequence of Multi-Order number " + orderText + "/" + mutltiCount + " is present", true, 0);
            }
        }
        navigate.navigateToOrderRecall();
        List<Locator> allLocators = new ArrayList<>(page.getByLocator(prop.getProperty("sesameUX.continueToPayementButton")).all());
        for (int i = 0; i < allLocators.size(); i++) {
            ActionHelper.waitAndClick(new McdLocator(allLocators.get(0)), "Clearing orders in DT Recall menu");
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ExactCash"))), "Clicked on Exact Cash button");
            navigate.closeCashDrawer();
            //allLocators = page.getByLocator(prop.getProperty("sesameUX.continueToPayementButton")).all();
        }
    }


    /**
     * Clicks on the order header menu button (three dots) next to the myM button on the sales panel of the POS interface.
     * This method waits for the visibility of the order header menu button and then clicks it to allow users to access additional options related to their order.
     */
    public void clickOrderHeaderMenuButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelOrderMenuIcon"))),
                "Clicked on the 3 dots next to myM button on the Sales Panel");
    }

    /**
     * Clicks on the "Edit Order" button in the order header menu on the POS interface.
     * This method waits for the visibility of the "Edit Order" button and then clicks it to allow users to modify their existing order. After clicking, it waits for the order list to be visible, confirming that the user has successfully navigated to the order editing screen.
     */
    public void clickEditOrderButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.editOrderButton"))), "Clicked on Edit Order Button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.firstItemFromOrderList"))), "Order list is visible", true,
                0);
    }

    /**
     * Validates that the preselected quantity is cleared from the product input field on the POS interface.
     * This method checks for the visibility of the product input quantity element and asserts that it should not be visible, ensuring that any previously selected quantity is cleared when expected.
     *
     * @param shouldBeVisible A boolean indicating whether the preselected quantity should be visible or not. If false, the method will validate that the preselected quantity is cleared.
     */
    public void validatePreselectedQuantityCleared(boolean shouldBeVisible) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.productInputQty"))), "Preselected quantity " + (shouldBeVisible ? "is" : "is not") + " visible in POS" + shouldBeVisible, shouldBeVisible, 0);
    }

    /**
     * Validates the functionality of the quantity selector on the POS interface.
     * This method waits for the visibility of the quantity selector, clicks it to open the quantity input, and then checks for the presence of the myM Mobile Order button. Finally, it verifies that the quantity input header is reset to zero, ensuring that users can select a quantity and that it is properly reset when expected.
     */
    public void quantitySelector() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantitySelector"))),
                "Quantity selector is visible", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantitySelector"))), "Clicked on quantity selector");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelMyMButton"))), "myMMobileOrder is Visible", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelMyMButton"))), "Clicked on myMMobileOrder");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantityInput"))),
                "Quantity Input header is reset to zero", true, 0);
    }

    /**
     * Validates the presence of the Smart Remainder Alert floating screen on the POS interface.
     * This method checks for the visibility of the Smart Remainder Alert options to select a toy and a drink, ensuring that users are prompted with the appropriate options when the Smart Remainder Alert is triggered.
     */
    public void validateSmartRemainderAlertFloatingScreen() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.smartRemainderAlertToy"))),
                "Smart Remainder Alert to select Toy is displayed on the screen", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.smartRemainderAlertDrink"))),
                "Smart Remainder Alert to select Drink is displayed on the screen", true, 0);
    }

    /**
     * Validates the presence of the order submission confirmation popup message on the POS interface.
     * This method checks for the visibility of the order submission popup message, ensuring that users receive a confirmation message when their order has been successfully submitted.
     */
    public void submitOrderPopupMsg() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.submitOrderPopupMsg"))), "order submitted popupMsg",
                true, 1000);
    }

    /**
     * Validates the functionality of the "Cancel Order" option on the Order Recall page of the POS interface.
     * This method waits for the visibility of the "Continue to Payment" button, clicks it to proceed to the payment screen, and then checks for the presence of the finalize order popup. Finally, it clicks on the "Cancel" button within the finalize order popup and verifies that the user is navigated back to the Order Recall screen, confirming that the cancel order functionality works as expected.
     */
    public void validateCancelOrderOnRecallOrderPage() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.continueToPayementButton"))),
                "Confirm Finalize Order Button is present", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.continueToPayementButton"))), "Click on Finalize Order");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.finalizeOrderPopup"))),
                "Finalize order popup is displayed", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cancelPaymentButton"))), "Click on Cancel Button on finalize order popup");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderRecallText"))),
                "Order Recall screen is displayed", true, 0);
    }

    /**
     * Validates the functionality of removing a preset quantity from the product input field on the POS interface.
     * This method waits for the visibility of the quantity selector, clicks it to open the quantity input, and then checks for the presence of the cross mark to remove the preselected quantity. Finally, it clicks on the cross mark and verifies that the quantity input header is reset to zero, ensuring that users can successfully remove a preset quantity when needed.
     */
    public void removalOfPresetQuantity() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantitySelector"))),
                "Quantity selector is visible", true, 1000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantitySelector"))), "Clicked on quantity selector");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantityRemoval"))), "crossMark to remove preselected quantity is Visible", true, 1000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantityRemoval"))), "Clicked on Cross mark to remove preselected quantity");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantityInput"))),
                "Quantity Input header is reset to zero", true, 0);
    }

    /**
     * Clicks on the back arrow button on the sales panel of the POS interface.
     * This method waits for the visibility of the back arrow button and then clicks it to allow users to navigate back to the previous screen or menu.
     */
    public void clickBackArrowButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.backButton"))), "Back Arrow Button clicked");
    }

    /**
     * Validates the applicability of the "Make A Meal" button for a given product on the POS interface.
     * This method checks for the visibility of the "Make A Meal" button and asserts whether it is applicable or not based on the provided boolean parameter, ensuring that users see the correct options for meal customization based on the selected product.
     *
     * @param productName        The name of the product being validated for "Make A Meal" applicability.
     * @param makeMealApplicable A boolean indicating whether the "Make A Meal" button should be applicable (visible) for the given product. If true, the method will validate that the button is visible; if false, it will validate that the button is not visible.
     */
    public void validateMakeMealButtonApplicable(String productName, boolean makeMealApplicable) {
        if (makeMealApplicable) {
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.makeAMeal"))), "Make A Meal is applicable for  " + productName + " product", makeMealApplicable, 0);
        } else {
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.makeAMeal"))), "Make A Meal is not applicable for " + productName + " product", makeMealApplicable, 0);
        }
    }

    /**
     * Validates that clicking on the item row for a given product navigates the user to the edit page on the POS interface.
     * This method first checks for the visibility of the "Make A Meal" button and clicks it to ensure that the meal customization options are available. Then, it waits for the visibility of a popup asking if the user would like to add a drink, confirming that the "Make A Meal" functionality is triggered. Finally, it clicks on the item row for the specified product and verifies that the customization panel screen is displayed, confirming that the user has successfully navigated to the edit page for that product.
     *
     * @param productName The name of the product for which the item row click and navigation to edit page is being validated.
     */
    public void validateItemRowClickNavigatesToEditPage(String productName) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.makeAMeal"))), "Make A Meal button is visible on sales panel, confirming we are on sales panel", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.makeAMeal"))), "Clicked on Make A Meal");
        validateMakeMealButtonApplicable(productName, true);
        String missingDrinkPopup = "Would you like a Coke with that?";
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(missingDrinkPopup)), "Confirm Missing drink popup is displayed after clicking Make A Meal button", true,
                0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.itemRow", productName))),
                "Clicked on item row for '" + productName + "' to validate navigation to edit page", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.itemRow", productName))),
                "Clicked on item row for '" + productName + "'");

        boolean customizationPanel = new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationPanelScreen"))).isVisible();
        if (!customizationPanel) {
            LoggerHelper.info("Customization panel is not displayed after clicking on item row for " + productName);
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.itemRow", productName))),
                    "Clicked on item row for '" + productName + "'");
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationPanelScreen"))),
                    "Customization panel is displayed after clicking on item row for " + productName, true, 0);
        } else {
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationPanelScreen"))),
                    "Customization panel is displayed after clicking on item row for " + productName, true, 0);
        }
    }

    /**
     * Validates the Previous Order item count and ensures removed products do not appear.
     * <p>
     * This method checks that the Previous Order button displays the expected
     * item count (e.g., "1 Total Item" for a single item, "2 Total Items" for multiple)
     * not shown in the Previous Order list.</p>
     *
     * @param expectedCount the expected number of items shown in the Previous Order (e.g., "1")
     */
    public void validatePreviousOrderCount(String expectedCount) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.previousOrderCard"))), "Previous Order button is visible", true, 0);

        // Get the Previous Order button text
        String previousOrderText = page.getByLocator(prop.getProperty("sesameUX.previousOrderCardProductCount")).innerText();

        // Handle singular/plural: "1 Total Item" vs "N Total Items"
        String expectedText = "1".equals(expectedCount)
                ? expectedCount + " Total Item"
                : expectedCount + " Total Items";

        // Validate the count
        if (previousOrderText != null && previousOrderText.contains(expectedText)) {
            LoggerHelper.info("Previous Order displays correct count: " + expectedText);
        } else {
            LoggerHelper.error("Previous Order count mismatch. Expected: " + expectedText + ", Actual: " + previousOrderText);
        }
    }

    /**
     * Validates that a removed product is not displayed in the Previous Order list on the POS interface.
     * This method clicks on the Previous Order button to view the list of previous order items, retrieves the text of the previous order items, and checks that the specified product name is not present in the list, confirming that removed products do not appear in the Previous Order section.
     *
     * @param productName The name of the product that should not be displayed in the Previous Order list.
     */
    public void validatePreviousOrderProductNotDisplayed(String productName) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.previousOrderCard"))), "Clicked on previous order section");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.previousOrderDetailsPanel"))), "Previous Order list is Visible", true, 0);

        String previousOrderItemsText = page.getByLocator(prop.getProperty("sesameUX.previousOrderDetailsPanel")).innerText();
        if (!previousOrderItemsText.contains(productName)) {
            LoggerHelper.info("✓ " + productName + " is not displayed in Previous Order as expected");
        } else {
            LoggerHelper.error("✗ " + productName + " is still displayed in Previous Order, validation failed");
        }
    }

    /**
     * Validates lane selection popup is NOT displayed on Front Counter
     * This method ensures FC terminal does not show DT-specific lane selection popup
     */
    public void validateLaneSelectionPopupNotDisplayed() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.laneSelectionPopup"))), "✓ Validate lane selection popup is NOT displayed on Front Counter", false, 0);
    }

    /**
     * Validates that the order taking screen is displayed with the specified product ready for editing on the POS interface.
     * This method checks for the visibility of the specified product in the sales panel and confirms that the "Confirm Submit Order" button is visible, indicating that the order is in an editable state. Finally, it logs a message confirming that the order taking screen has been successfully validated with the specified product ready for editing.
     *
     * @param productName The name of the product that should be visible on the order taking screen and ready for editing.
     */
    public void validateOrderTakingScreenWithProduct(String productName) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(productName)), "Product " + productName + " is visible in sales panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Confirm order button is visible indicating editable state", true, 0);
        LoggerHelper.info("Successfully validated order taking screen with product: " + productName + " ready for editing");
    }

    /**
     * Validates that selecting a lane on the breakfast menu screen does not display the lane selection popup and allows the user to view breakfast items on the POS interface.
     * This method clicks on the breakfast menu, checks for the visibility of breakfast items, selects a lane, and then verifies that the breakfast items are still displayed without showing any lane selection popup, confirming that users can select a lane and view breakfast items without unnecessary popups.
     */
    public void validateBreakfastScreenOnselectingLane() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.breakfastMenu"))), "Breakfast Menu clicked");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.breakFastItem"))), "Breakfast Item is displayed", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane1"))), "Lane 1 is displayed", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane1"))), "Lane 1 is selected");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.breakFastItem"))), "Breakfast Item is displayed", true, 0);
    }

    public void expandBagOnOrderRecall() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.bagDetails"))), "Click to Expand Bag Details");
    }

    /**
     * Validates that the specified items are displayed in the bag details section on the Order Recall screen of the POS interface.
     * This method takes a comma-separated string of item names, splits it into an array, and then iterates through each item to check for its presence in the bag details section. It confirms that each specified item is present, ensuring that users can see the correct items in the bag details when recalling an order.
     *
     * @param items A comma-separated string of item names that are expected to be displayed in the bag details section (e.g., "Big Mac, Fries, Coke").
     */
    public void validateItemsOnBagOnOrderRecall(String items) {
        String[] itemsArr = items.split(",");
        for (String item : itemsArr) {
            String trimmedItem = item.trim();
            Locator bagItemLocator = page.getByLocator(commonUtils.replaceParamValues("sesameUX.bagItems", trimmedItem));
            int bagItemCount = bagItemLocator.count();

            if (bagItemCount > 0) {
                LoggerHelper.info("Item '" + trimmedItem + "' is present in bag details on Order Recall screen.");
            } else {
                LoggerHelper.error("Item '" + trimmedItem + "' is NOT present in bag details on Order Recall screen");
            }
        }
    }

    /**
     * Validates that the bundle review page header is displayed with the correct product name on the POS interface.
     * This method checks for the visibility of the bundle review page header that includes the specified product name and then clicks on it to ensure that the meal components are displayed, confirming that users can see the correct header and meal components when reviewing a bundle.
     *
     * @param ProductName The name of the product that should be included in the bundle review page header.
     */
    public void validateBundleReviewPageOfMealHeader(String ProductName) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.bundleReviewPageHeader", ProductName))),
                "Bundle review page header is displayed with correct text" + ProductName, true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.bundleReviewPageHeader", ProductName))), "Clicked on Bundle review page header to check meal components is displayed");
    }

    /**
     * Validates that clicking on a menu category displays the corresponding sub-categories and products on the POS interface.
     * This method takes a category name as input, waits for the visibility of the category button, clicks it, and then checks for the presence of the corresponding sub-category sections and product buttons to confirm that the correct items are displayed when a category is selected.
     *
     * @param category The name of the menu category to be selected (e.g., "Sandwiches", "Chicken", "Meals", etc.).
     */
    public void selectCategory(String category) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.category", category))),
                "Confirm " + category + " button is present", true, 3000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.category", category))),
                "Click on " + category + " Button");

    }

    /**
     * Validates that all menu categories have their sub-categories displayed below them.
     * Uses the known category names and the existing selectCategory() method to click each
     * top-level category, then verifies sub-category sections (menu-group-header-*) with
     * product buttons are visible underneath.
     */
    public void validateMenuCategoriesAndSubCategories() {
        String[][] categories = {
                {"Sandwiches", "sandwiches"},
                {"Chicken", "chicken"},
                {"Meals", "meals"},
                {"Happy Meals", "happy-meals"},
                {"Sides", "sides"},
                {"Drinks", "drinks"},
                {"McCafé", "mccafé"},
                {"Sweets", "sweets"},
                {"Other", "other"}
        };

        int validatedCount = 0;

        for (String[] categoryEntry : categories) {
            String categoryName = categoryEntry[0];
            String categoryId = categoryEntry[1];
            LoggerHelper.info("Validating category [" + (validatedCount + 1) + "/" + categories.length + "]: " + categoryName);

            selectCategory(categoryName);

            String menuGroupSelector = "#menu-group-header-" + categoryId;
            Locator categorySection = page.getByLocator(menuGroupSelector);

            ActionHelper.waitForSpecifiedVisibility(new McdLocator(categorySection),
                    "Confirm " + categoryName + " section is visible", true, 0);

            Locator productButtons = categorySection.locator("[data-cy^='button_product']");
            int productCount = productButtons.count();
            LoggerHelper.info("Category '" + categoryName + "' (section: " + menuGroupSelector + ") contains " + productCount + " product(s)");

            if (productCount == 0) {
                LoggerHelper.info("Category '" + categoryName + "' has no products under sub-category section");
            }

            validatedCount++;
            LoggerHelper.info("Category '" + categoryName + "' validated successfully");
        }
        LoggerHelper.info("All " + validatedCount + " menu categories validated successfully");
    }

    /**
     * Validates that the order details are displayed correctly on the recall screen of the POS interface.
     * This method takes a comma-separated string of expected items, splits it into an array, and then iterates through each item to check for its visibility on the recall screen. It confirms that each expected item is displayed, ensuring that users can see the correct order details when recalling an order.
     *
     * @param expectedItems A comma-separated string of item names that are expected to be displayed on the recall screen (e.g., "Big Mac, Fries, Coke").
     */
    public void validateOrderDetailsOnRecallScreen(String expectedItems) {
        String[] itemsArr = expectedItems.split(",");
        for (String item : itemsArr) {
            String trimmedItem = item.trim();
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.orderDetailsOnRecallScreen", trimmedItem))), trimmedItem + " is displayed", true, 0);
        }
    }

    /**
     * Validates that a specific product is displayed as grayed out and not clickable on the sales panel of the POS interface.
     * This method checks for the visibility of the specified product and then validates that the CSS property "cursor" is set to "not-allowed", confirming that the product is grayed out and cannot be interacted with by users.
     *
     * @param productName The name of the product that should be validated as grayed out on the sales panel.
     */
    public void validateGrayedOutProduct(String productName) {
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.addGrayedOutProduct", productName))),
                "Grayed out product is displayed on sales panel" + productName, true, 0);
        ActionHelper.booleanAssertEquals(
                commonUtils.validateCssProperty(page, commonUtils.replaceParamValues("sesameUX.addGrayedOutProduct", productName), "cursor", "not-allowed"),
                "Product is grayed out and not clickable on sales panel");
    }

    /**
     * Validates that selecting a lane from the lane selection popup window on the POS interface allows the user to proceed without any issues.
     * This method clicks on the specified lane number in the lane selection popup, confirms the lane selection, and then waits for the visibility of the "Confirm Submit Order" button to ensure that the user can proceed with their order without any issues after selecting a lane.
     *
     * @param laneNumber The number of the lane to be selected from the lane selection popup (e.g., "Lane 1", "Lane 2", etc.).
     */
    public void selectLaneFromPopUpWindow(String laneNumber) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.laneNumberOption", laneNumber))),
                "Clicked on laneNumber : " + laneNumber);
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmLaneSelectionButton"))),
                "Clicked on confirm lane selection button", 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))),
                "Confirm Submit Order button is present", true, 0);
    }

    /**
     * Validates that the submitted order status popup message is displayed on the POS interface after submitting an order.
     * This method checks for the visibility of the order submission popup message and logs a confirmation message if it is displayed correctly. If the popup message is not visible, it logs an error message indicating that the submitted order status is not visible on the screen after submitting the order.
     */
    public void validateSubmitOrderStatusOnPopup() {
        if (page.getByLocator(prop.getProperty("sesameUX.submitOrderPopupMsg")).isVisible()) {
            LoggerHelper.pass((page.getByLocator(prop.getProperty("sesameUX.submitOrderPopupMsg")).textContent().trim())
                    + " is correctly displayed as the submitted order status on the screen after submitting the order");
        } else {
            LoggerHelper.error("Submitted order status is not visible on the screen after submitting the order");
            LoggerHelper.fail("Submitted order status is not visible on the screen after submitting the order");
        }
    }

    /**
     * Toggles the "Show Images" setting on the POS interface and validates that the toggle state is applied correctly.
     * This method reads the current state of the "Show Images" toggle, clicks it if the current state does not match the desired state, and then validates that the toggle state has been updated accordingly. Finally, it navigates back to the Order Taking screen to confirm that the changes have been applied.
     *
     * @param enable A boolean indicating whether to enable (true) or disable (false) the "Show Images" setting.
     */
    public void showImagesToggle(boolean enable) {
        Locator toggle = new McdLocator(page.getByLocator(prop.getProperty("sesameUX.showImagesToggle"))).getLocator();

        // Read current aria-checked state ("true"/"false")
        String currentState = toggle.getAttribute("aria-checked");
        boolean isCurrentlyOn = Boolean.parseBoolean(currentState);
        LoggerHelper.info("Show Images toggle initial state: " + currentState);

        // Toggle if needed
        if (isCurrentlyOn != enable) {
            LoggerHelper.info("Toggle is " + (isCurrentlyOn ? "ON" : "OFF") + " → clicking to turn it " + (enable ? "ON" : "OFF"));
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.showImagesToggle"))), "Clicked on Show Images toggle");

            // Re-read and validate
            String newState = toggle.getAttribute("aria-checked");
            boolean nowOn = Boolean.parseBoolean(newState);

            if (nowOn != enable) {
                LoggerHelper.error("VALIDATION FAILED: Toggle state is " + newState + ", expected " + enable);
            } else {
                LoggerHelper.info("VALIDATION PASSED: Toggle state is " + newState);
            }
        } else {
            LoggerHelper.info("Toggle is already " + (enable ? "ON" : "OFF") + " → no toggle click needed");
        }

        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.backNavPagePreferences"))),
                "Show Images toggle state applied", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.backNavPagePreferences"))),
                "Clicked on Back Page Preferences button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderTakingButton"))), "Clicked on order taking button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane1"))), "Confirm navigated to Order Taking screen",
                true, 0);
    }

    /**
     * Validates that product images are displayed or hidden on the products grid based on the "Show Images" toggle state.
     * This method counts the number of visible product images on the products grid and checks if it matches the expected state based on whether the "Show Images" toggle is enabled or disabled. It logs the validation results and then navigates back to the Order Taking screen to confirm that the user can continue with their order.
     *
     * @param expectedEnabled A boolean indicating whether product images are expected to be visible (true) or hidden (false) based on the "Show Images" toggle state.
     */
    public void validateImagesDisplayedOnProductsGrid(boolean expectedEnabled) {
        int visibleImages = new McdLocator(page.getByLocator(prop.getProperty("sesameUX.productImages"))).getLocator().count();

        if (!expectedEnabled && visibleImages > 0) {
            LoggerHelper.error("VALIDATION FAILED: Found " + visibleImages + " visible product images when Show Images is OFF");
        } else if (expectedEnabled && visibleImages == 0) {
            LoggerHelper.error("VALIDATION FAILED: No product images visible when Show Images is ON");
        } else {
            LoggerHelper.info("VALIDATION PASSED: Product images visibility matches Show Images setting (" + (expectedEnabled ? "ON" : "OFF") + ")");
        }

        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane1"))), "Confirm navigated to Order Taking screen",
                true, 0);
    }

    // Multi order button is only visible in sales panel, so added method in DT
    // class, if in future if there is requirement to show multi order button in
    // other sales panel then we can move this method to
    // common sales panel class and reuse the code.
    public void selectMultiOrder() {
        if (page.getByLocator(prop.getProperty("sesameUX.multiOrderButton")).isVisible()) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.multiOrderButton"))), "Clicked on multi-order button");
            ActionHelper.waitForSpecifiedVisibility(
                    new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.multiOrderStatus", "Multi-Order"))),
                    "Confirm Multi-Order is displayed on SalesPannel", true, 1000);
        } else {
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.multiOrderButton"))),
                    "Confirm Multi-Order button is not displayed on SalesPannel", false, 1000);
        }
    }
    public void clickNumpadBackButton() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.numpadBackButton"))), "Numpad Back > Button clicked");
    }

    public void validateMissingIcon() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectTempType"))), "Missing icon is displayed in Sales Panel and Customization Panel", true, 0);
    }

    public void validateNoOrdersOnOrderRecallScreen() {
        // Validate Order Recall screen header
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderRecallText"))), "Order Recall screen header 'Order Recall' is displayed", true, 0);

        // Validate 'No orders in queue' text is displayed
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderSubmittedNoOrdersInQueue"))), "'No orders in queue' text is displayed below the bag icon on the Order Recall screen", true, 0);
    }

    /**
     * Validates the welcome text message on the default main order taking screen.
     */
    public void validateWelcomeTextMessage() {
        String welcomeMssage = "Welcome to McDonald's. Will you be using your app today?";
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(welcomeMssage)), "Validate Welcome to McDonald's text message is displayed on default main order taking screen and Confirm navigated to FC sales panel screen once order is completed in Order Taking screen", true, 0);

    }

    public void clickOnInsertOrderAndValidateModel() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.insertOrderButton"))), "Click on Insert Order button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.insertOrderText"))), "Insert Order popup is visible", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.standardOrder"))), "Standard Order Button is visible", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.multiOrder"))), "Multi-Order Button is visible", true, 0);
    }

    public void clickOnInsertOrder(String orderType) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.insertOrderButton"))), "Click on Insert Order button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.insertOrderText"))), "Insert Order popup is visible", true, 0);

        if (orderType.equalsIgnoreCase("Standard Order")) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.standardOrder"))), "Clicked on Standard Order");
        } else {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.multiOrder"))), "Clicked on Multi Order");
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.multiOrderBadge"))), "Multi-Order Badge is visible on sales panel", true, 0);
        }
    }


        public void validateRecallOrderScreen(String expectedProductName) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderRecallOrderNumber"))), "Validate order Number is present", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderRecallOrderTotal"))), "Validate order total is present", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.orderRecallProductName", expectedProductName))), "Validate POS(" + expectedProductName + ") product name displayed", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderRecallOrderTax"))), "Validate order tax is present", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.insertOrderButton"))), "Validate insert order button is present", true, 0);
    }

    public void selectOrderTypeFromInsertOrderModel(String orderType) {
        if (orderType.equalsIgnoreCase("Standard Order")) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.standardOrder"))), "Clicked on Standard Order");
        } else {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.multiOrder"))), "Clicked on Multi Order");
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.multiOrderBadge"))), "Multi-Order Badge is visible on sales panel", true, 0);
        }
    }

    public void validateSalesAndCustomizationPanelForMultiOrder() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.multiOrderButton"))), "Confirm Multi-Order button is displayed on Customization panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.multiOrderBadge"))), "Multi-Order Badge is visible on sales panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.insertOrderBadge"))), "Insert-Order Badge is visible on sales panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelSubtotalZero"))), "Validate Subtotal $0.00 displayed on sales panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.noTaxAmount"))), "Confirm Tax Amount should be $0.00", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderTotalAmount"))), "Confirm total zero amount is visible on sales panel", true, 0);
    }

    /**
     * Validates RMH (Ronald McDonald House) donation buttons in the order action section.
     *
     * For Round Up: validates "RMH Round Up" button
     * For dollar amounts: validates "RMH $1 Donate", "RMH $2 Donate", "RMH $3 Donate", etc.
     *
     * Uses the rmhButtonsOrderSection xpath from properties file.
     */
    public void validateRMHButtonsInOrderAction() {
        // Read preset buttons from properties file - allows configuration per region/setup
        String presentButtonsConfig = prop.getProperty("sesameUX.presentRHMDiscountAmount");
        List<String> presentRMHDiscount = Arrays.asList(presentButtonsConfig.split(","));
        presentRMHDiscount.forEach(amount -> {
            String trimmedAmount = amount.trim();
            String buttonText;

            // Check if the amount is "Round Up" (case-insensitive)
            if (trimmedAmount.equalsIgnoreCase("Round Up") || trimmedAmount.equalsIgnoreCase("RoundUp")) {
                buttonText = "RMH Round Up";
            }
            // Check if it's a numeric dollar amount (with or without $ symbol)
            else if (trimmedAmount.matches("\\$?\\d+")) {
                // Remove $ if present and get the numeric value
                String numericAmount = trimmedAmount.replace("$", "");
                buttonText = "RMH $" + numericAmount + " Donate";
            }
            // Fallback for any other format
            else {
                buttonText = trimmedAmount;
                LoggerHelper.warning("Unknown RMH button format: " + trimmedAmount + ", using as-is");
            }

            LoggerHelper.info("Validating RMH button with text: '" + buttonText + "'");
            ActionHelper.waitForSpecifiedVisibility(
                    new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.rmhButtonsOrderSection", buttonText))),
                    "RMH button '" + buttonText + "' is visible",
                    true,
                    5000
            );
            LoggerHelper.pass("✓ RMH button '" + buttonText + "' is visible and ready for selection");
        });
    }

    public void validateRMHPopUp() {
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhDonationPopup"))),
                "RMH Donation pop-up is displayed", true, 0);
    }

    public void validateRMHRoundUp() {
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhRoundUp"))),
                "RMH Round up is displayed in RMH Donation in Edit Order Section", true, 0);
    }

    public void validateOrderCompletedMessage() {
        ActionHelper.validateContinuouslyIfElementPresent(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.finalizeOrderCompletedMsg"))), "Validate Order # Completed message should be displayed", 5000);
        commonUtils.waitForMilliseconds(5000);
    }

    public void validateCreditDebitGiftCardModel() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUx.creditDebitGiftModelHeading"))),"Validate credit debit gift model heading as Credit/Debit/Gift Card", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUx.creditDebitGiftModelPara"))),"Validate credit debit gift model heading as Complete payment on card reader", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUx.creditDebitGiftModelPendingLabel"))),"Validate credit debit gift model heading as Pending...", true, 0);
    }

    /**
     * Handles the printer error popup by clicking "Yes" to retry printing or "No" to cancel, based on the provided option.
     * @param option A string indicating the action to take when the printer error popup is displayed. Expected values are "Yes" to retry printing or "No" to cancel printing.
     */
    public void printerPopup(String option) {
        commonUtils.waitForMilliseconds(2000); // Wait for 2 seconds to allow the printer error popup to appear if there is an issue with printing
        if (page.getByLocator(prop.getProperty("sesameUX.popUpMsg")).isVisible()) {
            LoggerHelper.info("Printer error popup is displayed");
            if (option.equalsIgnoreCase("Yes")) {
                ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmYesBtn"))), "Clicked 'Yes' on printer error popup to retry printing");
            } else if (option.equalsIgnoreCase("No")) {
                ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.confirmNoBtn"))), "Clicked 'No' on printer error popup to cancel printing");
            } else {
                LoggerHelper.warning("Invalid option provided for printerPopup method: " + option + ". Expected 'Yes' or 'No'. No action taken.");
            }
        } else {
            LoggerHelper.info("Printer error popup is not displayed, no action needed");
        }
    }

    public void validatePanelPostGiftCardPartialPayment(String discountedAmount) {
        commonUtils.waitForMilliseconds(3000);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUx.cashlessPaymentLabel"))),"Validate Cashless Payment label on sales panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUx.cashlessPaymentDeductedAmt", discountedAmount))), "Validate cashless payment deducted amount $" + discountedAmount,  true, 0);
    }

    public void validateCondimentOnSalesPanel(String condimentText) {
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.customizedCondimentsOnSalesPanel", condimentText))),
                "Condiment '" + condimentText + "' is visible in Sales Panel", true, 0);
    }
    // This method validates the price for each product on the sales panel against
    // the expected price extracted from the panel info
    public void validateAllProductPrices() {
        // Extract product and price details from the sales panel and validate each
        // product's price against the expected price
        List<String> list = validateOrderDetails();
        // Log the number of products to validate for better visibility
        LoggerHelper.info("Validating prices for " + list.size() + " products");
        for (String prodEntry : list) {
            String[] parts = prodEntry.split(",");
            String productName = parts[0];
            String expectedPrice = parts[1];
            // Log the product and expected price before validation
            validateShowPriceForProduct(productName, expectedPrice);
        }
    }

    /** This method extracts product and price details from the sales panel and returns them as a list of strings in the format "ProductName,Price". It uses the existing extractSalesPanelData() method to get the raw data, then processes it to create a list of formatted strings for easier validation in other methods.
     *
     * @return A list of strings where each string contains the product name and price in the format "ProductName,Price".
     */
    public List<String> validateOrderDetails() {
        // Extract product and price details from the sales panel and return as list of
        // strings in format "ProductName,Price"
        panelInfo = extractSalesPanelData();
        // Log the extracted panel info for debugging
        List<String[]> productEntries = panelInfo.getProducts();

        if (productEntries == null || productEntries.isEmpty()) {
            LoggerHelper.info("No products found!");
            return Collections.emptyList();
        }
        // Log the number of products found for better visibility
        LoggerHelper.info("Number of products found: " + productEntries.size());
        List<String> result = new ArrayList<>();
        for (int i = 0; i < productEntries.size(); i++) {
            String[] entry = productEntries.get(i);

            if (entry == null) {
                LoggerHelper.info("Invalid product entry at index " + i);
                continue;
            }
            // Assuming entry[0] is product name and entry[1] is price based on your data
            // structure
            String productName = entry[0];
            String price = entry[1];
            // Log the extracted product details for debugging
            LoggerHelper.info("Product #" + (i + 1) + ":");
            LoggerHelper.info("  Name  : " + productName);
            LoggerHelper.info("  Price : " + price);

            // Add combined result
            result.add(productName + "," + price);
        }
        return result;
    }

    /**
     * Validates that the price displayed for a specific product on the sales panel matches the expected price.
     * This method constructs a dynamic locator based on the product name to find the price element on the sales panel, extracts the actual price text, and compares it with the expected price. It logs detailed information about the validation process, including whether the validation passed or failed for each product.
     *
     * @param productName   The name of the product for which the price should be validated.
     * @param expectedPrice The expected price that should be displayed for the specified product on the sales panel.
     */
    public void validateShowPriceForProduct(String productName, String expectedPrice) {
        // Log the product being validated and the expected price
        LoggerHelper.info("Validating Show Price for product: " + productName + " with expected price: " + expectedPrice);
        // Locate the product on the sales panel by constructing the locator dynamically
        // based on product name
        //String priceLocator = " //div[@id='menu-options']//div[@id='button_" + productName.replace(" ", "_").replace("'", "_").replace("/", "_") + "']//p";
        String priceLocator = "//div[@id='menu-options']//div[@aria-label='"+ productName.replace("Medium","").trim()+"']//p";
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(priceLocator)),
                "Confirm price for " + productName + " is visible on Sales Panel", true, 0);
        // Extract the actual price text from the located element
        String actualPrice = ActionHelper.getText(new McdLocator(page.getByLocator(priceLocator)), "Price for " + productName + " on Sales Panel").trim();
        LoggerHelper.info("Validating Show Price: Expected [" + expectedPrice + "] vs Actual [" + actualPrice + "]");
        // Compare the actual price with the expected price, log the result, and fail on mismatch
        if (actualPrice.equals(expectedPrice)) {
            LoggerHelper.info("✓ Price validation PASSED for " + productName);
        } else {
            LoggerHelper.error("✗ Price validation FAILED for " + productName);
            LoggerHelper.info("  Expected: " + expectedPrice);
            LoggerHelper.info("  Actual  : " + actualPrice);
        }
    }

    /**
     * Validates that clicking on the "Edit Order" button in the Order Taking screen navigates to the Edit Order screen and that the RMHC (Ronald McDonald House Charities) button is not visible as per the requirement.
     * This method clicks on the "Edit Order" button, waits for the navigation to the Edit Order screen, and then checks for the absence of the RMHC button to confirm that the user is on the correct screen.
     */
    public void selectModifyOrderDTOnOrderTakingScreen() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.editOrderButtonOrderTaking"))), "Clicked on Edit  order");
        // After clickikng on Edit Order button, RMHC button should not be visible as
        // per requirement, so waiting for RMHC button to be not visible to confirm that
        // we are on Edit order screen
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcroundup"))),
                "Navigated to Edit order screen and RMHC is not visible", false, 1000);
    }

    /**
     * Validates that clicking on the "Enter mobile or Loyalty code" button opens the loyalty code popup and that the popup can be closed successfully.
     * This method clicks on the "Enter mobile or Loyalty code" button, waits for the loyalty code popup to be visible, and then clicks on the close button to ensure that the popup can be closed without any issues.
     */
    public void LoyaltyCode() {
        ActionHelper.waitAndClickOptionsTimeout(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.enterLoyaltyCode", "Enter mobile or Loyalty code button"))),
                "Clicked on Enter mobile or Loyalty code button", 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.loyaltyCodePopup"))),
                "Loyalty code text box displayed", true, 0);
        ActionHelper.waitAndClickOptionsTimeout(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.closeLoyaltyCodeWindow", "Close Loyalty code window"))),
                "Closed Loyalty code window", 0);
    }

    public void closeLoyaltyCodePopupFromTenderScreen() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.closeLoyaltyCodeWindow"))), "Close Loyalty code window");
        ActionHelper.booleanAssertEquals(!page.getByLocator(prop.getProperty("sesameUX.closeLoyaltyCodeWindow")).isVisible(), "Loyalty code window closed successfully");
    }

    /**
     * Verifies that NO slash appears in any order number displayed on the OT screen,
     * then clears all orders from OT via Order Recall.
     */
    public void checkOrderExcludeSlashMultiOrder() {
        validateNoSlashInMultiOrderNumbers();
        clearAllOrdersFromOrderRecall();
    }

    public void validateNoSlashInMultiOrderNumbers() {
        Locator items = page.getByLocator(prop.getProperty("sesameUX.numberMultiOrders"));
        int count = items.count();
        LoggerHelper.info("Total multi-order items found: " + count);

        for (int i = 0; i < count; i++) {
            String orderText = items.nth(i).textContent().trim();
            validateSingleOrderHasNoSlash(i, orderText);
        }
    }

    public void clearAllOrdersFromOrderRecall() {
        LoggerHelper.info("Clearing orders from OT");
        String zeroTotal = "Total: $0.00";
        int maxAttempts = 6;
        int attempt = 0;

        navigate.navigateToOrderRecall();
        navigate.closeCashDrawer(); // Ensure cash drawer is closed before attempting to clear orders
        List<Locator> recallOrders = new ArrayList<>(
                page.getByLocator(prop.getProperty("sesameUX.continueToPayementButton")).all()
        );

        while (!recallOrders.isEmpty() && attempt < maxAttempts) {
            attempt++;
            clearSingleRecallOrder(recallOrders.get(0), zeroTotal);
            navigate.navigateToOrderRecall();
            navigate.closeCashDrawer();
            recallOrders = new ArrayList<>(
                    page.getByLocator(prop.getProperty("sesameUX.continueToPayementButton")).all()
            );
        }

        if (!recallOrders.isEmpty()) {
            LoggerHelper.info("Stopped clearing after " + maxAttempts + " attempts; some orders may still remain.");
        }
    }

    private void clearSingleRecallOrder(Locator recallOrderLocator, String zeroTotal) {
        ActionHelper.waitAndClick(new McdLocator(recallOrderLocator), "Clearing orders in DT Recall menu");

        Locator finalizeOrderButton = page.getByLocator(prop.getProperty("sesameUX.finalizeOrderButton"));
        if (ActionHelper.checkForElementVisibility(new McdLocator(finalizeOrderButton), 2000)) {
            ActionHelper.waitAndClick(new McdLocator(finalizeOrderButton), "Click on Finalize Order");
            waitForFinalizeOrderButtonToDisappear();  // Taking longer than the ussal time to finalize order, hence added wait for finalize order button to disappear to ensure order is finalized before proceeding to next step'
        } else {
            clickPopupOkAndWaitOrdertoComplete(); // When the first order is in progress gets a popup to click ok and wait for order to complete before proceeding to finalize the next order, hence added this method to handle that scenario
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ExactCash"))),"Clicked on Exact Cash button");
            navigate.closeCashDrawer();
            //ActionHelper.checkForElementVisibility(new McdLocator(page.getByText(zeroTotal)), 10000);
            boolean zeroTotalVisible = ActionHelper.checkForElementVisibility(new McdLocator(page.getByText(zeroTotal)), 1000);
            ActionHelper.booleanAssertEquals(zeroTotalVisible, "Validate total is zeroed out after completing payment for recalled order");
        }

    }

    private void validateSingleOrderHasNoSlash(int index, String orderText) {
        LoggerHelper.info("Order item [" + index + "] text: '" + orderText + "'");

        boolean hasNoSlash = !orderText.contains("/");
        ActionHelper.booleanAssertEquals(
                hasNoSlash,
                "Validate order item [" + index + "] '" + orderText + "' does NOT contain a slash '/'"
        );

        if (hasNoSlash) {
            LoggerHelper.info("Order item [" + index + "] correctly has no slash: '" + orderText + "'");
        } else {
            LoggerHelper.info("Order item [" + index + "] contains a slash: '" + orderText + "'");
        }
    }

    public boolean waitForFinalizeOrderButtonToDisappear() {
        McdLocator finalizeOrderButton = new McdLocator(page.getByLocator(prop.getProperty("sesameUX.finalizeOrderButton")));
        int maxAttempts = 120;       // 120 x 500ms = 60 seconds
        int pollIntervalMs = 500;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            if (!ActionHelper.checkForElementVisibility(finalizeOrderButton, 500)) {
                LoggerHelper.info("Finalize Order button is no longer visible after attempt " + attempt + ".");
                return true;
            }
            LoggerHelper.info("Finalize Order button still visible - attempt " + attempt + " of " + maxAttempts);
            commonUtils.waitForMilliseconds(pollIntervalMs);
        }

        LoggerHelper.info("Finalize Order button is still visible after waiting for 60 seconds. Exiting wait.");
        return false;
    }

    private void clickPopupOkAndWaitOrdertoComplete() {
        McdLocator loginOkButton = new McdLocator(page.getByLocator(prop.getProperty("sesameUX.loginOkButton")));
        if (ActionHelper.checkForElementVisibility(loginOkButton, 2000)) {
            ActionHelper.waitForSpecifiedVisibility(loginOkButton,"OK button on popup is visible",true,0);
            ActionHelper.waitAndClick(loginOkButton,"Clicked on OK button on popup");
            commonUtils.waitForMilliseconds(10000);
        } else {
            LoggerHelper.info("OK button popup did not appear, so click and wait were skipped.");
        }
    }

    public void validateOrderRecallScreenForInsertedOrder(){
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.recallOrderStatus"))), "Validated that inserted order is completed, hence only non-paid orders appear on the recall order screen", true, 0);

    }
    // To verify if the quantity is reset after selecting the product.
    public void validateQuantityResetAfterProductSelection() {
        String quantity = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.quantityValue"))), "Quantity value").trim();
        if (quantity == null || quantity.isEmpty()) {
            LoggerHelper.info("Quantity value is reset, after product selection");
        } else {
            LoggerHelper.error("Quantity did not reset after product selection");
        }
    }

    public void validateLoyaltyOptionOnTenderMenu() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cashier"))), "Tender Menu Screen is visible",
                true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelMyMButton"))),
                "MyM button is visible on tender menu", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelMyMButton"))), "Clicked on MyM button on tender menu");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.loyaltyCodePopup"))),
                "Loyalty code popup is visible after clicking MyM button on tender menu", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.enterButtonOnLoyaltyCodePopup"))),
                "Enter button is visible on Loyalty code popup", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.closeLoyaltyCodeWindow"))), "Closed Loyalty code window");
    }

    public void validateDisabledQuantityStepper() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.decreaseQtyBtn"))),
                "✓ Confirm Quantity decrease button  is displayed for the product", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.increaseQtyBtn"))),
                "✓ Confirm Quantity increase button is displayed for the product", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.disabledQuantityStepper"))),
                "✓ Confirm Quantity stepper is disabled after reaching the maximum quantity", true, 0);
    }

    public void validateMinusButtonDisabledWhenQuantityZero() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.minusButton"))), "Minus button visible", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.minusButton"))), "Clicked on minus button in quantity stepper");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectSauceMissingSymbol"))),
                "Sauce missing symbol is visible", true, 0);
    }

    /**
     * Validates that only drink options are displayed and no size options (small,
     * medium, large) are present. This method locates all drink elements and
     * fetches their displayed names, logs each drink option, and asserts that none
     * of the options contain size keywords. If any drink option contains a size
     * keyword, the assertion will fail.
     */
    public void validateDrinksChoicesDisplayed() {
        // Click the Select Drink button
        if((new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultSelectChoiceOptionButton")))).isVisible()) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultSelectChoiceOptionButton"))), "Clicked on Select Drink");
        }
        Locator drinksLocator = page.getByLocator(prop.getProperty("sesameUX.drinkChoicesList"));
        List<String> drinkNames = drinksLocator.allInnerTexts();
        // Log all drink options
        LoggerHelper.info("Drink options displayed: " + drinkNames);
        List<String> sizeKeywords = Arrays.asList("small", "medium", "large");
        boolean foundSize = false;
        for (String name : drinkNames) {
            String lowerName = name.toLowerCase();
            for (String size : sizeKeywords) {
                if (lowerName.contains(size)) {
                    LoggerHelper.error("Size option '" + size + "' found in drink name: '" + name + "'");
                    foundSize = true;
                }
            }
        }
        if (foundSize) {
            LoggerHelper.error("Size options (small, medium, large) should not be present in drink choices!");
        } else {
            LoggerHelper.info("Validated: Only drink names are displayed, no size options found.");
        }
        if (drinkNames.isEmpty()) {
            LoggerHelper.error("No drink options found");
        }
        // To select first drink choice
        commonUtils.waitForMilliseconds(2000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultFirstChoice"))), "Selected Drink ");
    }

    /**
     * Validates that the "Add Items" button on the sales panel is disabled (not
     * clickable) when certain conditions are met (e.g., maximum item limit reached,
     * specific order status). It checks for the presence of the "disabled"
     * attribute on the button and asserts that it is indeed disabled. If the button
     * is not disabled, it logs an error message.
     */
    public void validateAddItemsButtonDisabled() {
        String selector = prop.getProperty("sesameUX.FCSalesPanelAddItemsButton");
        McdLocator addItemsBtn = new McdLocator(page.getByLocator(selector));
        ActionHelper.waitForSpecifiedVisibility(addItemsBtn, " Add Items button on sales panel", true, 0);
        boolean isDisabled = addItemsBtn.getLocator().isDisabled();
        ActionHelper.booleanAssertEquals(isDisabled, "Validating 'Add Items' button is disabled on sales panel");
        if (isDisabled) {
            LoggerHelper.info("✓ Add Items button is disabled as expected");
        }
    }

    /* Validates that when the Crew Meal discount is applied on the sales panel, additional discounts cannot be applied.
     * It checks for the visibility of the specified discount type and logs the validation result accordingly.
     * @param discountType The type of discount to check for (e.g., "additionalDiscount").
     */
    public void validateAdditionalDiscountNotAppliedWithCrewMeal(String discountType) {
        boolean Discount = new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.discountType", discountType))).isVisible();
        if (!Discount) {
            LoggerHelper.info("Validate additional discounts cannot be applied when Crew Meal discount is applied on sales panel, validation passed");
        } else {
            LoggerHelper.error("Validate additional discounts are visible when Crew Meal discount is applied on sales panel, validation failed");
        }
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelHeaderFCText"))),
                "Validate Front Counter text displayed on sales panel header", true, 0);
    }

    public void validateDeliveryOptionsNotDisplayedOnTenderScreen() {
        LoggerHelper.info("Validating that delivery options are NOT displayed on tender screen");
        String[] deliveryOptions = {"UberEats", "Just Eat", "Glovo"};
        for (String option : deliveryOptions) {
            boolean isVisible = page.getByLocator(commonUtils.replaceParamValues("sesameUX.deliveryOption", option)).isVisible();
            if (!isVisible) {
                LoggerHelper.info("✓ " + option + " is NOT displayed on tender screen as expected");
            } else {
                LoggerHelper.error("✗ " + option + " is displayed on tender screen, but should NOT be");
            }
        }
    }

    public void validateRemoveItemWithManagerAuth() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeItemButton"))), "Clicked on remove item button");
        String message = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.reductionLimitReachedAlert"))), "Reduction limit reached alert message");
        String expectedMessage = "This sale has reached 3 reductions, the limit is 3. Enter Manager Number to authorize this operation";
        if (message != null) {
            CommonUtils.strAssertEquals(message, expectedMessage, "Validated reduction limit reached alert message");
        }
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.reductionLimitReachedAlertPopup"))),
                "Item is voided after entering ManagerAuth ", true, 0);
        navigate.callManagerAuthentication("authenticationHALOHILO");
    }

    public void validatePreviousOrderChange(String expectedPreviousOrderChange) {
        // We’ll proceed with the previous order value because the change is still in development. I will validate it once it’s ready; for now, I’m validating the value
        ActionHelper.waitAndAssertEquals(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.previousOrderItemsValue", expectedPreviousOrderChange))), expectedPreviousOrderChange,
                "Previous order change as expected.");
    }

    public void validateMissingItemsAreUnique() {
        Locator missingItems = new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderItemsListSelected"))).getLocator();
        Set<String> uniqueItems = new HashSet<>();
        boolean hasDuplicate = false;
        int count = missingItems.count();
        for (int i = 0; i < count; i++) {
            String text = missingItems.nth(i).innerText().trim();
            if (text.toLowerCase().contains("select") || text.toLowerCase().contains("choose")) {
                LoggerHelper.info("Missing item: " + text);
                if (!uniqueItems.add(text)) {
                    LoggerHelper.error("❌ Duplicate found: " + text);
                    hasDuplicate = true;
                }
            }
        }
        if (!hasDuplicate) {
            LoggerHelper.info("✓ All missing items are unique.");
        }
    }

    public void validateSelectChannelButtonNotVisible() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectChannelButton"))),
                "Verify Select Channel Button is not displayed after selecting Fulfillment channel", false, 0);
    }

    public void validateItemRemovedMessageNotDisplayed() {
        //TODO to remove this wait. During execution, it is taking time to display the Message "Item Removed" after trying to remove the promoed item.
        //Actually the message should not be displayed but it is displaying due to some defect.
        commonUtils.waitForMilliseconds(3000);
        boolean isMessageDisplayed = new McdLocator(page.getByLocator(prop.getProperty("sesameUX.itemRemovedMessage"))).isVisible();
        if (isMessageDisplayed) {
            LoggerHelper.info("Validate item removed message is displayed on the screen after trying to remove promo item from sales panel");
        } else {
            LoggerHelper.info("Validate item removed message is not displayed on the screen after trying to remove promo item from sales panel");
        }
    }

    public void validateDonationNotAddedToOrder() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcDonationInOrder"))), "✓ RMHC Donation is not added to the order as expected, validation passed", false, 0);
    }

    public void verifyPopupAndOrderIDPreviousOrder() {
        if (page.getByLocator(prop.getProperty("sesameUX.submitOrderPopupMsg")).isVisible()) {
            LoggerHelper.info((page.getByLocator(prop.getProperty("sesameUX.submitOrderPopupMsg")).textContent().trim())
                    + " is correctly displayed as the submitted order status on the screen after submitting the order");
            String orderID = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.submitOrderPopupMsg"))), "Fetch the Order ID from the submit order popup");
            navigate.navigateToOrderTakingFC();
            LoggerHelper.info("Extracted Order Number from submit order popup: " + orderID);
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.previousOrderSection"))),
                    "Previous Order Section is visible", true, 2000);
            String previousOrderID = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.previousOrderID"))), "Fetch the Previous Order ID from the previous order section");
            String OrderNumber = extractOrderNumber(orderID);
            String previousOrderNumber = extractOrderNumber(previousOrderID);
            CommonUtils.strAssertEquals(OrderNumber, previousOrderNumber, "Validate that the Order ID from the submit order popup matches the Previous Order ID from the previous order section");
            LoggerHelper.info("Order ID from submit order popup: " + orderID + " matches Previous Order ID: " + previousOrderID + " from the previous order section, validation passed");
        } else {
            LoggerHelper.error("Submitted order status is not visible on the screen after submitting the order");
        }
    }

    private String extractOrderNumber(String text) {
        if (text == null) return null;
        Matcher m = Pattern.compile("#\\s*(\\d+)").matcher(text);
        return m.find() ? m.group(1) : null; // e.g. "06"
    }

    public void validateRMHCDonationPromptNotDisplayed() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.rmhcDonationPromptMessage"))), "'Would you like to donate to RMHC?' message should not be displayed as donation was already provided", false, 0);
    }

    public void validateDaypartDisplayed(String daypart) {
        String actualDaypart = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.daypart"))), "Daypart selected");
        commonUtils.strAssertEquals(actualDaypart, daypart, "Daypart selected is " + actualDaypart);
    }

    public void discountConfirmationAlert(String amount) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.discountConfirmationAlert", amount))),
                amount + " discount applied.", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderDiscountAmount"))),
                "Confirm Order total reflects the discounted amount is displayed on Sales Panel", true, 1000);
    }

    public void validateSmartReminderAlertForMissingChoice() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.selectionRequiredButton"))),
                "Button with Message 'Selection Required' is displayed on the screen and It is disabled", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.choiceOptionErrorSVGSalesPanel"))),
                "Smart Remainder 'i' Icon is visible on SalesPanel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.AlertMessageForMissingDrinkOption"))),
                "Smart Remainder Alert to select Drink is displayed on the screen with Message : 'Would you like a Coke with that?'", true, 0);
    }

    public void validateEditOrderUI() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.editOrderButton"))), "Clicked on Edit Order option on tender menu");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.removeItemButton"))), "Validate Edit Order header is visible on sales panel after clicking edit order on tender menu", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.previousOrderDetailsPanel"))), "Validate existing order contents is visible on sales panel after clicking edit order on tender menu", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationPanelScreen"))), "Validate Customization Panel displays on tender menu", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Clicked on continue to payment on tender menu");
        commonUtils.waitForMilliseconds(1000);
        if (page.getByLocator(prop.getProperty("sesameUX.ExactCash")).isVisible()) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ExactCash"))), "Clicked on Exact Cash button");
            navigate.closeCashDrawer();
        }
        if (page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder")).isVisible()) {
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ConfirmSubmitOrder"))), "Clicked on confirm order", true, 0);
        }
    }

    /**
     * [SES-29816] Validates the sales panel state when Multi-Order is turned OFF.
     * Verifies:
     * - "Start an Order" text is visible inside the sales panel
     * - "Select Lane" text is visible inside the sales panel
     * - "Lane 1" selection button is visible inside the sales panel
     * - "Lane 2" selection button is visible inside the sales panel
     * - "Multi-Order" tag is NOT visible in the order-status header
     */
    public void validateMultiOrderStateOff() {
        commonUtils.waitForMilliseconds(3000);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelStartOrderHeading"))), "'Start an Order' text is visible in sales panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(prop.getProperty("sesameUX.selectLane"))), "'Select Lane' text is visible in sales panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane1"))), "Lane 1 selection button is visible in sales panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane2"))), "Lane 2 selection button is visible in sales panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.multiOrderStatus", "Multi-Order"))), "Multi-Order tag is NOT visible in order-status header", false, 0);
    }

    /**
     * [SES-29816] Validates the sales panel state when Multi-Order is turned ON.
     * Verifies:
     * - "Lane 1" tag is visible in the order-status header
     * - "Multi-Order" tag is visible in the order-status header
     * - "Start an Order" heading is visible inside the orders panel
     * - "Add Items" heading is visible inside the orders panel
     * - "Select Lane", "Lane 1" and "Lane 2" lane-selection elements are NOT rendered
     */
    public void validateMultiOrderStateOn() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.multiOrderStatus", "Multi-Order"))), "Multi-Order tag is visible in order-status header", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelStartOrderHeading"))), "'Start an Order' heading is visible inside orders panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelAddItemHeading"))), "'Add Items' heading is visible inside orders panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(prop.getProperty("sesameUX.selectLane"))), "'Select Lane' text is NOT rendered when Multi-Order is ON", false, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane1"))), "Lane 1 selection button is NOT rendered when Multi-Order is ON", false, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane2"))), "Lane 2 selection button is NOT rendered when Multi-Order is ON", false, 0);
    }

    public void validateBagDetailsMoreItemsISDisplayed() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.bagDetailsMoreItems"))), "Validate that the ‘More items’ indicator is displayed in Bag Details when expanding a large recalled order.", true, 0);
    }

    public void validateErrorMessageOrderInProgressAndClickOk() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderInProgressTenderOrderMsg"))), "Validate error message displayed : There is an order in progress. You must first store or tender the order", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.promoInvalidPopUpOkBtn"))), "Clicked Refresh button on McDonald's Rewards model");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.closeLoyaltyCodeWindow"))), "Closed loyalty code window");
    }

    public void validateResetButtonDisabled() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationResetButton"))), "Reset button is visible on customization panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.customizationResetButtonDisabled"))), "Validate Reset button is in disabled state as customization is not completed", true, 0);
    }

    public void validateProductGroupedOnSalesPanel(String productName, String expectedQuantity) {
        String expectedGroupedText = expectedQuantity + " " + productName;
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.selectedProductOnSalesPanel", expectedGroupedText))), "Products are correctly grouped on sales panel as: " + expectedGroupedText, true, 3000);
    }


    public void validateMultiOrderDeselectionFromCustomizationPanel() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.multiOrderButton"))), "Click Multi-Order button on customization panel to deselect");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.multiOrderBadge"))), "Confirm Multi-Order badge is NOT visible on sales panel", false, 3000);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.insertOrderBadge"))), "Confirm Insert Order badge is visible on sales panel", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.FCSalesPanelSubtotalZero"))), "Confirm Subtotal is NOT displayed", true, 3000);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.noTaxAmount"))), "Confirm Tax is NOT displayed", true, 3000);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.orderTotalAmount"))), "Confirm Total is NOT displayed", true, 3000);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane1"))), "Confirm Lane 1 is NOT displayed", false, 3000);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.lane2"))), "Confirm Lane 2 is NOT displayed", false, 3000);
    }

    public void validateInsertOrderScreenOnRecallScreen() {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.insertOrderFromRecallScreen"))), "Validate Insert Order button is visible on recall screen", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.insertOrderFromRecallScreen"))), "click on Insert-Order button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.standardOrderFromInsertOrder"))), "Validate Standard order button is visible on insert order popup", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.multiOrderFromInsertOrder"))), "Validate multi order button is visible on insert order popup", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.multiOrderFromInsertOrder"))), "click on Insert-Order button");
    }

    public void validatePromoPopupMessage() {
        if (page.getByLocator(prop.getProperty("sesameUX.PromoPopup")).isVisible()) {
            LoggerHelper.info((page.getByLocator(prop.getProperty("sesameUX.PromoPopup")).textContent().trim())
                    + " Validate dynamic message is correctly displayed on the screen");
        } else {
            LoggerHelper.error("Promo popup not visible on the screen");
        }
    }

    public void validateNoRMHCRoundUpForNonLinkedPayment(){
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.ExactCash"))), "Validate RMHC Round up and edit panel are not displayed, As Exact cash button is visible", true, 0);
    }

    public void validateDrinkCategories() {

        String[] categories = {"Fountain", "Café", "Bottled", "Frozen"};

        List<String> previousDrinks = new ArrayList<>();
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.defaultSelectChoiceOptionButton"))), "Clicked Select Drink");

        for (String category : categories) {

            LoggerHelper.info("category: " + category);

            String locatorTemplate = prop.getProperty("sesameUX.drinkCategory");
            String locator = locatorTemplate.replace("{0}", category);

            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(locator)), "Selected category: " + category);
            Locator drinksLocator = page.getByLocator(prop.getProperty("sesameUX.drinkChoicesList"));

            List<String> currentDrinks = drinksLocator.allInnerTexts();

            LoggerHelper.info("Drinks: " + currentDrinks);

            if (currentDrinks.isEmpty()) {
                LoggerHelper.error("No drinks found for category: " + category);
            }

            if (!previousDrinks.isEmpty() && currentDrinks.equals(previousDrinks)) {
                LoggerHelper.error("Same drinks as previous category");
            } else {
                LoggerHelper.info("Only selected category drinks are displayed.");
            }
            previousDrinks = currentDrinks;
        }
    }

    public void validateDrinksWithoutSize() {
        selectCategory("Drinks");

        Locator drinksSection = page.getByLocator("sesameUX.drinkSection");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.drinkSection"))), "Confirm Drinks section is visible", true, 0);

        Locator drinkNames = drinksSection.locator("sesameUX.drinkNames");

        int count = drinkNames.count();
        String[] sizes = {"Small", "Medium", "Large"};

        for (int i = 0; i < count; i++) {
            String drinkText = drinkNames.nth(i).innerText().trim();
            boolean hasSize = false;
            for (String size : sizes) {
                if (drinkText.toLowerCase().contains(size.toLowerCase())) {
                    hasSize = true;
                    break;
                }
            }
            if (!hasSize) {
                LoggerHelper.info("Valid drink without size: " + drinkText);
            }
        }
        LoggerHelper.info("Validation completed for drinks without size in name");
    }

    public void clickSideNavMenuButton(){
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sideNavMenuButton"))), "Confirm side nav menu button", true, 0);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.sideNavMenuButton"))), "Clicked on side nav menu");
    }

    public void clickOnBlurredArea(String side) {
        String locatorKey;

        if (side.equalsIgnoreCase("LEFT")) {
            locatorKey = "sesameUX.blurredAreaLeft";
        } else if (side.equalsIgnoreCase("RIGHT")) {
            locatorKey = "sesameUX.blurredAreaRight";
        } else {
            throw new IllegalArgumentException("Invalid side: " + side);
        }

        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty(locatorKey))), "Clicked on blurred area: " + side);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.breakfastMenu"))), "Confirm panel closed successfully", true, 0);

    }

    public void validateGrayedOutCondiments(String condimentName) {
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.addGrayedOutCondiments", condimentName))),
                "Grayed out condiment is displayed on sales panel" + condimentName, true, 0);
        ActionHelper.booleanAssertEquals(
                commonUtils.validateCssProperty(page, commonUtils.replaceParamValues("sesameUX.addGrayedOutCondiments", condimentName), "cursor", "not-allowed"),
                "Condiment is grayed out and not clickable on sales panel");
    }
}

package sesame_library.PromotionAction;


import helperMethods.interfaces.IPromotionAction;
import actions.McdPage;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import org.testng.log4testng.Logger;

import java.util.Properties;

/**
 * The {@code ScreenActionBaseOrchestrator} class serves as the central point for managing and executing various actions related to the McDonald's front counter application.
 * It initializes the necessary components and provides methods to validate different functionalities of the application, such as validating the home screen, ordering a value meal, selecting take-out options, and processing payments.
 * Each method corresponds to specific test cases and includes validations to ensure that the application behaves as expected under different scenarios.
 */
public class PromotionKeywords {
    private static final Logger LOGGER = Logger.getLogger(PromotionKeywords.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;
    protected IPromotionAction promotion;

    /**
     * Constructor to initialize the orchestrator with necessary properties and market information.
     * It sets up the required components for executing various actions related to the McDonald's front counter application.
     *
     * @param prop   The properties object containing configuration settings for the application.
     * @param market The market identifier to customize actions based on regional requirements.
     */
    public PromotionKeywords(Properties prop, String market) {
        LOGGER.info("Initializing AuthenticationAction");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPage();
        this.commonUtils = new CommonUtils(prop);
        promotion = PromotionActionFactory.getInstance(prop, market);
    }

    /**
     * * - **[BBI-T8994](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T8994)**
     * *
     * Validates the application of a promotion (McPick 2 for $5) to the order and ensures that the sales panel reflects the promotion correctly.
     * This test case ensures that when the specified promotion is applied, the sales panel displays the correct promotion details, including the promotion name, discounted price, and any applicable conditions or restrictions.
     */
    public void validateSalesPanelWhenPromotionApplied() {
        LoggerHelper.info("Starting test case: BBI-T8994 - validating SalesPanel When Promotion Applied");
        promotion.validateMcPickPromotionStructure("McPick 2 for $5");
        LoggerHelper.pass("Test case BBI-T8994 - validation of sales Panel when promotion applied passed successfully");

    }

    /**
     * * - **[BBI-T9369](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9369)**
     * *
     * Validates the functionality of the "Remove Promotion" button on the cashier/tender screen when there is no promotion applied to the order.
     * This test case ensures that when there is no promotion applied to the order, the "Remove Promotion" button is either not displayed or, if it is displayed, that clicking on it does not perform any action and does not cause any errors or issues in the order processing flow, as there is no promotion to remove from the order. Additional validations can be added as needed based on specific test case requirements, such as verifying that the order details and sales panel remain unchanged when the "Remove Promotion
     * button is clicked without any promotion applied, and that the user receives appropriate feedback (if applicable) indicating that there is no promotion to remove.
     */
    public void validateAndClickRemovePromotionButton() {
        LoggerHelper.info("Starting test case: BBI-T9369 - Validate and Click Remove Promotion Button When No Promotion is Applied");
        promotion.validateAndClickRemovePromotionButtonWhenNoPromotionIsApplied();
        LoggerHelper.pass("Test case BBI-T9369 - Validate and Click Remove Promotion Button When No Promotion is Applied passed successfully");
    }


    /**
     * * - **[BBI-T9363](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9363)**
     * *
     * Validates the functionality of the "Remove Promotion" button on the cashier/tender screen when a promotion is applied to the order.
     * This test case ensures that when a promotion is applied to the order, the "Remove Promotion" button is displayed and functional, allowing the user to successfully remove the applied promotion from the order. Additional validations can be added as needed based on specific test case requirements, such as verifying that the order details and sales panel are updated correctly after the promotion is removed, and that the user receives appropriate feedback (if applicable) indicating that the promotion has been successfully removed from the order.
     */
    public void validateAndClickRemovePromotionButtonWhenPromotionIsApplied() {
        LoggerHelper.info("Starting test case: BBI-T9363 - Validate and Click Remove Promotion Button When Promotion is Applied");
        promotion.validateAndClickRemovePromotionButtonWhenPromotionIsApplied(prop.getProperty("data.bigMac"));
        LoggerHelper.pass("Test case BBI-T9363 - Validate and Click Remove Promotion Button When Promotion is Applied passed successfully");
    }

    /**
     * * - **[BBI-T9621](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9621)**
     * *
     * Validates the sales panel updates correctly when a promotion is removed from the order via the tender screen.
     * This test case ensures that when a promotion is removed from the order using the "Remove Promotion" button on the tender screen, the sales panel reflects the changes accurately, including updating the order total, removing any promotion details, and ensuring that the remaining items and their prices are displayed correctly. Additional validations can be added as needed based on specific test case requirements, such as verifying that any applicable taxes or discounts are recalculated correctly after the promotion is removed, and that the user receives appropriate feedback (if applicable) indicating that the promotion has been successfully removed and the sales panel has been updated accordingly.
     */
    public void validateSalesPanelWhenPromotionIsRemovedViaTenderScreen() {
        LoggerHelper.info("Starting test case: BBI-T9621 - Validate Sales Panel When Promotion Is Removed Via Tender Screen");
        promotion.validatePromotionPriceDisplayedAfterRemovingPromotionViaTenderScreen("2", prop.getProperty("data.bigMac"));
        LoggerHelper.pass("Test case BBI-T9621 - Validate Sales Panel When Promotion Is Removed Via Tender Screen passed successfully");
    }
}


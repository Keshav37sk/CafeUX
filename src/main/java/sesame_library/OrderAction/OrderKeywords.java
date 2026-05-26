package sesame_library.OrderAction;


import helperMethods.interfaces.ICustomizationAction;
import java.util.Properties;

import org.testng.log4testng.Logger;

import actions.McdPage;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import helperMethods.interfaces.IOrderAction;
import sesame_library.CustomizationAction.CustomizationActionBase;
import sesame_library.CustomizationAction.CustomizationKeywords;
import sesame_library.ScreenAction.ScreenKeywords;

/**
 * The {@code PaymentActionBaseOrchestrator} class serves as the central point
 * for managing and executing various actions related to the McDonald's front
 * counter application. It initializes the necessary components and provides
 * methods to validate different functionalities of the application, such as
 * validating the home screen, ordering a value meal, selecting take-out
 * options, and processing payments. Each method corresponds to specific test
 * cases and includes validations to ensure that the application behaves as
 * expected under different scenarios.
 */
public class OrderKeywords {
    private static final Logger LOGGER = Logger.getLogger(OrderKeywords.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;
    protected IOrderAction order;
    protected CustomizationKeywords customizationOrchestrator;
    protected ScreenKeywords screenOrchestrator;
    protected ICustomizationAction customization;

	/**
	 * Constructor to initialize the orchestrator with necessary properties and
	 * market information. It sets up the required components for executing various
	 * actions related to the McDonald's front counter application.
	 *
	 * @param prop   The properties object containing configuration settings for the
	 *               application.
	 * @param market The market identifier to customize actions based on regional
	 *               requirements.
	 */
	public OrderKeywords(Properties prop, String market) {
		LOGGER.info("Initializing AuthenticationAction");
		this.prop = prop;
		this.page = PlaywrightManager.getInstance().getPage();
		this.commonUtils = new CommonUtils(prop);

        // Route to correct action class via factory (handles legacy vs sesame automatically)
        order = OrderActionFactory.getInstance(prop, market);
        screenOrchestrator = new ScreenKeywords(prop, market);
        customizationOrchestrator = new CustomizationKeywords(prop, market);
        customization = new CustomizationActionBase(prop, market);
    }

	/**
	 * * -
	 * **[BBI-T8988](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T8988)**
	 * Validates the selection of a product from the menu and the corresponding
	 * options available for customization. This test case ensures that when a
	 * product is selected, the appropriate options for customization are displayed,
	 * including the availability of the "Make Meal" button and the functionality of
	 * the customization panel for different customization types (No, Light, Only,
	 * Add, Sub). Additional validations can be added as needed based on specific
	 * test case requirements, such as verifying that the correct options are
	 * displayed for the selected product and that the "Select Channel" button is
	 * displayed on the screen.
	 */
	// Order any Single Sandwich
	public void orderAnySingleSandwich() {
		LoggerHelper.info("Starting test case: BBI-T8988 - Order any Single Sandwich");
		screenOrchestrator.validateMenuCategories();// BBI-T9319
		selectSandwichFromMenuCategories();// BBI-T9613
		selectSandwichBigMac();// BBI-T9614
		customizationOrchestrator.validateCustomizationOnScreenForSandwich();// BBI-T9615
		LoggerHelper.pass("Test case BBI-T8988 - Order any Single Sandwich passed successfully");
	}

	/**
	 * * * -
	 * **[BBI-T9613](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9613)**
	 * * Validates the selection of a sandwich from the menu categories and ensures
	 * that the appropriate options for customization are displayed for the selected
	 * sandwich. This test case focuses on verifying that when a sandwich is
	 * selected from the menu categories, the correct options for customization are
	 * presented to the user, allowing them to customize their order according to
	 * their preferences.
	 */
	public void selectSandwichFromMenuCategories() {
		LoggerHelper.info("Starting test case: BBI-T9613 - Select Sandwich from Menu Categories");
		order.selectCategory(prop.getProperty("data.sandwichesMenu"));
		LoggerHelper.pass("Test case BBI-T9613 - Select Sandwich from Menu Categories passed successfully");
	}

	/**
	 * * -
	 * **[BBI-T9614](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9614)**
	 * * Validates the selection of a sandwich from the menu categories and ensures
	 * that the appropriate options for customization are displayed for the selected
	 * sandwich. This test case focuses on verifying that when a sandwich is
	 * selected from the menu categories, the correct options for customization are
	 * presented to the user, allowing them to customize their order according to
	 * their preferences.
	 */
	public void selectSandwichBigMac() {
		LoggerHelper.info("Starting test case: BBI-T9614 - Select Sandwich Big Mac");
		order.selectProduct(prop.getProperty("data.bigMac"));
		LoggerHelper.pass("Test case BBI-T9614 - Select Sandwich Big Mac passed successfully");
	}

	/**
	 * * -
	 * **[BBI-T9085](https://mcd-tools.atlassian.net/jira/software/projects/BBI/apps/3feb7ced-1450-4676-aded-099c99bf534b/2baaeb69-15ac-4955-8eb6-e346aa1567aa#/v2/testCase/BBI-T9085)**
	 * * Validates the application of promotional deals and the selection of a
	 * specific sandwich (Big Mac) from the menu categories. This test case ensures
	 * that when promotional deals are applied, the user can select the Big Mac
	 * sandwich from the menu categories and that the appropriate options for
	 * customization are displayed for the selected sandwich, allowing them to
	 * customize their order according to their preferences.
	 */
	public void applyPromotionalDealsAndSelectSandwichBigMac() {
		LoggerHelper.info("Starting test case: BBI-T9085 - Apply Promotional Deals and Select Sandwich Big Mac");
		order.selectProduct(prop.getProperty("data.bigMac"), prop.getProperty("data.sandwichesMenu"), "Lunch", "2");
		LoggerHelper
				.pass("Test case BBI-T9085 - Apply Promotional Deals and Select Sandwich Big Mac passed successfully");
	}

	/**
	 * * -
	 * **[BBI-T9023](https://mcd-tools.atlassian.net/jira/software/projects/BBI/apps/3feb7ced-1450-4676-aded-099c99bf534b/2baaeb69-15ac-4955-8eb6-e346aa1567aa#/v2/testCase/BBI-T9023)**
	 * Validates the selection of a drink product from the menu and the
	 * corresponding options available for customization. This test case ensures
	 * that when a drink product is selected, the appropriate options for
	 * customization are displayed, including the default size selection and the
	 * availability of customization options such as quantity, drink details with
	 * image, size options (Small, Medium, Large, Child & Senior), reset button,
	 * customize options buttons (No, Light, Only, Add & Sub), ask me button, and
	 * remove item option.
	 */
	public void orderAnySingleDrink(String productName, String customizationType, String customizationTypeOnSalesPanel,
			String customizationOptions) {
		LoggerHelper.info("Starting test case: BBI-T9023 - Order any Single Drink");
		order.selectProduct(productName, "Drinks");
		customization.validateCurrentItemOnCustomizationPanel(productName);
		customization.validateDrinkCustomizationScreen();
		customization.selectCustomization("Item", customizationType, customizationTypeOnSalesPanel,
				customizationOptions);
		LoggerHelper.pass("Test case BBI-T9023 - Order any Single Drink passed successfully");
	}

	/**
	 * * -
	 * **[BBI-T9357](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9357)**
	 * * Validates the process of changing the size of a drink and ensuring that the
	 * updated size is reflected correctly on the sales panel. This test case
	 * ensures that when the size of a drink is changed, the sales panel updates to
	 * display the new size along with the corresponding price and any applicable
	 * details related to the drink order.
	 */

	public void validateDrinkSizeSelection(String productName, String size, String sizeDisplayedOnSalesPanel,
			String expectedDrinkWithSize, String customizationType, String customizationLevel,
			String customizationOption) {
		LoggerHelper.info("Starting test case: BBI-T9357 - Validate change size selection of a Drink");
		customization.selectDrinkSizeAndValidateOnSalesPanel(size, sizeDisplayedOnSalesPanel, productName);
		order.validateDrinkSizeChanged(expectedDrinkWithSize);
		customization.selectCustomization("Item", customizationType, customizationLevel, customizationOption);
		LoggerHelper.pass("Test case: BBI-T9357 - Validate change size selection of a Drink passed successfully");
	}

	/**
	 * * -
	 * **[BBI-T9323](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9323)**
	 * UX POS - Validate Happy Meal Order Validates the complete Happy Meal ordering
	 * process including product selection, missing choice validations, toy
	 * selection, and drink selection. This test ensures that Happy Meal ordering
	 * flow works correctly with
	 */
	public void validateHappyMealOrder() {
		LoggerHelper.info("Starting test case: BBI-T9323 - Validate Happy Meal Order");
		order.missingItemAlertForHappyMeal();
		customization.validateCustomizationScreenForHappyMealToy();
		customization.validateCustomizationScreenForHappyMealDrink();
		order.selectHappyMealDrink(prop.getProperty("data.coke"), prop.getProperty("data.fountain"));
		LoggerHelper.pass("Test case BBI-T9323 - Validate Happy Meal Order: PASSED");
	}

	/**
	 * UX POS - Select Cheeseburger Sandwich from Menu
	 * <p>Validates the selection of a Cheeseburger sandwich from the menu. This method
	 * ensures that when a Cheeseburger is selected, the product is successfully added
	 */
	public void selectSandwichCheeseburger() {
		LoggerHelper.info("Starting test case: Select Sandwich cheeseBurger");
		order.selectProduct(prop.getProperty("data.cheeseBurger"), prop.getProperty("data.sandwichesMenu"));
		LoggerHelper.pass("Select Sandwich cheeseBurger passed successfully");
	}

	/**
	 * UX POS - Select Hamburger Happy Meal from Menu
	 * Validates the selection of a Hamburger Happy Meal from the menu. This method
	 * ensures that when a Happy Meal is selected, the system navigates through the
	 * Happy Meal selection process and successfully selects the Hamburger option as
	 */
	public void selectHamburgerHappyMeal(){
		LoggerHelper.info("Starting: Select Hamburger Happy Meal");
		order.selectHappyMeal();
		order.selectHamburgerHappyMeal();
		LoggerHelper.pass("Select Hamburger Happy Meal: PASSED");
	}

	/**
	 * UX POS - Click Make A Meal Button
	 * Validates the functionality of the "Make A Meal" button in the customization panel.
	 * This method ensures that when a single sandwich item is selected, the "Make A Meal"
	 * button is available and can be clicked to convert the single item into a meal combo
	 * which includes side and drink options.
	 */
	public void clickMakeAMeal(){
		LoggerHelper.info("Starting: Click Make A Meal");
		order.clickMakeAMeal();
		LoggerHelper.pass("Click Make A Meal: PASSED");
	}

    /**
     * UX POS - Validate Multiple Products in Order
     * This test validates the ability to add multiple different products to the same order
     * and ensures that each product is correctly added to the sales panel. The test verifies
     * that the ordering system can handle multiple product selections from the same menu category,
     */
    public void validateMultipleProductsInOrder(){
        LoggerHelper.info("Starting: Validate Multiple Products in Order");
        
        LoggerHelper.info("Step 1: Select Hamburger from Sandwiches menu");
        order.selectProduct(prop.getProperty("data.hamBurger"), prop.getProperty("data.sandwichesMenu"));
        
        LoggerHelper.info("Step 2: Select Cheeseburger with Lunch promotional deal (quantity: 4)");
        order.selectProduct(prop.getProperty("data.cheeseBurger"), prop.getProperty("data.sandwichesMenu"),"Lunch","4");
        
        LoggerHelper.info("Step 3: Select McChicken from Sandwiches menu");
        order.selectProduct(prop.getProperty("data.mcChicken"), prop.getProperty("data.sandwichesMenu"));
        
        LoggerHelper.pass("Validate Multiple Products in Order: PASSED");
    }
}
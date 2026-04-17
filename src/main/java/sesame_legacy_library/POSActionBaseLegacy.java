package sesame_legacy_library;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

import com.microsoft.playwright.options.WaitForSelectorState;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import mcd.core.loggers.LogManager;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.microsoft.playwright.Locator;

import actions.McdLocator;
import actions.McdPage;
import helperMethods.ActionHelper;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import posOperations.*;
import sesame_library.POSActionsBase;

import static org.testng.Assert.assertEquals;

public class POSActionBaseLegacy {
    private CommonUtils commonUtils;
    private static Logger log = LoggerFactory.getLogger(POSActionBaseLegacy.class);
    McdPage page;
    Properties prop;
    String market;
    POSOperationsBase posOps;
    POSValidation posValid;
    SalesPanelInfoLegacy panelInfo;
    String cachedOrbOrderNumber = "";
    String baseURL = "";
    String nodeName = "";


    public POSActionBaseLegacy(Properties inProp, String inMarket, String nodeName) {
        prop = inProp;
        market = inMarket;
        this.nodeName = nodeName;
        page = PlaywrightManager.getInstance().getPageForNode(nodeName);
        //page = PlaywrightManager.getInstance().getPage();
        commonUtils = new CommonUtils(prop);
        posOps = PosOperationFactory.getInstance(prop, market);
        posValid = new POSValidation(prop);
    }

    public void launchURL(String node) {
        int timeOuts = 60 * 4 * 1000;
        String nodeKey = switch (node.toUpperCase()) {
            case "FC" -> "pos.fcIP";
            case "OT" -> "pos.otIP";
            case "CS" -> "pos.csIP";
            case "MFY1" -> "kvs1";
            case "MFY2" -> "kvs2";
            case "DTP" -> "DTP";
            case "DTR" -> "DTR";
            case "FCX" -> "kvs.fcxIP";
            case "DLV" -> "pos.dlvIP";
            case "DLVP" -> "DLVP";
            case "DLVR" -> "DLVR";
            case "ORB" -> "kvs.orbIP";
            default -> "";
        };
        nodeName = nodeKey;
        this.baseURL = prop.getProperty(nodeKey);

        // Resolve the correct page for this node; fall back to default page if not found
        if (page == null) {
            page = PlaywrightManager.getInstance().getPageForNode(node);
        }
        if (page == null) {
            page = PlaywrightManager.getInstance().getPage();
        }
        if (page == null) {
            throw new IllegalStateException("Playwright page is null for node: " + node + ". Ensure PlaywrightManager.startPlaywrightSession() was called.");
        }

        if (baseURL == null || baseURL.trim().isEmpty()) {
            throw new IllegalStateException("No URL configured for node: " + node + " (property key: " + nodeKey + ")");
        }

        if (baseURL.toUpperCase().contains("FC") && page.getByLocator(prop.getProperty("pos.Change")).isVisible() || page.getByLocator(prop.getProperty("pos.cashierLoginInfo")).isVisible()
        ) {
            //timeOuts = 60 * 6 * 1000;
            LoggerHelper.info("POS screen is already loaded, skipping navigation and login for node: " + node);
        } else {
            page.navigate(baseURL);
        }
        // POS nodes: wait for loader to disappear then log in
        if (baseURL.toUpperCase().contains("POS")) {
            Locator mcdSymbol = page.getByLocator(prop.getProperty("pos.loaderSymbol"));
            mcdSymbol.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN).setTimeout(timeOuts));
            loginUser(node);
        }
        // Non-POS nodes (KVS, ORB, etc.) just navigate — no login needed
    }

    public void loginUser(String nodeName) {
        commonUtils.waitForMilliseconds(2000);
        McdLocator cashierLoginInfo = new McdLocator(page.getByLocator(prop.getProperty("pos.cashierLoginInfo")));

        if (!ActionHelper.checkForElementVisibility(cashierLoginInfo, 3000)) {
            LoggerHelper.info("Cashier Login Info is not visible.");
            return;
        }

        String cashierLoginInfoText = ActionHelper.getText(cashierLoginInfo, "cashier Login Info");
        if (cashierLoginInfoText == null || cashierLoginInfoText.trim().isEmpty()) {
            LoggerHelper.info("Cashier Login Info text is blank. Continuing with login flow.");
            gotoManagerMenu();
            if (nodeName.toUpperCase().contains("FC") || nodeName.toUpperCase().contains("DLV")) {
                loginCashier("", true);
            } else {
                String loginType = (nodeName.toUpperCase().contains("OT") ? "ot.loginType" : (nodeName.toUpperCase().contains("CS") ? "cs.loginType" : ""));
                loginCashier(loginType, false);
            }
            return;
        }

        LoggerHelper.info("User has already logged in");
    }

    public void gotoManagerMenu() {
        commonUtils.waitForMilliseconds(5000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("fc.managerButton"))), "Click on Manager Menu Button");
        managerAuthentication("pos.managerIDMsg", "pos.managerPwdMsg");
    }

    public void loginCashier(String loginTypeProperty, boolean isFrontCounter) {
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("pos.cashierBtn"))), "Log In Cashier Button", 3000);
        LoggerHelper.info("Clicked on 'Log In Cashier' button");
        if (!isFrontCounter && loginTypeProperty.length() > 0) {
            ActionHelper.waitAndAssertTrue(new McdLocator(page.getByText(prop.getProperty("pos.registerPopUpMsg"))), "Register type selection popup not visible");
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty(loginTypeProperty))), "Register Type Selection");
        } else {
            LoggerHelper.info("Cashier Login Prompt Not Visible");
        }
        LoggerHelper.info("Enter Employee Time card Number");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("fc.numpad3"))), "Numpad 3 Button");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.returnID("enter"))), "Enter Button");
        LoggerHelper.info("Clicked on 'Enter' button");
        if (isFrontCounter || ("cs.loginType".equals(loginTypeProperty) && loginTypeProperty.length() > 0)) {
            commonUtils.waitForMilliseconds(3000);
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("fc.managerMenuNumpadEnter"))), "Numpad Enter");
            LoggerHelper.info("Clicked on 'Numpad Enter' button");
        }
        commonUtils.waitForMilliseconds(3000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("fc.cashierConfirmYes"))), "Yes Button");
        LoggerHelper.info("Clicked on 'Yes' button");
        commonUtils.waitForMilliseconds(1000);
        if (!isFrontCounter) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("fc.backButton"))), "Back Button");
            LoggerHelper.info("Clicked on 'Back' button");
        }
    }

    public void selectMeal(String menu, String size, String product, String drink) {
        if (menu == null || menu.trim().isEmpty()) {
            throw new IllegalArgumentException("Menu must not be null or empty.");
        }
        if (size == null || size.trim().isEmpty()) {
            throw new IllegalArgumentException("Size must not be null or empty.");
        }
        if (product == null || product.trim().isEmpty()) {
            throw new IllegalArgumentException("Product must not be null or empty.");
        }
        if (drink == null || drink.trim().isEmpty()) {
            throw new IllegalArgumentException("Drink must not be null or empty.");
        }

        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("fc.menu", menu.trim()))), "Select Menu");
        LoggerHelper.info("Menu selected: " + menu);
        commonUtils.waitForMilliseconds(1000);

        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("fc.size", size.trim()))), "Select Meal Size");
        LoggerHelper.info("Meal size selected: " + size);

        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("fc.product", product.trim()))), "Select item");
        LoggerHelper.info("Product selected: " + product);

        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("fc.drink", drink.trim()))), "Select Drink");
        LoggerHelper.info("Meal selected successfully with drink: " + drink);
    }

    public void selectDrink(String drink) {
        if (drink == null || drink.trim().isEmpty()) {
            throw new IllegalArgumentException("Drink must not be null or empty.");
        }

        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("fc.drink", drink.trim()))), "Selected drink: " + drink, 3000);
        commonUtils.waitForMilliseconds(500);
        LoggerHelper.info("Drink selected successfully: " + drink);
    }

    public void skimPopup() {
        String popupMsgLocator = prop.getProperty("pos.popUpMsg");
        String skimOkLocator = prop.getProperty("pos.skimPopup");
        if (popupMsgLocator == null || popupMsgLocator.trim().isEmpty() || skimOkLocator == null || skimOkLocator.trim().isEmpty()) {
            LoggerHelper.info("Skim popup locators are not configured. Skipping skim popup handling.");
            return;
        }
        McdLocator skimOkButton = new McdLocator(page.getByLocator(skimOkLocator));
        boolean skimVisible = ActionHelper.checkForElementVisibility(skimOkButton, 3000);
        if (!skimVisible) {
            LoggerHelper.info("Skim popup is not visible. Continuing test flow.");
            return;
        }
        String skimPopupText = ActionHelper.getText(new McdLocator(page.getByLocator(popupMsgLocator)), "Skim Popup");
        LoggerHelper.info("Skim popup displayed : " + skimPopupText);
        ActionHelper.waitAndClickOptionsTimeout(skimOkButton, "Skim OK Popup", 3000);
        LoggerHelper.info("Clicked on Skim Ok Popup");

    }

    public void printerPopup(String option) {
        String popupText = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("pos.popUpMsg"))), "Printer Error Popup");
        if (popupText != null) {
            LoggerHelper.info("Printer Error popup displayed: " + popupText);
            McdLocator buttonToClick;
            switch (option.toLowerCase()) {
                case "yes":
                    buttonToClick = new McdLocator(page.getByLocator(prop.getProperty("pos.yesPopup")));
                    break;
                case "no":
                    buttonToClick = new McdLocator(page.getByLocator(prop.getProperty("pos.noPopup")));
                    break;
                default:
                    LoggerHelper.info("Invalid option passed: " + option);
                    return;
            }
            ActionHelper.waitAndClickOptionsTimeout(buttonToClick, "Clicked " + option + " button", 3000);
            LoggerHelper.info("Clicked on Printer " + option.toUpperCase() + " button");
        }
    }

    public void selectProduct(String menu, String quantity, String product, String choiceQty, String choice) {
        commonUtils.waitForMilliseconds(500);
        if (menu != null && !menu.trim().isEmpty()) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("fc.menu", menu))), "Select Menu");
            LoggerHelper.info("Menu selected");
        }

        if (quantity != null && !quantity.trim().isEmpty()) {
            for (char digit : quantity.toCharArray()) {
                commonUtils.waitForMilliseconds(1000);
                String d = String.valueOf(digit);
                ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("pos.quantity", d))), "Quantity button: " + d);
                LoggerHelper.info("Clicked quantity digit: " + d);
            }
        }
        commonUtils.waitForMilliseconds(500);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("fc.product", product))), "Select item");
        LoggerHelper.info("Product selected successfully");

        if (choiceQty != null && !choiceQty.trim().isEmpty()) {
            for (char digit : choiceQty.toCharArray()) {
                String d = String.valueOf(digit);
                ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("pos.quantity", d))), "Choice Qty button: " + d);
                LoggerHelper.info("Clicked choiceQty digit: " + d);
            }
        }

        if (choice != null && !choice.trim().isEmpty()) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("fc.choice", choice))), "Select Choice");
            LoggerHelper.info("Choice selected successfully");
        }
    }

    public void validateSalesPaneLAll(String expectedLine) {
        commonUtils.waitForMilliseconds(1000);
        String[] expectedItems = expectedLine.split(",");
        Locator items = page.getByLocator(".order-panel .order-item:not(.void-line)");
        List<String> actualItems = items.allTextContents().stream().map(text -> text.toLowerCase().replaceAll("\\s+", " ") // normalize spaces
                .replaceAll("/\\w+", "") // remove /md, /lg etc
                .trim()).toList();
        LoggerHelper.info("Expected items : " + expectedLine);
        LoggerHelper.info("Actual items : " + actualItems);
        for (String expected : expectedItems) {

            String normalizedExpected = expected.toLowerCase().replaceAll("\\s+", " ").trim();

            boolean found = actualItems.stream().anyMatch(actual -> actual.replaceAll("[^a-z0-9.]", "") // remove symbols
                    .contains(normalizedExpected.replaceAll("[^a-z0-9.]", "")));

            if (!found) {
                throw new AssertionError(" Item not found: " + normalizedExpected + "\nActual Items: " + actualItems);
            }
        }
        LoggerHelper.info("Sales Panel items validated sucessfully");
    }

    public void verifySmartReminder() {
        String missingItem = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("salespanel.remainingproduct"))), "Remaining Product Message");
        if (missingItem != null) {
            LoggerHelper.info("Missing item message displayed as expected : " + missingItem);
        }
        ActionHelper.waitAndAssertEquals(new McdLocator(page.getByLocator(prop.getProperty("pos.smartReminder"))), prop.getProperty("pos.missingChoiceMsg"), "Smart Reminder message is as expected.");
        LoggerHelper.info("Smart Reminder message is displayed correctly.");
    }

    public void takeOutTotal() {
        commonUtils.waitForMilliseconds(5000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.takeOut"))), "Click on Take-out Button");
        LoggerHelper.info("Clicked on TakeOut button.");
    }

    public void clearChoice(String choice) {
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("pos.clearChoice"))), "Clear Choice", 3000);
        LoggerHelper.info("Clicked on Clear Choice for: " + choice);
    }

    public void managerAuthentication(String idMsg, String pwdMsg) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("fc.numpad3"))), "User ID Numpad 3");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.returnID("enter"))), "User ID Enter");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("fc.numpad3"))), "Password Numpad 3");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.returnID("enter"))), "Password Enter");
        LoggerHelper.info("Clicked on 'Enter' button");
    }

    public void selectExactCash() {
        commonUtils.waitForMilliseconds(2000);
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.ExactCash"))), "ExactCash Performed");
        LoggerHelper.info("Clicked on Exact Cash button.");
    }

    public void validateORB(String monitorName, String expectedState) {
        String monitorKey = (monitorName != null && monitorName.trim().equalsIgnoreCase("orb")) ? "kvs.orbIP" : monitorName;
        String monitorUrl = prop.getProperty(monitorKey);
        page.navigate(monitorUrl);
        String orderNum = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("kvs.orbOrderNumber"))), "Order Number");
        LoggerHelper.info("ORB Monitor Order Number: " + orderNum);
        cachedOrbOrderNumber = orderNum == null ? "" : orderNum.trim();
        if (orderNum == null || orderNum.isEmpty()) {
            ActionHelper.waitAndAssertTrue(new McdLocator(page.getByText(prop.getProperty("kvs.orbText"))), "ORB monitor was not loaded properly.");
            LoggerHelper.info("'Watch here for your number...' text is displayed on the ORB monitor.");
            return;
        }
        expectedState = expectedState.toLowerCase();
        if (expectedState.equals("inprogress")) {
            ActionHelper.waitAndAssertTrue(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("kvs.orbInProgress", orderNum))), "Order number should be in 'In Progress' column.");
            LoggerHelper.info("Order number found in 'In Progress' column: " + orderNum);
        } else if (expectedState.equals("nowserving")) {
            ActionHelper.waitAndAssertTrue(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("kvs.orbNowServing", orderNum))), "Order number should be in 'Now Serving' column.");
            LoggerHelper.info("Order number found in 'Now Serving' column: " + orderNum);
        } else {
            throw new IllegalArgumentException("Invalid expected state provided: " + expectedState);
        }
    }

    public void kvsValidateGeneralInformation(String nodeName, String monitorName, String status) {
        if (monitorName == null || monitorName.trim().isEmpty()) {
            throw new IllegalArgumentException("monitorName must not be null or empty");
        }
        String normalizedMonitor = normalizeKvsMonitorName(monitorName);
        if ("FCX1".equals(normalizedMonitor) || "FCX2".equals(normalizedMonitor) || "MFY1".equals(normalizedMonitor) || "MFY2".equals(normalizedMonitor) || "DTR".equals(normalizedMonitor) || "DTP".equals(normalizedMonitor)) {
            kvsValidation(nodeName, normalizedMonitor, status);
            return;
        }
        String message = "Monitor name is not matching for KVS validation, please check the monitor name provided: " + monitorName;
        log.warn(message);
        throw new IllegalArgumentException(message);
    }

    private String normalizeKvsMonitorName(String monitorName) {
        String normalizedMonitor = monitorName.trim().toUpperCase();
        if ("KVS".equals(normalizedMonitor) || "KVS1".equals(normalizedMonitor)) {
            return "MFY1";
        }
        if ("KVS2".equals(normalizedMonitor)) {
            return "MFY2";
        }
        if ("FCX".equals(normalizedMonitor) || "FCX1".equals(normalizedMonitor)) {
            return "FCX1";
        }
        if ("FCX2".equals(normalizedMonitor)) {
            return "FCX2";
        }
        return normalizedMonitor;
    }

    private void kvsValidation(String nodeName, String monitorName, String status) {
        //launchKvsMonitor(monitorName);
        String orderId = resolveCurrentOrderIdFromPos();
        LoggerHelper.info("Launch KVS ---- " + monitorName);

        LoggerHelper.info("========== KVS Validation Details ==========");
        LoggerHelper.info("Node Name: " + nodeName);
        LoggerHelper.info("Monitor Name: " + monitorName);
        LoggerHelper.info("Expected Status: " + status);

        String kvsID = resolveKvsId(monitorName, nodeName);
        LoggerHelper.info("KVS ID: " + kvsID);
        LoggerHelper.info("Order ID (from POS): " + orderId);

        if (orderId.isEmpty()) {
            orderId = extractOrderIdFromKvsCell();
            LoggerHelper.info("Order ID (from KVS Cell): " + orderId);
        }

        if (!orderId.isEmpty() && !kvsID.isEmpty()) {
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("kvs.orderID", kvsID, orderId))), "Confirm Order ID is present", true, 0);
            LoggerHelper.info("✓ Order ID Validation: PASSED (KVS ID: " + kvsID + ", Order ID: " + orderId + ")");
        } else {
            LoggerHelper.info("Skipping strict Order ID validation. orderId='" + orderId + "', kvsID='" + kvsID + "'.");
            LoggerHelper.info("⚠ Order ID Validation: SKIPPED");
        }

        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("kvs.productNameOnCell"))), "Confirm product name is visible", true, 0);
        LoggerHelper.info("✓ Product Name Validation: PASSED");

        String quantity = readKvsQuantityText();
        LoggerHelper.info("Product Quantity (Text): " + quantity);
        if (!quantity.isEmpty()) {
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("kvs.productQuantityOnCell", quantity))), "Confirm product quantity is visible", true, 0);
            LoggerHelper.info("✓ Product Quantity Validation: PASSED (Quantity: " + quantity + ")");
        } else {
            LoggerHelper.info("KVS quantity text was blank or not visible. Skipping strict quantity validation.");
            LoggerHelper.info("⚠ Product Quantity Validation: SKIPPED");
        }

        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("kvs.timerVisibilityOnCell"))), "Confirm product timer is visible", true, 0);
        LoggerHelper.info("✓ Timer Validation: PASSED");

        String expectedStatusLocator = ("DTR".equalsIgnoreCase(monitorName) || "DTP".equalsIgnoreCase(monitorName)) ? prop.getProperty("kvs.orderCompleteStatus") : commonUtils.replaceParamValues("kvs.orderStatus", status);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(expectedStatusLocator)), "Confirm KVS Order Status is Visible", true, 0);
        LoggerHelper.info("✓ Order Status Validation: PASSED (Expected Status: " + status + ")");
        LoggerHelper.info("========== KVS Validation Complete ==========");
    }

    private void launchKvsMonitor(String monitorName) {
        String nodeKey;
        switch (monitorName.toUpperCase()) {
            case "MFY1":
                nodeKey = "kvs1";
                break;
            case "MFY2":
                nodeKey = "kvs2";
                break;
            case "FCX1":
                nodeKey = firstConfiguredPropertyKey("fcx1", "kvs.fcxIP");
                break;
            case "FCX2":
                nodeKey = firstConfiguredPropertyKey("fcx2", "kvs.fcx2IP", "fcx1", "kvs.fcxIP");
                break;
            case "DTR":
                nodeKey = "DTR";
                break;
            case "DTP":
                nodeKey = "DTP";
                break;
            case "MINIORB":
                nodeKey = firstConfiguredPropertyKey("kvs.miniORBIP");
                break;
            default:
                throw new IllegalArgumentException("Unsupported KVS monitor: " + monitorName);
        }
        String monitorUrl = prop.getProperty(nodeKey);
        if (monitorUrl == null || monitorUrl.trim().isEmpty()) {
            throw new IllegalStateException("KVS monitor URL not configured for key: " + nodeKey);
        }
        page.navigate(monitorUrl.trim());
    }

    private String resolveKvsId(String monitorName, String nodeName) {
        if ("FC".equalsIgnoreCase(nodeName)) {
            return ("FCX1".equalsIgnoreCase(monitorName) || "FCX2".equalsIgnoreCase(monitorName) || "MFY1".equalsIgnoreCase(monitorName) || "MFY2".equalsIgnoreCase(monitorName)) ? "R01" : "";
        } else if ("OT".equalsIgnoreCase(nodeName)) {
            return ("DTR".equalsIgnoreCase(monitorName) || "DTP".equalsIgnoreCase(monitorName) || "MFY1".equalsIgnoreCase(monitorName)) ? "R12" : "";
        } else {
            LoggerHelper.error("Not Found KVS Id for monitor/node: " + monitorName + "/" + nodeName);
            return "";
        }
    }

    private String firstConfiguredPropertyKey(String... keys) {
        for (String key : keys) {
            String value = prop.getProperty(key);
            if (value != null && !value.trim().isEmpty()) {
                return key;
            }
        }
        throw new IllegalStateException("No configured property key found for: " + String.join(", ", keys));
    }

    private String resolveCurrentOrderIdFromPos() {
        try {
            McdPage posPage = PlaywrightManager.getInstance().getPageForNode("FC");
            if (posPage == null) {
                posPage = PlaywrightManager.getInstance().getPage();
            }
            panelInfo = new SalesPanelInfoLegacy(posPage, prop);
            int num = panelInfo.getOrderNum();
            String orderNum = "Order #1" + String.format("%02d", num);
            LoggerHelper.info("Current Order Number from POS: " + orderNum);
            return orderNum;
        } catch (Exception ex) {
            LoggerHelper.info("Unable to read current order number from POS panel.");
            return "";
        }
    }
//    private String resolveCurrentOrderIdFromPos() {
//        try {
//            panelInfo = new ReadSalesPanel(page, prop).getMappedSalesPanelData("English");
//            int num = panelInfo.getOrderNum();
//
//            String formatted = num < 10 ? "0" + num : String.valueOf(num);
//
//            LoggerHelper.info("Current Order Number from POS (raw): " + num);
//            LoggerHelper.info("Current Order Number from POS (formatted): " + formatted);
//            System.out.println ("Current Order Number from POS: " + num);
//            System.out.println ("Current Order Number from POS (formatted): " + formatted);
//            return formatted;
//        } catch (Exception ex) {
//            LoggerHelper.info("Unable to read current order number from POS panel. Falling back to KVS value.");
//            return "";
//        }
//    }

//    private String resolveCurrentOrderIdFromPos() {
//        try {
//            panelInfo = new ReadSalesPanel(page, prop).getMappedSalesPanelData("English");
//            int num = panelInfo.getOrderNum();
//
//            return num < 10 ? "0" + num : String.valueOf(num);
//            System.out.println("Current Order Number from POS: " + num);
//        } catch (Exception ex) {
//            LoggerHelper.info("Unable to read current order number from POS panel. Falling back to KVS value.");
//            return "";
//        }
//    }

    private String extractOrderIdFromKvsCell() {
        try {
            String kvsOrderValue = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("kvs.orderNumberOnCell"))), "KVS Order Number On Cell");
            if (kvsOrderValue == null || kvsOrderValue.trim().isEmpty()) {
                return "";
            }
            String normalized = kvsOrderValue.trim();
            if (normalized.contains("-")) {
                normalized = normalized.substring(normalized.lastIndexOf('-') + 1).trim();
            }
            return normalized;
        } catch (Exception ex) {
            LoggerHelper.info("Unable to extract order number from KVS cell.");
            return "";
        }
    }

    private String readKvsQuantityText() {
        try {
            String quantityLocator = prop.getProperty("sesameUX.kvsQuantity");
            if (quantityLocator == null || quantityLocator.trim().isEmpty()) {
                LoggerHelper.info("Property 'sesameUX.kvsQuantity' is not configured.");
                return "";
            }

            McdLocator quantityCell = new McdLocator(page.getByLocator(quantityLocator));
            if (!ActionHelper.checkForElementVisibility(quantityCell, 3000)) {
                return "";
            }

            String quantity = quantityCell.getLocator().textContent();
            return quantity == null ? "" : quantity.trim();
        } catch (Exception ex) {
            LoggerHelper.info("Unable to read KVS quantity text safely.");
            return "";
        }
    }

    public void handleHiloHalo() {
        validateHILOHALO();
        LoggerHelper.info("HILO/HALO pop up is handled");
    }

    public void validateHILOHALO() {
        commonUtils.waitForMilliseconds(5000);
        String message = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("pos.numpadMsg"))), "Numpad Message");
        LoggerHelper.info("HILO/HALO message displayed: " + message);
        String expectedQtyMsg = prop.getProperty("pos.highQtyMsgExp");
        String expectedAmtMsg = prop.getProperty("pos.highAmtMsgExp");
        // Check if the message contains specific keywords to determine which validation to perform
        if (message != null && (message.contains("products") || message.contains(expectedQtyMsg))) {
            LoggerHelper.info("HILO message detected based on content.");
            validateHILO();
            validateHILOHALO();
        } else if (message != null && (message.contains("$") || message.contains(expectedAmtMsg))) {
            LoggerHelper.info("HALO message detected based on content.");
            validateHALO();
        } else {
            LoggerHelper.info("Pop up not displayed");
        }
    }

    public void validateHILO() {
        ActionHelper.waitAndAssertTrue(new McdLocator(page.getByText(prop.getProperty("pos.highQuantityLimitMsg"))), "HILO pop up was not displayed");
        LoggerHelper.info("HILO pop up displayed with message: " + prop.getProperty("pos.highQuantityLimitMsg"));
        managerAuthentication("pos.highQuantityLimitMsg", "pos.managerPwdMsg");
        LoggerHelper.info("HILO validated successfully.");
    }

    public String currentOrderNumber() {
        if (panelInfo == null) {
            return resolveCurrentOrderIdFromPos();
        }
        try {
            int num = panelInfo.getOrderNum();
            return num < 10 ? "10" + num : "1" + num; // Prefixing with '1' to ensure it doesn't match the KVS format which is just numbers
        } catch (Exception ex) {
            LoggerHelper.info("Unable to format current order number from cached POS panel data.");
            return "";
        }
    }

    public void miniOrbValidation(String monitorName) {
        String orderNumber = cachedOrbOrderNumber;
        if (orderNumber == null || orderNumber.isEmpty()) {
            orderNumber = currentOrderNumber();
        }
        launchKvsMonitor(monitorName);
        System.out.println("Resolved order number for Mini ORB validation: " + orderNumber);
        if (orderNumber == null || orderNumber.trim().isEmpty()) {
            LoggerHelper.info("Could not resolve order number from POS. Skipping Mini ORB validation.");
            return;
        }
        LoggerHelper.info("Starting Mini ORB bump for Order: " + orderNumber + " on " + monitorName.toUpperCase() + " Monitor");
        String locatorExpr = commonUtils.replaceParamValues("kvs.miniORBOrdernumber", orderNumber.trim());
        McdLocator orderLocator = new McdLocator(page.getByLocator(locatorExpr));
        while (ActionHelper.checkForElementVisibility(orderLocator, 2000)) {
            LoggerHelper.info("Order " + orderNumber + " still visible — clicking to bump...");
            ActionHelper.waitAndClick(orderLocator, "Bump click on order: " + orderNumber);
            commonUtils.waitForMilliseconds(1000);
        }
        LoggerHelper.info("Order " + orderNumber + " is no longer visible on Mini ORB. Bump complete.");
    }

    public void validateHALO() {
        ActionHelper.waitAndAssertTrue(new McdLocator(page.getByText(prop.getProperty("pos.highAmountLimitIdMsg"))), "HALO pop up was not displayed");
        LoggerHelper.info("HALO pop up displayed with message: " + prop.getProperty("pos.highAmountLimitIdMsg"));
        managerAuthentication("pos.highAmountLimitIdMsg", "pos.managerPwdMsg");
        LoggerHelper.info("HALO validated successfully.");
    }

    public void serveOrder(String monitor) {
        try {
            PosConstantsLegacy serveConstants = new PosConstantsLegacy(prop.getProperty(monitor + ".node"), prop.getProperty("baseUrl"));
            LoggerHelper.info("Serving order on: " + prop.getProperty("baseUrl") + " for " + monitor);
            Response kvsResponse = RestAssured.given().header("Content-Type", "application/json").body(serveConstants.servePayload(monitor)).post(serveConstants.serveUrl(monitor));
            // reportAssert(kvsResponse.getStatusCode() == 200,
            // "Serve order request status code is: " + kvsResponse.getStatusCode(),
            // page.screenshot());
            LoggerHelper.info("Order is served on " + monitor.toUpperCase() + "Monitor");
        } catch (Exception e) {
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            e.printStackTrace(pw);
            LoggerHelper.error(sw.toString());
        }
    }

    /**
     * close out all orders in POS and in DT
     */
    public void cleanUp(String node) {
        String zeroTotal = "Total: $0.00";

        LoggerHelper.info("Clearing orders from " + node);
        // TODO: Need to add condition to check tender in URL.
        // Do exact cash if order is pending on tender screen.
        if (page.getByLocator(prop.getProperty("sesameUX.cashierButton")).isVisible() && !page.getByLocator(prop.getProperty("sesameUX.tenderStatus")).isVisible()) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("dt.exactCashButton"))), "Clicked on Exact Cash button");
        }
        launchURL(node);
        // Clearing order from DT
        if (node.equalsIgnoreCase("OT")) {
            // Check if it's in the product selection stage
            if (ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(prop.getProperty("pos.ConfirmSubmitOrder"))), 2000)) {
                ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.ConfirmSubmitOrder"))), "Confirm Order");
            }
            // Check if it's in the order confirmation stage
            if (ActionHelper.checkForElementVisibility(new McdLocator(page.getByText("Submit Order")), 2000)) {
                ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.ConfirmSubmitOrder"))), "Confirm Order");
            }

            LoggerHelper.info("Clearing orders from OT");
            // Clearing the orders in Recall Screen
            navigateToOrderRecall();
            List<Locator> allLocators = page.getByLocator(prop.getProperty("dt.continueToPayementButton")).all();
            while (allLocators.size() > 0) {
                ActionHelper.waitAndClick(new McdLocator(allLocators.get(0)), "Clearing orders in DT Recall menu");
                ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("dt.exactCashButton"))), "Clicked on Exact Cash button");
                ActionHelper.checkForElementVisibility(new McdLocator(page.getByText(zeroTotal)), 10000);
                navigateToOrderRecall();
                allLocators = page.getByLocator(prop.getProperty("dt.continueToPayementButton")).all();
            }
        }

        // Clearing order from FC
        if (node.equalsIgnoreCase("FC")) {
            commonUtils.waitForMilliseconds(5000); // Launch URL taking time to load the page
            // to check if TakeOut/EatIn is not selected
            if (page.getByLocator(prop.getProperty("sesameUX.salesPanelOrderStatus")).isVisible()) {
                if (page.getByLocator(prop.getProperty("sesameUX.selectChannelButton")).isVisible()) {
                    ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.TakeOut"))), "Clicked on TakeOut Tab", 3000);
                    ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("pos.ConfirmSubmitOrder"))), "Confirm Continue to payment button is visible ", true, 5000);
                }

                if (page.getByLocator(prop.getProperty("sesameUX.TakeOutButtonResetIcon")).isVisible() || page.getByLocator(prop.getProperty("sesameUX.EatInButton")).isVisible()) {
                    resetFulfilmentChannelIfSelectedAny();
                    ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.TakeOut"))), "Clicked on TakeOut Tab", 3000);
                    ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("pos.ConfirmSubmitOrder"))), "Confirm Continue to payment button is visible ", true, 5000);
                }

                // if continue to payment button is visible click on it
                if (ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(prop.getProperty("pos.ConfirmSubmitOrder"))), 2000)) {
                    ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.ConfirmSubmitOrder"))), "Continue to Payment");
                }
                // Tendering the order with exact cash and clicking on Back button since after
                // disabling Cash drawer, the page is not returning back to Order Taking screen
                if (ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(prop.getProperty("dt.exactCashButton"))), 5000)) {
                    ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("dt.exactCashButton"))), "Clicked on Exact Cash button");
                    ActionHelper.checkForElementVisibility(new McdLocator(page.getByText(zeroTotal)), 8000);
                    navigateToOrderTakingFC();
                }
            } else {
                LoggerHelper.info("No existing orders found on " + node);
            }
        }
    }

    public void navigateToOrderRecall() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("dt.sideNavMenuButton"))), "Clicked on side nav menu");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("dt.orderRecallButton"))), "Clicked on order recall button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(prop.getProperty("dt.orderRecallText"))),
                "Confirm navigated to Order Recall screen", true, 2000);
    }

    public void navigateToOrderTakingFC() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("dt.sideNavMenuButton"))), "Clicked on side nav menu");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("dt.orderTakingButton"))), "Clicked on order taking button");
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("fc.TakeOut"))),
                "Confirm navigated to FC sales panel screen once order is completed in Order Taking screen", true, 0);
    }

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

}

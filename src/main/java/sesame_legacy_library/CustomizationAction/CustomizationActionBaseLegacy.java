package sesame_legacy_library.CustomizationAction;

import actions.McdLocator;
import actions.McdPage;
import helperMethods.ActionHelper;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import helperMethods.interfaces.ICustomizationAction;
import org.testng.log4testng.Logger;

import java.util.Properties;

public class CustomizationActionBaseLegacy implements ICustomizationAction {

    private static final Logger LOGGER = Logger.getLogger(CustomizationActionBaseLegacy.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;

    public CustomizationActionBaseLegacy(Properties prop, String market) {
        LOGGER.info("Initializing CustomizationActionBaseLegacy");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPageForNode(PlaywrightManager.getInstance().getActivePosNode());
        this.commonUtils = new CommonUtils(prop);
    }

    public void validateAddButtonRemainsSelected() {
        LoggerHelper.info("Validating Add button remains selected");
        // Check if Add button is still in selected state
        boolean isAddButtonSelected = ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.addButtonSelected"))),
                0);

        if (isAddButtonSelected) {
            LoggerHelper.info("✓ Add button remains selected - validation passed");
        } else {
            LoggerHelper.error("✗ Add button is not selected - cursor may have shifted to No button");
        }
    }
}


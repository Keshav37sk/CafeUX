package sesame_legacy_library.MobileOrderAction;

import actions.McdPage;
import helperMethods.CommonUtils;
import helperMethods.PlaywrightManager;
import helperMethods.interfaces.IMobileOrderAction;
import org.testng.log4testng.Logger;

import java.util.Properties;

public class MobileOrderActionBaseLegacy implements IMobileOrderAction {

    private static final Logger LOGGER = Logger.getLogger(MobileOrderActionBaseLegacy.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;

    public MobileOrderActionBaseLegacy(Properties prop, String market) {
        LOGGER.info("Initializing MobileOrderActionBaseLegacy");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPageForNode(PlaywrightManager.getInstance().getActivePosNode());
        this.commonUtils = new CommonUtils(prop);
    }
}

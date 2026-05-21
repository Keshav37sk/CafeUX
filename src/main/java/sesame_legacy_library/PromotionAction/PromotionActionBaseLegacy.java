package sesame_legacy_library.PromotionAction;

import actions.McdPage;
import helperMethods.CommonUtils;
import helperMethods.PlaywrightManager;
import helperMethods.interfaces.IPromotionAction;
import org.testng.log4testng.Logger;

import java.util.Properties;

public class PromotionActionBaseLegacy implements IPromotionAction {

    private static final Logger LOGGER = Logger.getLogger(PromotionActionBaseLegacy.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;

    public PromotionActionBaseLegacy(Properties prop, String market) {
        LOGGER.info("Initializing PromotionActionBaseLegacy");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPageForNode(PlaywrightManager.getInstance().getActivePosNode());
        this.commonUtils = new CommonUtils(prop);
    }
}


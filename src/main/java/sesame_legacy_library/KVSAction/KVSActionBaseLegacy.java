package sesame_legacy_library.KVSAction;

import actions.McdPage;
import helperMethods.CommonUtils;
import helperMethods.PlaywrightManager;
import helperMethods.interfaces.IKVSAction;
import org.testng.log4testng.Logger;

import java.util.Properties;

public class KVSActionBaseLegacy implements IKVSAction {

    private static final Logger LOGGER = Logger.getLogger(KVSActionBaseLegacy.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;

    public KVSActionBaseLegacy(Properties prop, String market) {
        LOGGER.info("Initializing KVSActionBaseLegacy");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPage();
        this.commonUtils = new CommonUtils(prop);
    }

    @Override
    public int getCurrentOrderNumber() {
        return 0;
    }
}


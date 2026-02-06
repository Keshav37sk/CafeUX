package posOperations;

import actions.McdPage;
import com.microsoft.playwright.Locator;
import helperMethods.LoggerHelper;

import java.util.List;
import java.util.Properties;

public class ReadRecallOrderPage {
    McdPage page;
    Properties prop;

    public ReadRecallOrderPage(McdPage pageObj,  Properties prop) {
        this.prop = prop;
        page = pageObj;
    }

    /**
     * Extracts bag panel data using allInnerTexts()
     * Returns a RecallOrderInfo object with products, tax, and total.
     */
    public RecallOrderInfo getRecallOrderInfo() {
        Locator bagContent = page.getByLocator( prop.getProperty("sesameUX.recallOrderInfo"));
        List<String> allTexts = bagContent.allInnerTexts();

        if (allTexts == null || allTexts.isEmpty()) {
            LoggerHelper.info("[DEBUG] Bag content is empty. No items found in recall order screen.");
            return new RecallOrderInfo("");
        }
        String recallOrderInfo = allTexts.get(0).trim();
        LoggerHelper.info("Recall Order screen Data:  " + recallOrderInfo);
        return new RecallOrderInfo(recallOrderInfo);
    }
}


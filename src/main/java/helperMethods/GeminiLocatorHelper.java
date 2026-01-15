package helperMethods;

import actions.McdLocator;
import actions.McdPage;
import element.webLocatorHandler;
import mcd.ai.engine.GeminiCaller;

import java.util.logging.Logger;

/**
 * A utility class for handling AI locator generation and fallback mechanisms.
 * This class provides methods to generate locators using AI and handle cases where the original locator fails.
 */
public class GeminiLocatorHelper {

    private static final Logger LOGGER = Logger.getLogger(GeminiLocatorHelper.class.getName());

    static McdPage page = PlaywrightManager.getInstance().getPage();

    /**
     * Attempts to generate a locator using AI based on the provided description and original locator.
     * If the AI-generated locator is invalid, it falls back to a predefined locator.
     * @param description     A description of the UI element to locate.
     * @param originalLocator The original locator that failed, can be null.
     * @param errorMessage    An error message to log if the fallback is used.
     * @return A valid McdLocator object for the UI element.
     */

    public static McdLocator getGeminiLocator(String description, McdLocator originalLocator, String errorMessage) {

        LOGGER.info("Attempting fallback locator for: " + description);
        String htmlSource = page.content();
        McdLocator generatedLocator = webLocatorHandler.getAIGeneratedLocator(page, htmlSource, description, "web", originalLocator, errorMessage);
        LOGGER.info("Gemini Generated locator: " + generatedLocator);
        return generatedLocator;
    }



}

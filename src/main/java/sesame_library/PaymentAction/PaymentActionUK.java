package sesame_library.PaymentAction;

import helperMethods.LoggerHelper;
import org.testng.log4testng.Logger;

import java.util.Properties;


/**
 * UK-specific implementation of {@link PaymentActionBase}.
 * Extends the base functionality and can override methods for UK market-specific behavior.
 */
public class PaymentActionUK extends PaymentActionBase {
    private static final Logger LOGGER = Logger.getLogger(PaymentActionUK.class);

    /**
     * Constructs a new {@code PaymentActionUK} instance.
     * @param prop the {@link Properties} object containing configuration and locators
     */
    public PaymentActionUK(Properties prop, String market) {
        super(prop, market);
        LOGGER.info("Initializing UK Payment Actions");

    }
}

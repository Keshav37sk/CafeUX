package sesame_library.PaymentPageAction;

import java.util.Properties;

/**
 * UK-specific implementation of {@link PaymentActionBase}.
 * Extends the base functionality and can override methods for UK market-specific behavior.
 */
public class PaymentActionUK extends PaymentActionBase {
    /**
     * Constructs a new {@code PaymentActionUK} instance.
     * @param prop the {@link Properties} object containing configuration and locators
     */
    public PaymentActionUK(Properties prop) {
        super(prop);
    }

    // Example override for UK-specific payment logic.
    // @Override
    // public void selectProduct(String productName) {
    //     super.selectProduct(productName);
    // }
}

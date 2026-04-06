package sesame_library.PaymentPageAction;

import java.util.Properties;

/**
 * US-specific implementation of {@link PaymentActionBase}.
 * Extends the base functionality and can override methods for US market-specific behavior.
 */
public class PaymentActionUS extends PaymentActionBase {
    /**
     * Constructs a new {@code PaymentActionUS} instance.
     * @param prop the {@link Properties} object containing configuration and locators
     */
    public PaymentActionUS(Properties prop) {
        super(prop);
    }

    // Example override for US-specific payment logic
    // @Override
    // public void selectProduct(String productName) {
    //     super.selectProduct(productName);
    // }
}

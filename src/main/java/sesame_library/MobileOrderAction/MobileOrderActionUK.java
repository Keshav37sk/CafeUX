package sesame_library.MobileOrderAction;

import org.testng.log4testng.Logger;

import java.util.Properties;

public class MobileOrderActionUK extends MobileOrderActionBase {
    /**
     * UK-specific implementation of {@link MobileOrderActionBase}.
     * Extends the base functionality and can override methods for UK market-specific navigation behavior.
     */
        private static final Logger LOGGER = Logger.getLogger(sesame_library.MobileOrderAction.MobileOrderActionUK.class);

        /**
         * Constructs a new {@code MobileOrderActionUK} instance.
         * @param prop the {@link Properties} object containing configuration and locators
         */
        public MobileOrderActionUK(Properties prop) {
            super(prop);
            LOGGER.info("Initializing UK MobileOrder Actions");
        }
    }


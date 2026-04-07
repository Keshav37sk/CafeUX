package helperMethods;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

import java.util.List;
import java.util.function.Supplier;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.WaitForSelectorState;

import actions.McdLocator;
import config.ExecutionParameters;
import lombok.Getter;

/**
 * Utility class providing common Playwright actions with retry and logging
 * support. Supports click, fill, text retrieval, and assertion operations on
 * McdLocator elements. Implements singleton pattern for shared configuration.
 */
public class ActionHelper {
	private static int elementTimeout = 5000;
	private static int defaultTimeout = 15000;
	private static int retryTimeout = 10000;
	private static int maxRetries = 2;
	@Getter
	private static final ActionHelper instance = new ActionHelper();

	/**
	 * Private constructor to enforce singleton pattern.
	 */
	private ActionHelper() {
		// Prevent instantiation
	}

	/**
	 * Gets the default timeout for actions.
	 * 
	 * @return default timeout in milliseconds
	 */
	public int getDefaultTimeout() {
		return defaultTimeout;
	}

	/**
	 * Sets the default timeout for actions.
	 * 
	 * @param defaultTimeout timeout in milliseconds
	 */
	public static void setDefaultTimeout(int defaultTimeout) {
		ActionHelper.defaultTimeout = defaultTimeout;
	}

	/**
	 * Gets the retry timeout for actions.
	 * 
	 * @return retry timeout in milliseconds
	 */
	public int getRetryTimeout() {
		return retryTimeout;
	}

	/**
	 * Sets the retry timeout for actions.
	 * 
	 * @param retryTimeout timeout in milliseconds
	 */
	public static void setRetryTimeout(int retryTimeout) {
		ActionHelper.retryTimeout = retryTimeout;
	}

	/**
	 * Gets the maximum number of retries for actions.
	 * 
	 * @return max retries
	 */
	public int getMaxRetries() {
		return maxRetries;
	}

	/**
	 * Sets the maximum number of retries for actions.
	 * 
	 * @param maxRetries number of retries
	 */
	public void setMaxRetries(int maxRetries) {
		ActionHelper.maxRetries = maxRetries;
	}

	// --- Action Methods ---

	/**
	 * Retrieves the text content from the given locator, with retries and logging.
	 * 
	 * @param locator     McdLocator to get text from
	 * @param description Description for logging
	 * @return Text content of the locator
	 */
	public static String getText(McdLocator locator, String description) {
		try {
			return retryAction(() -> {
				String text = locator.textContent();
				LoggerHelper.info("Text from " + description + ": " + text);
				return text;
			}, description);
		} catch (Exception e) {
			LoggerHelper.error("Primary locator failed for " + description + ": " + e.getMessage());
//			if (config.ExecutionParameters.geminiLocatorHandling) {
//				McdLocator geminiLocator = GeminiLocatorHelper.getGeminiLocator(description, locator, e.getMessage());
//				LoggerHelper.info("gemini locator is " + geminiLocator.isVisible());
//				String text = geminiLocator.textContent();
//				LoggerHelper.info("Clicked on (Gemini): " + description);
//				return text;
//			}
			return null;
		}
	}

	/**
	 * Waits for the locator to be visible and clicks it, with retries and logging.
	 * If the primary locator fails, it attempts to use an AI-generated fallback
	 * locator.
	 * 
	 * @param locator     McdLocator to click
	 * @param description Description for logging
	 */
	public static void waitAndClick(McdLocator locator, String description) {
		try {
			retryAction(() -> {
				locator.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(elementTimeout));
				locator.click();
				LoggerHelper.info("Clicked on: " + description);
				return null;
			}, description + " (Primary)");
		} catch (Exception e) {
			LoggerHelper.error("Primary locator failed for " + description + ": " + e.getMessage());

//			if (config.ExecutionParameters.geminiLocatorHandling) {
//				McdLocator geminiLocator = GeminiLocatorHelper.getGeminiLocator(description, locator, e.getMessage());
//				LoggerHelper.info("gemini locator is " + geminiLocator.isVisible());
//				geminiLocator.click();
//				LoggerHelper.info("Clicked on (Gemini): " + description);
//			}
		}
	}

	/**
	 * Waits for the locator to be visible and clicks it with a specified timeout,
	 * with retries and logging. If the primary locator fails, it attempts to use an
	 * AI-generated fallback locator.
	 * 
	 * @param locator     McdLocator to click
	 * @param description Description for logging
	 * @param timeoutMs   Timeout in milliseconds
	 */
	public static void waitAndClickOptionsTimeout(McdLocator locator, String description, int timeoutMs) {
		try {
			Locator.ClickOptions clickOptions = new Locator.ClickOptions().setTimeout(timeoutMs);
			locator.click(clickOptions);
			LoggerHelper.info("Clicked on: " + description + " with timeout: " + timeoutMs + "ms");
		} catch (Exception e) {
			LoggerHelper.error("Primary locator failed for " + description + ": " + e.getMessage());
//			if (ExecutionParameters.geminiLocatorHandling) {
//				McdLocator geminiLocator = GeminiLocatorHelper.getGeminiLocator(description, locator, e.getMessage());
//				LoggerHelper.info("gemini locator is " + geminiLocator.isVisible());
//				Locator.ClickOptions clickOptions = new Locator.ClickOptions().setTimeout(timeoutMs);
//				geminiLocator.click(clickOptions);
//				LoggerHelper.info("Clicked on (Gemini): " + description + " with timeout: " + timeoutMs + "ms");
//			}
		}
	}

	/**
	 * Waits for the locator to be visible and asserts it is visible, with retries
	 * and logging.
	 * 
	 * @param locator     McdLocator to check
	 * @param description Description for logging and assertion message
	 */
	@Deprecated
	public static void waitAndAssertTrue(McdLocator locator, String description) {
		checkLocatorNotNull(locator);
		Boolean isVisible = retryAction(() -> {
			waitForVisibleInternal(locator, retryTimeout);
			boolean visible = locator.isVisible();
			if (visible)
				LoggerHelper.info(description + " is visible. Proceeding...");
			return visible;
		}, description);
		assertTrue(Boolean.TRUE.equals(isVisible), description + " not visible after " + maxRetries + " attempts");
	}

	/**
	 * Waits for the locator to be visible and fills it with the given value, with
	 * retries and logging. If the primary locator fails, it attempts to use an
	 * AI-generated fallback locator.
	 * 
	 * @param locator     McdLocator to fill
	 * @param value       Value to fill
	 * @param description Description for logging
	 */
	public static void waitAndFill(McdLocator locator, String value, String description) {
		String fillValue = value.trim();
		try {
			retryAction(() -> {
				locator.fill(fillValue);
				LoggerHelper.info("Filled " + description + " with value: " + fillValue);
				return null;
			}, description + " (Gemini)");
		} catch (Exception e) {
			LoggerHelper.error("Primary locator failed for " + description + ": " + e.getMessage());
//			if (config.ExecutionParameters.geminiLocatorHandling) {
//				McdLocator geminiLocator = GeminiLocatorHelper.getGeminiLocator(description, locator, e.getMessage());
//				LoggerHelper.info("geminilocator is " + geminiLocator);
//
//				geminiLocator.fill(fillValue);
//				LoggerHelper.info("Filled (Gemini) " + description + " with value: " + fillValue);
//
//			}
		}
	}

	/**
	 * Waits for the locator to be visible, with retries and logging. Throws
	 * RuntimeException if not visible after retries.
	 * 
	 * @param locator     McdLocator to check
	 * @param description Description for logging and error message
	 * @param visibility  visibility of the element
	 * @param postWait specify amount time to wait after element is visible (in milli-sec)
	 * @return boolean true if state match
	 */
	public static void waitForSpecifiedVisibility(McdLocator locator, String description, boolean visibility, int postWait) {
		checkLocatorNotNull(locator);
		LoggerHelper.info(description);

		for (int i = 0; i <= maxRetries; i++) {
			try {
				if (visibility) {
					locator.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(defaultTimeout));
				} else {
					locator.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN).setTimeout(defaultTimeout));
				}
				Thread.sleep(postWait);
				return;
			} catch (Exception e) {
				if (i == maxRetries) {
					LoggerHelper.error("Failed to " + description);
					fail("Failed to " + description);
				} else {
					try {
						Thread.sleep(500);
						LoggerHelper.info("Retrying: " + description);
					} catch (InterruptedException e1) {
						e1.printStackTrace();
					}
				}
			}
		}
	}

	/**
	 * Waits for the locator to be visible and asserts its text equals the expected
	 * value, with retries and logging.
	 * 
	 * @param locator      McdLocator to check
	 * @param expectedText Expected text value
	 * @param description  Description for logging and assertion message
	 */
	public static void waitAndAssertEquals(McdLocator locator, String expectedText, String description) {
		checkLocatorNotNull(locator);
		String actualText = retryAction(() -> {
			waitForVisibleInternal(locator, defaultTimeout);
			String text = locator.textContent();
			LoggerHelper.info("Text from " + description + ": " + text);
			return text;
		}, description);
		/**
		 * Replaces all non-breaking space characters (\u00A0) with regular space
		 * characters (" "). In HTML, &nbsp; is rendered as a non-breaking space, which
		 * is not the same as a regular space. This ensures consistency.
		 */
		assertEquals(actualText.replace("\u00A0", " ").trim().replaceAll("\\s+", " "), expectedText, description + " - Text does not match");
	}

	/**
	 * Waits for the locator to be visible within the specified timeout.
	 * 
	 * @param locator McdLocator to wait for
	 * @param timeout Timeout in milliseconds
	 */
	public static void waitForVisibleInternal(McdLocator locator, int timeout) {
		locator.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(timeout));
	}

	/**
	 * Retries the given action up to maxRetries times, with logging and delay
	 * between attempts.
	 * 
	 * @param action      Supplier action to retry
	 * @param description Description for logging
	 * @param <T>         Return type
	 * @return Result of the action
	 */
	private static <T> T retryAction(Supplier<T> action, String description) {
		int attempt = 0;
		while (attempt < maxRetries) {
			try {
				return action.get();
			} catch (Exception e) {
				LoggerHelper.error("Attempt " + (attempt + 1) + " for '" + description + "' failed: " + e.getMessage());
				try {
					Thread.sleep(1000);
				} catch (InterruptedException ie) {
					Thread.currentThread().interrupt();
				}
			}
			attempt++;
		}
		throw new RuntimeException("Failed to perform action on '" + description + "' after " + maxRetries + " attempts");
	}

	/**
	 * Checks that the locator is not null.
	 * 
	 * @param locator McdLocator to check
	 */
	private static void checkLocatorNotNull(McdLocator locator) {
		if (locator == null) {
			throw new IllegalArgumentException("Locator must not be null.");
		}
	}

	/**
	 * Checks if the element represented by the locator is visible. Logs the
	 * visibility status and returns true if visible, false otherwise.
	 * 
	 * @param locator McdLocator to check visibility
	 * @return true if the element is visible, false otherwise
	 */
	public static boolean checkForElementVisibility(Locator locator) {
		try {
			locator.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
			boolean visible = locator.isVisible();
			return visible;
		} catch (Exception e) {
			return false;
		}
	}

	public static boolean checkForElementVisibility(McdLocator locator, int timeout) {
		try {
			locator.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(timeout));
			return locator.isVisible();
		} catch (Exception e) {
			return false;
		}
	}


    /**
     * Logs a message based on the result of a boolean.
     * If {@code isMatch} is true, the method logs the provided message as an info log.
     * If false, it logs an error message prefixed with "Failed to ".
     *
     * @param isMatch indicates whether the assertion passed or failed
     * @param message the message to log for success or append after "Failed to " for errors
     */
    public static void booleanAssertEquals(boolean isMatch, String message) {
        if(isMatch) {
            LoggerHelper.info(message);
        } else {
            LoggerHelper.error("Failed to " + message);
            fail("Failed to " + message);
        }
    }

    /**
     * Retrieves all matching elements for a given locator.
     * This is a reusable method to get a list of all Locator elements that match the given selector.
     *
     * @param mcdLocator  McdLocator to get all elements from
     * @param description Description for logging
     * @return List of Locator elements
     */
    public static List<Locator> getAllElements(McdLocator mcdLocator, String description) {
        checkLocatorNotNull(mcdLocator);
        try {
            List<Locator> elements = mcdLocator.getLocator().all();
            LoggerHelper.info("Retrieved " + elements.size() + " elements for: " + description);
            return elements;
        } catch (Exception e) {
            LoggerHelper.error("Failed to retrieve elements for " + description + ": " + e.getMessage());
            //TODO use fail("Failed to " + description);
            throw new RuntimeException("Failed to get all elements for: " + description, e);
        }
    }

    /**
     * Finds and returns the text of the selected element from a list of elements.
     * Checks for the specified attribute (e.g., "aria-selected") to be "true".
     *
     * @param elements        List of Locator elements to search through
     * @param attributeName   Name of the attribute to check (e.g., "aria-selected")
     * @param description     Description for logging
     * @return Text content of the selected element, or null if no element is selected
     */
    public static String getSelectedElementText(List<Locator> elements, String attributeName, String description) {
        try {
            for (Locator element : elements) {
                String attributeValue = element.getAttribute(attributeName);
                if ("true".equalsIgnoreCase(attributeValue)) {
                    String selectedText = element.textContent().trim();
                    LoggerHelper.info("Found selected element for " + description + ": " + selectedText);
                    return selectedText;
                }
            }
            LoggerHelper.info("No selected element found for: " + description);
            return null;
        } catch (Exception e) {
            LoggerHelper.error("Failed to get selected element for " + description + ": " + e.getMessage());
            return null;
        }
    }

    /**
     * Validates if the element is present (visible) within the specified duration, retrying rigorously.
     * @param locator McdLocator to check
     * @param description Description for logging
     * @param timeoutMs Maximum time to wait in milliseconds
     * @return true if element is found visible within timeout, false otherwise
     */
    public static boolean validateContinuouslyIfElementPresent(McdLocator locator, String description, int timeoutMs) {
        checkLocatorNotNull(locator);
        int startTime = 0;
        LoggerHelper.info(description);

        while(startTime < timeoutMs) {
            try {
                if (locator.isVisible()) {
                    LoggerHelper.info("Element found: " + description);
                    return true;
                }
            } catch (Exception e) {
                LoggerHelper.error( "Failed to validate: " + description + " exception occurred:" + e.getMessage());
            }
            try {
                int sleepDuration = 20;
                Thread.sleep(sleepDuration); // Short interval to allow UI/browser update and avoid high CPU
                startTime += sleepDuration;
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        LoggerHelper.error("Failed to validate: " + description);
        return false;
    }

	public static void waitAndAssertInputValueEquals(McdLocator locator, String expectedValue, String description) {
		checkLocatorNotNull(locator);
		String actualValue = retryAction(() -> {
			waitForVisibleInternal(locator, defaultTimeout);
			String value = locator.getLocator().inputValue();
			return value == null ? "" : value.trim();
		}, description);

		String expected = expectedValue == null ? "" : expectedValue.trim();
		assertEquals(actualValue, expected, description + " - Input value does not match");
		LoggerHelper.info(description + " | expected: '" + expected + "', actual: '" + actualValue + "'");
	}
}
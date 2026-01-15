package sesame_library;

import com.microsoft.playwright.*;
import com.microsoft.playwright.Page.WaitForSelectorOptions;
import org.testng.Assert;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Properties;

/**
 * Standard lib that can be extended later for other markets
 */
public class PlaywrightLib {

    private static String FILE_PATH = "src/main/resources/configProperties/canada.properties";

    public Page page;
    public int timeOut = 30;
    Playwright playwright = Playwright.create();
    BrowserType btype = playwright.chromium();
    Browser browser = btype.launch(new BrowserType.LaunchOptions().setHeadless(false).setChannel("chromium").setSlowMo(1000));
    Properties prop = new Properties();
    /**
     * Constructor to initialize PlaywrightLib with a specified timeout.
     * Loads properties from the default file path.
     *
     * @param timeOut the timeout value in seconds
     */
    public PlaywrightLib(int timeOut) {
        this.timeOut = timeOut;
        try {
            prop.load(new FileInputStream((FILE_PATH)));
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    /**
     * Default constructor to initialize PlaywrightLib with a default timeout of 30 seconds.
     * Loads properties from the default file path.
     */
    public PlaywrightLib() {
        this.timeOut = 30;
        try {
            prop.load(new FileInputStream((FILE_PATH)));
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public int getTimeout() {
        return this.timeOut;
    }

    public int setTimeout(int timeout) {
        this.timeOut = timeout;
        return this.timeOut;
    }

    /**
     * Ability to launch different browser type
     *
     * @param env
     */
    public void setBrowserType(browserenv env) {
        if (browserenv.Firefox == env) {
            btype = playwright.firefox();
            browser = btype.launch();
        } else if (browserenv.Chrome == env) {
            btype = playwright.chromium();
            browser = btype.launch();
        } else if (browserenv.IE == env) {
            // TODO add IE support
        } else {
            btype = playwright.chromium();
            browser = btype.launch();
        }
    }

    /**
     * Opens a browser and goto the specified URL
     *
     * @param url
     */
    public void
    openURL(String url) {
        page = browser.newPage();
        page.navigate(url);
    }

    public Page getPage() {
        return this.page;
    }

    public void navigateURL(String url) {
        page.navigate(url);
    }

    /**
     * Takes in a selector and clicks on it
     *
     * @param selector
     */
    public void clickButton(String selector) {
        if (selector.contains("id")) {
            page.click(selector);
        } else if (selector.contains("text")) {
            page.getByText(selector.substring(selector.indexOf("=") + 1)).click();
        }
    }

    public void clickFirstButton(String selector) {
        if (selector.contains("id")) {
            page.click(selector);
        } else if (selector.contains("text")) {
            page.getByText(selector.substring(selector.indexOf("=") + 1)).first().click();
        }
    }

    public void clickButton(String selector, int timeout) {
        page.waitForSelector(selector, new WaitForSelectorOptions().setTimeout(timeout));
        if (selector.contains("id")) {
            page.click(selector);
        } else if (selector.contains("text")) {
            page.getByText(selector.substring(selector.indexOf("=") + 1)).click();
        } else if (selector.contains("xpath")) {
            page.click(selector);
        }
    }

    public void fill(String locatorKey, String value) {
        try {
            page.locator(locatorKey).fill(value);
        } catch (Throwable t) {
            Assert.fail(t.getMessage());
        }
    }

    /**
     * Reloads the page
     */
    public void refreshPage() {
        page.reload();
    }

    /**
     * Send key stroke to the selector
     *
     * @param key
     */
    public void sendKey(String selector, String key) {
        if (key.equalsIgnoreCase("enter")) {
            page.press(selector, "Enter");
        } else if (key.equalsIgnoreCase("Digit0")) {
            page.press(selector, "Digit0");
        } else if (key.equalsIgnoreCase("Digit1")) {
            page.press(selector, "Digit1");
        } else if (key.equalsIgnoreCase("Digit2")) {
            page.press(selector, "Digit2");
        } else if (key.equalsIgnoreCase("Digit3")) {
            page.press(selector, "Digit3");
        } else if (key.equalsIgnoreCase("Digit4")) {
            page.press(selector, "Digit4");
        } else if (key.equalsIgnoreCase("Digit5")) {
            page.press(selector, "Digit5");
        } else if (key.equalsIgnoreCase("Digit6")) {
            page.press(selector, "Digit6");
        } else if (key.equalsIgnoreCase("Digit7")) {
            page.press(selector, "Digit7");
        } else if (key.equalsIgnoreCase("Digit8")) {
            page.press(selector, "Digit8");
        } else if (key.equalsIgnoreCase("Digit9")) {
            page.press(selector, "Digit9");
        }
    }

    /**
     * Specific timeout used by this PlaywrightLib. Not the common timeout
     *
     * @param sec
     */
    public void updateTimeout(int sec) {
        this.timeOut = sec;
    }

    /**
     * Verify if a certain text is visible in the browser. If not, retries till
     * timeout expires
     *
     * @param text
     */
    public boolean isTextVisible(String text) {
        for (int i = 0; i < timeOut; i++) {
            if (page.getByText(text).isVisible()) {
                return true;
            } else {
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
        return false;
    }

    public String getText(String locator) {
        return page.locator(locator).innerText();
    }

    public Locator getElementByText(String text) {
        return page.getByText(text);
    }

    /**
     * Close the browser
     */
    public void closeBrowser() {
        browser.close();
    }

    public enum browserenv {
        Firefox, Chrome, IE, Chromium
    }

}
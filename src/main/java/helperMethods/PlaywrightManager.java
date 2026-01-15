package helperMethods;

import actions.McdPage;
import browser.BrowserType;
import lombok.Getter;
import managers.BrowserManager;
import managers.SessionManager;
import options.LaunchOptionsBuilder;

import java.nio.file.Path;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Singleton class to manage Playwright sessions and provide a shared McdPage instance.
 * Ensures only one Playwright session exists throughout the application lifecycle.
 * Responsible for starting and closing the Playwright session, and providing access to the McdPage instance.
 */
public class PlaywrightManager {

    private static final Logger LOGGER = Logger.getLogger(PlaywrightManager.class.getName());
    private static PlaywrightManager instance;
    private SessionManager sessionManager;

    @Getter
    protected McdPage page;
    private boolean sessionStarted = false;

    /**
     * Private constructor to enforce singleton pattern.
     */
    private PlaywrightManager() {
        this.sessionManager = new SessionManager();
    }

    /**
     * Returns the singleton instance of PlaywrightManager.
     *
     * @return PlaywrightManager instance
     */
    public static synchronized PlaywrightManager getInstance() {
        if (instance == null) {
            instance = new PlaywrightManager();
        }
        return instance;
    }

    /**
     * Starts a Playwright session if not already started.
     * Initializes the browser and McdPage instance.
     * Logs the session start and handles exceptions.
     */
    public synchronized void startPlaywrightSession() {
        if (!sessionStarted) {
            try {
                LOGGER.info("Starting new Playwright session...");
                sessionManager.createSession();
                String chromiumPath = "C:\\Program Files\\Chromium\\chrome.exe";
                BrowserManager browserManager = new BrowserManager();
                browserManager.createBrowser(
                        sessionManager.getSession(),
                        BrowserType.CHROMIUM,
                        new LaunchOptionsBuilder().setHeadless(false).setExecutablePath(Path.of(chromiumPath)).
                                setArgs(List.of("--enable-blink-features=HTMLImports")).build()

                );
                page = new McdPage(browserManager.getBrowser());
                sessionStarted = true;
                LOGGER.info("Playwright session started.");
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Failed to start Playwright session: " + e.getMessage(), e);
                sessionStarted = false;
                page = null;
            }
        } else {
            LOGGER.info("Reusing existing Playwright session.");
        }
    }


    /**
     * Closes the Playwright session and resets the state.
     * Ensures all resources are properly released.
     */
    public synchronized void closePlaywrightSession() {
        if (sessionStarted && page != null) {
            try {
                page.closeContext();
                sessionManager.closeSession();
                LOGGER.info("Playwright session closed.");
            } catch (Exception e) {
                LOGGER.log(Level.WARNING, "Error while closing Playwright session: " + e.getMessage(), e);
            } finally {
                sessionStarted = false;
                page = null;
            }
        }
    }

    public McdPage getPage() {
        return this.page;
    }

    public SessionManager getSessionManager() {
        return this.sessionManager;
    }
}

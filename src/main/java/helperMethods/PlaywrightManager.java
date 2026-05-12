package helperMethods;

import java.nio.file.Path;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import actions.McdPage;
import browser.BrowserType;
import lombok.Getter;
import managers.BrowserManager;
import managers.SessionManager;
import options.LaunchOptionsBuilder;

/**
 * Singleton class to manage Playwright sessions and provide a shared McdPage
 * instance. Ensures only one Playwright session exists throughout the
 * application lifecycle. Responsible for starting and closing the Playwright
 * session, and providing access to the McdPage instance.
 */
public class PlaywrightManager {
	private static final Logger log = LoggerFactory.getLogger(PlaywrightManager.class);
	private static PlaywrightManager instance;
	private SessionManager sessionManager;
//	private String chromiumPath = "C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe";
	private String chromiumPath = "C:\\Program Files\\Chromium\\Application\\chrome.exe";

	@Getter
	protected McdPage page;
    protected McdPage FCpage;
    protected McdPage DTOTpage;
    protected McdPage DTCSpage;
    protected McdPage Orbpage;
    protected McdPage KVSpage;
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
	 * Starts a Playwright session if not already started. Initializes the browser
	 * and McdPage instance. Logs the session start and handles exceptions.
	 */
	public synchronized void startPlaywrightSession() {
		if (!sessionStarted) {
			try {
				log.info("Starting new Playwright session...");
				sessionManager.createSession();
				BrowserManager browserManager = new BrowserManager();
				browserManager.createBrowser(sessionManager.getSession(), BrowserType.CHROMIUM,
						new LaunchOptionsBuilder()
							.setHeadless(false)
							.setExecutablePath(Path.of(chromiumPath))
							.setArgs(List.of(
								"--disable-web-security",
								"--start-fullscreen",
								"--disable-features=IsolateOrigins,site-per-process",
								"--force-device-scale-factor=1",
								"--disable-infobars",
								"--no-default-browser-check",
								"--trace-startup",
								"--trace-startup-file=session_trace.json"
							))
							.build()
				);
				page = new McdPage(browserManager.getBrowser());
                FCpage  = new McdPage(browserManager.getBrowser());
                KVSpage = new McdPage(browserManager.getBrowser());
                Orbpage = new McdPage(browserManager.getBrowser());
				sessionStarted = true;
				log.info("Playwright session started.");
			} catch (Exception e) {
				log.error("Failed to start Playwright session: " + e.getMessage(), e);
				sessionStarted = false;
				page = null;
			}
		} else {
			log.info("Reusing existing Playwright session.");
		}
	}

	/**
	 * Closes the Playwright session and resets the state. Ensures all resources are
	 * properly released.
	 */
	public synchronized void closePlaywrightSession() {
		if (sessionStarted && page != null) {
			try {
				page.closeContext();
				sessionManager.closeSession();
				log.info("Playwright session closed.");
			} catch (Exception e) {
				log.error("Error while closing Playwright session: " + e.getMessage(), e);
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

    public McdPage getPageForNode(String node) {
        if (node == null) return page;
        switch (node.trim().toUpperCase()) {
            case "FC":
                return FCpage;
            case "DTOT":
                return DTOTpage;
            case "DTCS":
                return DTCSpage;
            case "ORB":
                return Orbpage;
            case "KVS":
                return KVSpage;
            default:
                return page;
        }
    }
}

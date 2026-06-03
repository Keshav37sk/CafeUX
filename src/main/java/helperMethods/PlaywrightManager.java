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
	//private String chromiumPath = "C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe";
	private String chromiumPath = "C:\\Program Files\\Chromium\\Application\\chrome.exe";

	@Getter
	protected McdPage page;
    protected McdPage FCpage;
    protected McdPage DTOTpage;
    protected McdPage DTCSpage;
    protected McdPage Orbpage;
    protected McdPage KVSpage;
    protected McdPage FcxPage;
    protected McdPage DLVPage;

    private boolean sessionStarted = false;
    private boolean isLegacyMode = false;
    private String activePosNode = "";

	public String getActivePosNode() {
		return activePosNode.isEmpty() ? "FC" : activePosNode;
	}

	public void setActivePosNode(String node) {
		this.activePosNode = (node == null || node.trim().isEmpty()) ? "FC" : node.trim().toUpperCase();
	}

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
	 * Defaults to non-legacy mode (only 1 browser).
	 */
	public synchronized void startPlaywrightSession() {
		startPlaywrightSession(null);
	}

	/**
	 * Starts a Playwright session with market-specific configuration.
	 * For Legacy markets (market contains "legacy"), creates 4 browser pages.
	 * For SesameUX markets, creates only 1 browser page.
	 *
	 * @param market The market identifier (e.g., "US_Legacy", "US", etc.)
	 */
	public synchronized void startPlaywrightSession(String market) {
		if (!sessionStarted) {
			try {
				// Determine if this is Legacy mode
				isLegacyMode = market != null && ComponentRouter.isLegacy(market);

				if (isLegacyMode) {
					log.info("Starting new Playwright session in LEGACY mode (4 browsers)...");
				} else {
					log.info("Starting new Playwright session in SESAME UX mode (1 browser)...");
				}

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
								"--trace-startup-file=session_trace.json","--enable-blink-features=HTMLImports"
							))
							.build()
				);

				// Create pages based on mode
				if (isLegacyMode) {
					// Legacy mode: create 4 browser pages (FC, KVS, ORB, FCX)
					FCpage  = new McdPage(browserManager.getBrowser());
					DTOTpage = new McdPage(browserManager.getBrowser());
					DTCSpage = new McdPage(browserManager.getBrowser());
					KVSpage = new McdPage(browserManager.getBrowser());
					Orbpage = new McdPage(browserManager.getBrowser());
					FcxPage = new McdPage(browserManager.getBrowser());
                    DLVPage = new McdPage(browserManager.getBrowser());
					page = FCpage; // Set main page to FC page for fallback compatibility
					log.info("Created 4 browser pages for Legacy mode");
				} else {
					// SesameUX mode: create only 1 browser page
					page = new McdPage(browserManager.getBrowser());
					FCpage = null;
					KVSpage = null;
					Orbpage = null;
					FcxPage = null;
                    DLVPage = null;
					log.info("Created 1 browser page for SesameUX mode");
				}

				sessionStarted = true;
				log.info("Playwright session started successfully.");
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

        // In Legacy mode, return specific pages for each node
        // In SesameUX mode, return the main page for all nodes
        if (!isLegacyMode) {
            log.debug("SesameUX mode: returning main page for node: " + node);
            return page;
        }

        // Legacy mode: return specific page for each node
        return switch (node.trim().toUpperCase()) {
			case "FC" -> FCpage != null ? FCpage : page;
			case "OT", "DTOT" -> DTOTpage != null ? DTOTpage : page;
			case "CS", "DTCS" -> DTCSpage != null ? DTCSpage : page;
            case "ORB" -> Orbpage != null ? Orbpage : page;
            case "DLV" -> DLVPage != null ? DLVPage : page;
            case "MFY1", "MFY2", "DTP", "DTR", "DLVP", "DLVR", "KVS" -> KVSpage != null ? KVSpage : page;
            case "FCX", "FCX1", "FCX2" -> FcxPage != null ? FcxPage : page;
            default -> page;
        };
    }
}

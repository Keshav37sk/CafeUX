package helperMethods;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Map;
import java.util.HashMap;
import java.util.Properties;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.json.JSONArray;
import org.json.JSONObject;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;

import actions.McdPage;

public class CommonUtils {
	private Properties prop;
	private static Properties staticProp; // Static reference for static methods
	private static final ObjectMapper objectMapper = new ObjectMapper();
	private static final ObjectNode featureJson = objectMapper.createObjectNode(); // Make public static
	private JSONObject namesDbCache = null;
	String language = "English";
	PlaywrightManager playwrightManager = PlaywrightManager.getInstance();
	private static String mobileOrderInjectionPath;
	private static final Object PACKAGING_FEE_LOCK = new Object();
	private static volatile Map<String, BigDecimal> packagingFeePriceCache = null;
	private static volatile Map<String, String> packagingFeePricingMethodCache = null;
	private static volatile String cachedProductDbPath = null;
	private static volatile long cachedProductDbLastModified = 0;

	public CommonUtils(Properties prop) {
		this.prop = prop;
		CommonUtils.staticProp = prop; // Store for static methods
	}

	/**
	 * Gets the store-db.xml file path from properties.
	 *
	 * @return the store-db.xml file path from properties, or null if not configured
	 */
	private static String getStoreDbPath() {
		if (staticProp != null) {
			String path = staticProp.getProperty("pos.store-db.path");
			if (path != null && !path.trim().isEmpty()) {
				return path.trim();
			}
		}
		LoggerHelper.error("pos.store-db.path property is not configured in properties file");
		return null;
	}

	/**
	 * Gets the names-db.xml file path from properties.
	 *
	 * @return the names-db.xml file path from properties, or null if not configured
	 */
	private static String getNamesDbPath() {
		if (staticProp != null) {
			String path = staticProp.getProperty("pos.names-db.path");
			if (path != null && !path.trim().isEmpty()) {
				return path.trim();
			}
		}
		LoggerHelper.error("pos.names-db.path property is not configured in properties file");
		return null;
	}

	/**
	 * Gets the product-db.xml file path from properties.
	 *
	 * @return the product-db.xml file path from properties, or null if not configured
	 */
	private static String getProductDbPath() {
		if (staticProp != null) {
			String path = staticProp.getProperty("pos.product-db.path");
			if (path != null && !path.trim().isEmpty()) {
				return path.trim();
			}
		}
		LoggerHelper.error("pos.product-db.path property is not configured in properties file");
		return null;
	}

	public String returnID(String input) {
		if (input.equalsIgnoreCase("enter")) {
			return prop.getProperty("sesameUX.numpadEnter");
		} else {
			return replaceParamValues("numpadBtn", input);
		}
	}

	public String replaceParamValues(String configParamValue, String paramValues) {
		String locatorTemplate = prop.getProperty(configParamValue);
		String finalLocator = locatorTemplate.replace("{0}", paramValues);
		return finalLocator;
	}

	/**
	 * Parses the store-db.xml configuration file and populates the featureJson
	 * object with boolean values. The keys in featureJson are constructed as
	 * "type_section_name" based on the XML structure.
	 *
	 * @throws IOException if there is an error reading the XML file
	 */
	public static void parseStoreDBConfig() throws IOException {
		featureJson.removeAll(); // Clear previous data

		File file = checkFileExists(getStoreDbPath(), "STORE_DB_PATH", "Store db.xml");

		XmlMapper xmlMapper = new XmlMapper();
		JsonNode root = xmlMapper.readTree(file);

		JsonNode configurations = root.path("Configurations").path("Configuration");
		if (!configurations.isArray()) {
			configurations = objectMapper.createArrayNode().add(configurations);
		}

		for (JsonNode config : configurations) {
			String type = config.path("type").asText();
			JsonNode sections = config.path("Section");
			if (!sections.isArray()) {
				sections = objectMapper.createArrayNode().add(sections);
			}

			for (JsonNode section : sections) {
				String sectionName = section.path("name").asText();
				JsonNode parameters = section.path("Parameter");
				if (!parameters.isArray()) {
					parameters = objectMapper.createArrayNode().add(parameters);
				}

				for (JsonNode param : parameters) {
					String name = param.path("name").asText();
					String value = param.path("value").asText();

					if ("true".equalsIgnoreCase(value) || "false".equalsIgnoreCase(value)) {
						String key = buildKey(type, sectionName, name);
						featureJson.put(key, Boolean.parseBoolean(value));
					}
				}
			}
		}

	}

	private static String buildKey(String type, String section, String name) {
		return String.join("_", type, section, name);
	}

	/**
	 * Returns the featureJson object containing parsed configuration data. This
	 * method is static to allow access without instantiating CommonUtils.
	 *
	 * @return ObjectNode containing the parsed feature configuration
	 */
	public static ObjectNode getFeatureJson() {
		return featureJson;
	}

	/**
	 * Reads the names database XML file and extracts product names for the
	 * specified language.
	 * 
	 * @param dbLanguage the language to extract (e.g., "English")
	 * @return a JSONObject containing product name arrays for the language
	 */
	public static JSONObject parseNamesDB(String dbLanguage) {
		JSONObject jsonObject = new JSONObject();
		try {
			File fXmlFile = checkFileExists(getNamesDbPath(), "NAMES_DB_PATH", "Names-db.xml");

			// Parsing the XML file
			DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
			DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
			Document doc = dBuilder.parse(fXmlFile);
			doc.getDocumentElement().normalize();

			NodeList languageList = doc.getElementsByTagName("Language");

			for (int i = 0; i < languageList.getLength(); i++) {
				Element langElement = (Element) languageList.item(i);
				String name = langElement.getAttribute("name");

				if (name.equals(dbLanguage)) {
					NodeList productList = langElement.getElementsByTagName("ProductName");
					JSONArray productArray = new JSONArray();

					for (int j = 0; j < productList.getLength(); j++) {
						Element productElement = (Element) productList.item(j);
						JSONObject product = new JSONObject();

						NodeList childNodes = productElement.getChildNodes();
						for (int k = 0; k < childNodes.getLength(); k++) {
							Node childNode = childNodes.item(k);
							if (childNode.getNodeType() == Node.ELEMENT_NODE) {
								Element childElement = (Element) childNode;
								product.put(childElement.getTagName(), childElement.getTextContent());
							}
						}
						productArray.put(product);
					}
					jsonObject.put(name, productArray);
					//reportAssert(true, "Added " + productArray.length() + " products for language: " + name, null);
				}
			}
		} catch (Exception e) {
			//reportAssert(false, "Exception while reading names DB: " + e.getMessage(), null);
			e.printStackTrace();
		}
		return jsonObject;
	}

	/**
	 * Reads the names db XML file and caches the result for subsequent calls.
	 * 
	 * @param dbLanguage the language to extract (e.g., "English")
	 * @return a JSONObject containing product name arrays for the language
	 */
	public JSONObject readNamesDB(String dbLanguage) {
		if (namesDbCache == null) {
			namesDbCache = CommonUtils.parseNamesDB(dbLanguage);
		}
		return namesDbCache;
	}

	public boolean isBackgroundColorMatching(McdPage page, String selector, String expectedColor) {
		String backgroundColor = page.getByLocator(selector)
				.evaluate("element => getComputedStyle(element).backgroundColor").toString();
		return normalizeColor(backgroundColor).equalsIgnoreCase(normalizeColor(expectedColor));
	}

	private static String normalizeColor(String color) {
		if (color.startsWith("rgb")) {
			String[] rgbValues = color.replaceAll("[^0-9,]", "").split(",");
			int r = Integer.parseInt(rgbValues[0].trim());
			int g = Integer.parseInt(rgbValues[1].trim());
			int b = Integer.parseInt(rgbValues[2].trim());
			return String.format("#%02x%02x%02x", r, g, b);
		}
		return color.trim();
	}

	public static File checkFileExists(String defaultFilePath, String envVariable, String fileName) throws IOException {
		File file = new File(defaultFilePath);
		if (!file.exists()) {
			String envPath = System.getenv(envVariable);
			if (envPath != null && !envPath.isEmpty()) {
				file = new File(envPath);
			}
		}

		if (!file.exists()) {
			//reportAssert(false, fileName + " not found at path: " + file.getAbsolutePath(), null);
			return null;
		}

		//reportAssert(true, "File found at: " + file.getAbsolutePath(), null);
		return file;
	}

	/**
	 * Reads a file from the specified path and returns its content as a String.
	 *
	 * @param fileName the path to the file
	 * @return the content of the file as a String
	 * @throws IOException if an error occurs while reading the file
	 */
	public static String readFile(String fileName, String envVariable) throws IOException {
		checkFileExists(fileName, "envVariable", "Txt File");
		// Read the file content and return it as a String
		return new String(Files.readAllBytes(Paths.get(fileName)));
	}

	/**
	 * Retrieves an API response by constructing a URL using the provided property
	 * keys to make the GET request
	 * 
	 * @param baseUrl   the key to retrieve the base URL from the properties file
	 * @param serviceId the key to retrieve the service number from the properties
	 *                  file
	 * @return APIResponse the response from the GET request to the constructed URL
	 */
	public APIResponse getApiUrl(String baseUrl, String serviceId) {
		// Note: Using no-arg version here since this is for API requests only, not browser automation
		// Will default to SesameUX mode (1 browser) if session not already started
		PlaywrightManager.getInstance().startPlaywrightSession();
		Playwright playwright = PlaywrightManager.getInstance().getSessionManager().getSession();
		APIRequestContext context = playwright.request().newContext();
		String baseURL = prop.getProperty(baseUrl);
		String serviceID = prop.getProperty(serviceId);
		String url = baseURL + serviceID;
		return context.get(url);
	}

	/**
	 * Pauses the execution for the specified number of milliseconds.
	 *
	 * @param milliseconds The duration to wait in milliseconds.
	 *
	 */
	public void waitForMilliseconds(int milliseconds) {
		try {
			Thread.sleep(milliseconds);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Deletes a file at the specified path.
	 * 
	 * @param filePath the path to the file to be deleted
	 */
	public void deleteFile(String filePath) {
		File file = new File(filePath);

		if (file.exists()) {
			if (file.delete()) {
				//reportAssert(true, file + "deleted successfully ", null);
			} else {
				//reportAssert(false, file + "failed to delete file " + file.getAbsolutePath(), null);
			}
		} else {
			//reportAssert(true, "File not found, no need to delete: " + file.getAbsolutePath(), null);
		}
	}

	/**
	 * Returns the absolute path to the specified XML file located in the
	 * mobileOrderInjectionPath directory. This method checks if the
	 * mobileOrderInjectionPath is set and not empty, then attempts to locate the
	 * file with the given fileName in that directory. If the file is not found or
	 * the path is not set, an IOException is thrown.
	 *
	 * @param fileName The name of the XML file to find within the
	 *                 mobileOrderInjectionPath directory.
	 * @return The absolute path to the specified XML file as a String.
	 * @throws IOException If mobileOrderInjectionPath is not set or the file is not
	 *                     found in the directory.
	 */
	public String findXmlFilePath(String fileName) throws IOException {
		if (mobileOrderInjectionPath == null || mobileOrderInjectionPath.trim().isEmpty()) {
			throw new IOException("mobileOrderInjectionPath is not set. Please set it before using this method.");
		}
		File file = new File(mobileOrderInjectionPath, fileName);
		if (!file.exists()) {
			throw new java.io.FileNotFoundException("XML file not found: " + file.getAbsolutePath());
		}
		return file.getAbsolutePath();
	}

	/**
	 *
	 * @return The value of the storeId parameter, or null if not found or error
	 *         occurs.
	 */
	public String getStoreIdFromStoreDB() {
		try {
			File file = new File(getStoreDbPath());
			if (!file.exists()) {
				return null;
			}
			DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
			DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
			Document doc = dBuilder.parse(file);
			doc.getDocumentElement().normalize();
			NodeList nodeList = doc.getElementsByTagName("StoreId");
			if (nodeList.getLength() > 0) {
				return nodeList.item(0).getTextContent();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	/**
	 * Fetches the product code from names-db.xml where DTName matches the given
	 * value.
	 *
	 * @param dtName The DTName to search for (e.g., "Big Mac")
	 * @return The product code as a String, or null if not found
	 */
	public String getProductCodeByDTName(String dtName) {
		try {
			File file = new File(getNamesDbPath());
			if (!file.exists())
				return null;
			DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
			DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
			Document doc = dBuilder.parse(file);
			doc.getDocumentElement().normalize();
			NodeList productList = doc.getElementsByTagName("ProductName");
			for (int i = 0; i < productList.getLength(); i++) {
				Element product = (Element) productList.item(i);
				NodeList dtNameList = product.getElementsByTagName("DTName");
				if (dtNameList.getLength() > 0) {
					String name = dtNameList.item(0).getTextContent();
					if (dtName.equals(name)) {
						NodeList codeList = product.getElementsByTagName("ProductCode");
						if (codeList.getLength() > 0) {
							return codeList.item(0).getTextContent();
						}
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	/**
	 * Copies the specified XML template file from the mobileOrderInjectionPath
	 * directory to a temporary location. The method locates the template file using
	 * {@link #findXmlFilePath(String)}, copies it to the system's temp directory as
	 * "temp.xml", and returns the absolute path to the copied file. If the source
	 * file cannot be found or copied, an IOException is thrown.
	 *
	 * @param templateFileName The name of the XML template file to copy.
	 * @return The absolute path to the copied temporary XML file.
	 * @throws IOException If the source file cannot be found or copied.
	 */
	public String copyOrderXmlTemplateToTemp(String templateFileName) throws IOException {
		String templatePath = findXmlFilePath(templateFileName);
		String tempDir = System.getProperty("java.io.tmpdir");
		String tempFilePath = tempDir + File.separator + "temp.xml";
		Files.copy(Paths.get(templatePath), Paths.get(tempFilePath), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
		return tempFilePath;
	}

	public void setMobileOrderInjectionPath(String path) {
		mobileOrderInjectionPath = path;
	}

	/**
	 * Preloads the packaging fee catalog from product-db.xml into cache.
	 *
	 * This method triggers the loading and caching of all packaging fee data from product-db.xml.
	 * It's useful to call this during test setup to avoid delays during the first packaging
	 * fee lookup. Subsequent calls will use the cached data unless the file has been modified.
	 */
	public static void preloadPackagingFeeCatalog() {
		ensurePackagingFeeCatalogLoaded();
	}

	/**
	 * Retrieves the packaging fee price for a specific packaging type and tender type.
	 * 
	 * This method looks up the packaging fee from the product-db.xml catalog cache.
	 * It resolves the packaging product code from properties, ensures the catalog is loaded,
	 * and retrieves the price based on the packaging type and tender type combination.
	 * 
	 * @param packagingType The type of packaging (e.g., "SINGLE_USE", "REUSABLE", "BYO").
	 *                      This value is used to determine which product code to look up
	 *                      from the properties file.
	 * @param tenderType    The tender type that determines the price code (e.g., "EATIN", "TAKEOUT").
	 *                      Values like "EAT_IN" or "EAT IN" are normalized to "EATIN".
	 * @return The packaging fee price as a BigDecimal, or null if the packaging product code
	 *         is not configured or the price is not found in product-db.xml.
	 */
	/**
	 * Retrieves packaging fee price from product-db.xml catalog based on packaging type, tender type, and category.
	 * @param packagingType The type of packaging (e.g., "SingleUse", "Reusable", "BYO")
	 * @param tenderType    The tender type ("EatIn" or "TakeOut")
	 * @param category      The product category (e.g., "Sandwich", "Drinks", "Fries", "Desserts")
	 * @return The packaging fee as BigDecimal, or null if not found
	 */
	public BigDecimal getPackagingFeePrice(String packagingType, String tenderType, String category) {
		String packagingProductCode = resolvePackagingProductCodeFromProperties(packagingType, category);
		if (packagingProductCode == null || packagingProductCode.isEmpty()) {
			LoggerHelper.error("Packaging product code not configured for packagingType='" + packagingType
					+ "', category='" + category + "'.");
			return null;
		}

		ensurePackagingFeeCatalogLoaded();
		String key = buildCatalogKey(packagingProductCode, resolvePriceCode(tenderType));
		BigDecimal price = packagingFeePriceCache.get(key);
		if (price == null) {
			LoggerHelper.error("Packaging fee not found in product-db.xml for productCode='" + packagingProductCode
					+ "', packagingType='" + packagingType + "', tenderType='" + tenderType
					+ "', category='" + category + "'.");
			return null;
		}
		return price;
	}

	/**
	 * @deprecated Use {@link #getPackagingFeePrice(String, String, String)} instead.
	 * This method is kept for backward compatibility and defaults to no category.
	 */
	@Deprecated
	public BigDecimal getPackagingFeePrice(String packagingType, String tenderType) {
		return getPackagingFeePrice(packagingType, tenderType, null);
	}

	/**
	 * Determines whether a packaging fee is configured as a price reduction.
	 * This method checks if the pricing method for a given packaging type, tender type, and category
	 * is set to "PARENT_GROSS_PRICE_REDUCTION" in the product-db.xml catalog. This indicates
	 * that the packaging fee should be subtracted from the parent item's gross price rather
	 * than added as a surcharge.
	 * 
	 * @param packagingType The type of packaging (e.g., "SINGLE_USE", "REUSABLE", "BYO").
	 * @param tenderType    The tender type that determines the price code (e.g., "EATIN", "TAKEOUT").
	 * @param category      The product category (e.g., "Sandwich", "Drinks", "Fries", "Desserts")
	 * @return true if the packaging fee uses PARENT_GROSS_PRICE_REDUCTION pricing method,
	 *         false otherwise (including when product code is not configured or pricing method not found).
	 */
	public boolean isPackagingFeeReduction(String packagingType, String tenderType, String category) {
		String packagingProductCode = resolvePackagingProductCodeFromProperties(packagingType, category);
		if (packagingProductCode == null || packagingProductCode.isEmpty()) {
			return false;
		}

		ensurePackagingFeeCatalogLoaded();
		String key = buildCatalogKey(packagingProductCode, resolvePriceCode(tenderType));
		String pricingMethod = packagingFeePricingMethodCache.get(key);
		if (pricingMethod == null) {
			return false;
		}

		return "PARENT_GROSS_PRICE_REDUCTION".equalsIgnoreCase(pricingMethod.trim());
	}

	/**
	 * @deprecated Use {@link #isPackagingFeeReduction(String, String, String)} instead.
	 * This method is kept for backward compatibility and defaults to no category.
	 */
	@Deprecated
	public boolean isPackagingFeeReduction(String packagingType, String tenderType) {
		return isPackagingFeeReduction(packagingType, tenderType, null);
	}

	/**
	 * Resolves the packaging product code from properties based on the packaging type and category.
	 * This method normalizes the packaging type and category inputs and maps them to the corresponding
	 * property key to retrieve the product code. The mapping is as follows:
	 * - Category-specific codes (e.g., flex.packaging.sandwich.singleUse.productCode)
	 * - Falls back to default codes if category-specific code not found
	 * - Packaging types containing "SINGLE" → singleUse
	 * - Packaging types containing "REUSABLE" → reusable
	 * - Packaging types containing "BYO", "BRING", "OWN BOX", or "OWNBOX" → byo
	 *
	 * @param packagingType The type of packaging to resolve. Input is normalized to uppercase
	 *                      and checked against known packaging type keywords.
	 * @param category      The product category (e.g., "Sandwich", "Drinks", "Fries", "Desserts").
	 *                      If null or empty, uses default packaging codes.
	 * @return The product code from properties as a trimmed string, or null if:
	 *         - prop is null
	 *         - packagingType is null
	 *         - packagingType doesn't match any known patterns
	 *         - the property key is not found or is empty
	 */
	private String resolvePackagingProductCodeFromProperties(String packagingType, String category) {
		if (prop == null || packagingType == null) {
			return null;
		}

		String normalized = packagingType.trim().toUpperCase(Locale.ROOT);
		String packagingTypeSuffix;
		if (normalized.contains("SINGLE")) {
			packagingTypeSuffix = "singleUse";
		} else if (normalized.contains("REUSABLE")) {
			packagingTypeSuffix = "reusable";
		} else if (normalized.contains("BYO") || normalized.contains("BRING") || normalized.contains("OWN BOX")
				|| normalized.contains("OWNBOX")) {
			packagingTypeSuffix = "byo";
		} else {
			return null;
		}

		// Try category-specific code first
		String key = null;
		if (category != null && !category.trim().isEmpty()) {
			String normalizedCategory = category.trim().toLowerCase(Locale.ROOT);
			key = "flex.packaging." + normalizedCategory + "." + packagingTypeSuffix + ".productCode";
			String code = prop.getProperty(key);
			if (code != null && !code.trim().isEmpty()) {
				return code.trim();
			}
		}

		// Fall back to default packaging code
		key = "flex.packaging." + packagingTypeSuffix + ".productCode";
		String code = prop.getProperty(key);
		if (code == null || code.trim().isEmpty()) {
			LoggerHelper.error("Missing property key for packaging code: " + key);
			return null;
		}
		return code.trim();
	}

	/**
	 * Ensures the packaging fee catalog is loaded from product-db.xml into cache.
	 * This method implements a thread-safe, lazy-loading mechanism with file modification tracking.
	 * It performs the following operations:
	 * 1. Locates product-db.xml using the default path or PRODUCT_DB_PATH environment variable
	 * 2. Checks if the catalog is already cached and if the file has been modified since last load
	 * 3. If cache is stale or empty, parses the product-db.xml file to rebuild the cache
	 * 4. Caches the file path and last modified timestamp for future comparison
	 * 
	 * The method uses synchronized locking to ensure thread safety during cache updates.
	 * Subsequent calls will skip parsing if the cached data is still valid (file unchanged).
	 * If product-db.xml cannot be located, an error is logged and the method returns without
	 * throwing an exception, leaving the cache unchanged.
	 */
	private static void ensurePackagingFeeCatalogLoaded() {
		synchronized (PACKAGING_FEE_LOCK) {
			File productDbFile;
			try {
				productDbFile = checkFileExists(getProductDbPath(), "PRODUCT_DB_PATH", "product-db.xml");
			} catch (IOException e) {
				LoggerHelper.error("Unable to locate product-db.xml: " + e.getMessage());
				return;
			}

			if (productDbFile == null || !productDbFile.exists()) {
				LoggerHelper.error("product-db.xml not found. Set PRODUCT_DB_PATH for dynamic location.");
				return;
			}

			long lastModified = productDbFile.lastModified();
			if (packagingFeePriceCache != null
					&& productDbFile.getAbsolutePath().equals(cachedProductDbPath)
					&& lastModified == cachedProductDbLastModified) {
				return;
			}
			parsePackagingFeeCatalog(productDbFile);
			cachedProductDbPath = productDbFile.getAbsolutePath();
			cachedProductDbLastModified = lastModified;
		}
	}

	/**
	 * Parses the product-db.xml file and builds the packaging fee catalog cache.

	 * This method reads the product-db.xml file and extracts packaging fee information
	 * into two in-memory cache maps:
	 * - packagingFeePriceCache: Maps product code and price code combinations to BigDecimal prices
	 * - packagingFeePricingMethodCache: Maps the same combinations to pricing method strings

	 * The parsing process:
	 * 1. Iterates through all Product elements in the XML
	 * 2. For each product, extracts the ProductCode
	 * 3. Locates the PriceList element and extracts the PricingMethod (case-insensitive)
	 * 4. Iterates through all Pricing elements within the PriceList
	 * 5. For each pricing entry, extracts the priceCode attribute and Price value
	 * 6. Builds a catalog key from productCode|priceCode and stores in cache maps

	 * Cache keys are constructed as "productCode|priceCode" (e.g., "12345|EATIN").
	 * Price codes are normalized to uppercase. Only valid numeric prices are cached.

	 * After parsing completes, the method logs the number of catalog entries loaded
	 * and updates the static cache references atomically.

	 * @param productDbFile The product-db.xml file to parse. Must not be null and must exist.
	 */
	private static void parsePackagingFeeCatalog(File productDbFile) {
		Map<String, BigDecimal> priceMap = new HashMap<>();
		Map<String, String> pricingMethodMap = new HashMap<>();

		try {
			DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
			DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
			Document doc = dBuilder.parse(productDbFile);
			doc.getDocumentElement().normalize();

			NodeList productNodes = doc.getElementsByTagName("Product");
			for (int i = 0; i < productNodes.getLength(); i++) {
				Node node = productNodes.item(i);
				if (node.getNodeType() != Node.ELEMENT_NODE) {
					continue;
				}
				Element product = (Element) node;
				String productCode = getDirectChildText(product, "ProductCode");
				if (productCode == null || productCode.isEmpty()) {
					continue;
				}

				Element priceList = getFirstDirectChildElement(product, "PriceList");
				if (priceList == null) {
					continue;
				}

				String pricingMethod = getDescendantText(priceList, "PricingMethod");
				if (pricingMethod == null || pricingMethod.isEmpty()) {
					pricingMethod = getDescendantText(priceList, "pricingmethod");
				}

				NodeList pricingNodes = priceList.getElementsByTagName("Pricing");
				for (int j = 0; j < pricingNodes.getLength(); j++) {
					Node pricingNode = pricingNodes.item(j);
					if (pricingNode.getNodeType() != Node.ELEMENT_NODE) {
						continue;
					}
					Element pricingElement = (Element) pricingNode;
					String priceCode = pricingElement.getAttribute("priceCode");
					if (priceCode == null || priceCode.trim().isEmpty()) {
						continue;
					}

					String priceValue = getDirectChildText(pricingElement, "Price");
					if (priceValue == null || priceValue.isEmpty()) {
						continue;
					}

					try {
						BigDecimal amount = new BigDecimal(priceValue.trim());
						String key = buildCatalogKey(productCode, priceCode.trim().toUpperCase(Locale.ROOT));
						priceMap.putIfAbsent(key, amount);
						if (pricingMethod != null) {
							pricingMethodMap.putIfAbsent(key, pricingMethod);
						}
					} catch (NumberFormatException ignore) {
					}
				}
			}

			LoggerHelper.info("Loaded packaging fee catalog entries: " + priceMap.size());
		} catch (Exception e) {
			LoggerHelper.error("Error parsing product-db.xml packaging fee catalog: " + e.getMessage());
		}

		packagingFeePriceCache = priceMap;
		packagingFeePricingMethodCache = pricingMethodMap;
	}

	private static Element getFirstDirectChildElement(Element parent, String tagName) {
		NodeList childNodes = parent.getChildNodes();
		for (int i = 0; i < childNodes.getLength(); i++) {
			Node child = childNodes.item(i);
			if (child.getNodeType() == Node.ELEMENT_NODE && tagName.equals(((Element) child).getTagName())) {
				return (Element) child;
			}
		}
		return null;
	}

	private static String getDirectChildText(Element parent, String tagName) {
		Element child = getFirstDirectChildElement(parent, tagName);
		if (child == null) {
			return null;
		}
		String value = child.getTextContent();
		return value == null ? null : value.trim();
	}

	private static String getDescendantText(Element element, String tagName) {
		NodeList nodes = element.getElementsByTagName(tagName);
		if (nodes.getLength() == 0) {
			return null;
		}
		String value = nodes.item(0).getTextContent();
		return value == null ? null : value.trim();
	}

	private static String buildCatalogKey(String productCode, String priceCode) {
		return productCode + "|" + priceCode;
	}

	/**
	 * Fetches the value of the 'port' parameter from store-db.xml under
	 * <Adaptor type="foe.xmlrpc" startonload="true"> and <Section name="main">.
	 * 
	 * @return the port value as String, or null if not found or error occurs
	 */
	public String getPortFromStoreDB() {
		try {
			File file = new File(getStoreDbPath());
			if (!file.exists()) {
				return null;
			}
			DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
			DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
			Document doc = dBuilder.parse(file);
			doc.getDocumentElement().normalize();

			NodeList adaptorList = doc.getElementsByTagName("Adaptor");
			for (int i = 0; i < adaptorList.getLength(); i++) {
				Element adaptor = (Element) adaptorList.item(i);
				if ("foe.xmlrpc".equals(adaptor.getAttribute("type"))
						&& "true".equals(adaptor.getAttribute("startonload"))) {
					NodeList sectionList = adaptor.getElementsByTagName("Section");
					for (int j = 0; j < sectionList.getLength(); j++) {
						Element section = (Element) sectionList.item(j);
						if ("main".equals(section.getAttribute("name"))) {
							NodeList paramList = section.getElementsByTagName("Parameter");
							for (int k = 0; k < paramList.getLength(); k++) {
								Element param = (Element) paramList.item(k);
								if ("port".equals(param.getAttribute("name"))) {
									return param.getAttribute("value");
								}
							}
						}
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	/**
	 * Validates a CSS property of an element located by XPath against an expected
	 * value. Supports HEX to RGB conversion for color properties.
	 *
	 * @param page          Playwright Page instance
	 * @param xpath         XPath of the element
	 * @param property      CSS property name (e.g., "border-color", "color",
	 *                      "background-color")
	 * @param expectedValue Expected value (can be HEX like "#FF0000" or RGB like
	 *                      "rgb(255, 0, 0)")
	 * @return true if matches, false otherwise
	 */
	public boolean validateCssProperty(McdPage page, String xpath, String property, String expectedValue) {
		// Get computed CSS property value
		String actualValue = page.getByLocator(xpath)
				.evaluate("el => window.getComputedStyle(el)[\"" + property + "\"]").toString();

		// If expected value is HEX, convert to RGB
		if (expectedValue.startsWith("#")) {
			expectedValue = hexToRgb(expectedValue);
		}
        LoggerHelper.info("Actual: " + actualValue + " | Expected: " + expectedValue);
		return actualValue.contains(expectedValue);
	}

	// Convert HEX to RGB format
	private static String hexToRgb(String hex) {
		hex = hex.replace("#", "");
		int r = Integer.parseInt(hex.substring(0, 2), 16);
		int g = Integer.parseInt(hex.substring(2, 4), 16);
		int b = Integer.parseInt(hex.substring(4, 6), 16);
		return String.format("rgb(%d, %d, %d)", r, g, b);
	}

    public int generateFourDigitRandomNumber() {
        return 1000 + new java.util.Random().nextInt(9000);
    }
    public String getCurrentDateString() {
        java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("yyyyMMdd");
        return dateFormat.format(new java.util.Date());
    }

	public String replacePlaceholderValues(String configParamValue, String... paramValues) {
		String locatorTemplate = prop.getProperty(configParamValue);
		if (locatorTemplate == null) {
			LoggerHelper.error("No property found for key: " + configParamValue);
		}
		String finalLocator = locatorTemplate;
		for (int i = 0; i < paramValues.length; i++) {
			finalLocator = finalLocator.replace("{" + i + "}", paramValues[i]);
		}
		return finalLocator;
	}

	public static void strAssertEquals(String actualString, String expectedString, String message) {
		if (actualString.equals(expectedString)) {
			LoggerHelper.info(message);
		} else {
			LoggerHelper.error("Failed to " + message);
		}
	}

	/**
	 * Extracts the first integer (with optional sign) from the input string.
	 * Returns 0 if no valid integer is found.
	 * Examples:
	 * @param value the input string
	 * @return the first integer found, or 0 if none
	 */
	public int extractFirstInt(String value) {
		if (value == null || value.trim().isEmpty()) {
			return 0;
		}
		java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("[+-]?\\d+").matcher(value);
		if (matcher.find()) {
			return Integer.parseInt(matcher.group());
		}
		return 0;
	}


    /**
     * Extracts the numeric amount from a string containing currency text.
     *
     * This method:
     * 1. Removes everything except digits, decimal point, + or - symbols.
     *    Example: "Total: $5.00" → "5.00"
     * 2. Converts that cleaned numeric string into a BigDecimal (best for currency).
     *
     * It supports:
     * - Values like "$5.00", "Total: $0.00", "$123", "Amount: -$7.50"
     * - Zero values like "0", "0.00", "$0.00"
     *
     * @param value The full string containing the currency value.
     * @return BigDecimal representation of the extracted amount.
     */
    public BigDecimal extractDecimalValue(String value) {
        String numeric = value.replaceAll("[^0-9.\\-+]", "");
        return new BigDecimal(numeric);
    }

	public BigDecimal calculateTax(BigDecimal amount, BigDecimal taxRatePercent) {
		return calculatePrice(amount.multiply(taxRatePercent)
				.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP));
	}

	public BigDecimal calculatePrice(BigDecimal value) {
		return value.setScale(2, RoundingMode.HALF_UP);
	}

	/**
	 * Calculates the tax amount for a product with packaging based on product name and packaging type.
	 * The product price is automatically read from product-db.xml.
	 * This method performs the following steps:
	 * 1. Fetches the product code from names-db.xml using the product name
	 * 2. Reads product-db.xml to get the product price and tax information (tax code, entry, rule)
	 * 3. Reads store-db.xml to get the tax percentage for the tax ID
	 * 4. Applies the tax formula: (tax% / 100) / (1 + tax% / 100)
	 * 5. Calculates the base amount based on packaging type:
	 * - BYO: productPrice - packagingAmount
	 * - SingleUse/Reusable: productPrice + packagingFee
	 * 6. Multiplies the tax factor by the base amount to get the final tax amount
	 *
	 * @param productName   The product name to look up in names-db.xml (e.g., "Big Mac", "Side Salad")
	 * @param packagingType The packaging type ("BYO", "SingleUse", or "Reusable")
	 * @param tenderType    The tender type ("EATIN" or "TAKEOUT") to determine packaging fee and price code
	 * @param category      The product category (e.g., "Sandwich", "Drinks") for packaging fee lookup
	 * @return The calculated tax amount as BigDecimal (rounded to 2 decimal places), or null if calculation fails
	 */
	public BigDecimal calculateTaxWithPackaging(String productName, String packagingType, String tenderType, String category) {
		try {
			LoggerHelper.info("Calculating tax for productName=" + productName + ", packagingType=" + packagingType + ", tenderType=" + tenderType + ", category=" + category);

			// Step 1: Fetch product code from names-db.xml using product name
			String productCode = getProductCodeByDTName(productName);
			if (productCode == null || productCode.trim().isEmpty()) {
				LoggerHelper.error("Could not find product code for product name: " + productName);
				return null;
			}
			LoggerHelper.info("Product code from names-db.xml: " + productCode + " for product name: " + productName);

			// Step 2: Read product information (price and tax info) from product-db.xml
			BigDecimal productPrice = getProductPriceFromProductDb(productCode, tenderType);
			if (productPrice == null) {
				LoggerHelper.error("Could not find product price for product code: " + productCode);
				return null;
			}

			String taxEntry = getTaxEntryFromProductDb(productCode, tenderType);
			LoggerHelper.info("Product price from product-db.xml: " + productPrice);
			LoggerHelper.info("Tax entry from product-db.xml: " + taxEntry);

			// Step 3: Read tax percentage from store-db.xml
			BigDecimal taxPercentage = getTaxPercentageFromStoreDb(taxEntry);
			if (taxPercentage == null) {
				LoggerHelper.error("Could not find tax percentage for tax ID: " + taxEntry);
				return null;
			}

			LoggerHelper.info("Tax percentage from store-db.xml: " + taxPercentage + "%");

			// Step 4: Apply the tax formula: (tax% / 100) / (1 + tax% / 100)
			BigDecimal taxPercent = taxPercentage.divide(new BigDecimal("100"), 10, RoundingMode.HALF_UP);
			BigDecimal taxFactor = taxPercent.divide(BigDecimal.ONE.add(taxPercent), 10, RoundingMode.HALF_UP);

			LoggerHelper.info("Tax factor calculated: " + taxFactor);

			// Step 5: Calculate base amount based on packaging type
			BigDecimal baseAmount;
			BigDecimal packagingAmount = getPackagingFeePrice(packagingType, tenderType, category);

			if (packagingAmount == null) {
				LoggerHelper.error("Could not find packaging fee for packagingType=" + packagingType + ", tenderType=" + tenderType + ", category=" + category);
				return null;
			}

			if (isByoPackaging(packagingType)) {
				// BYO: productPrice - packagingAmount
				baseAmount = productPrice.subtract(packagingAmount);
				LoggerHelper.info("BYO packaging: baseAmount = productPrice - packagingAmount = " + productPrice + " - " + packagingAmount + " = " + baseAmount);
			} else {
				// SingleUse or Reusable: productPrice + packagingFee
				baseAmount = productPrice.add(packagingAmount);
				LoggerHelper.info("SingleUse/Reusable packaging: baseAmount = productPrice + packagingFee = " + productPrice + " + " + packagingAmount + " = " + baseAmount);
			}

			// Step 6: Calculate final tax amount
			BigDecimal taxAmount = taxFactor.multiply(baseAmount).setScale(2, RoundingMode.HALF_UP);

			LoggerHelper.info("Final tax amount calculated: " + taxAmount + " (taxFactor=" + taxFactor + " * baseAmount=" + baseAmount + ")");

			return taxAmount;

		} catch (Exception e) {
			LoggerHelper.error("Error calculating tax: " + e.getMessage());
			e.printStackTrace();
			return null;
		}
	}

	/**
	 * Retrieves product information (price and tax details) from product-db.xml for a given product code.
	 *
	 * @param productCode The product code to search for (e.g., "2037")
	 * @param tenderType  The tender type to determine which price to fetch ("EATIN" or "TAKEOUT")
	 * @return BigDecimal price, or null if not found
	 */
	private BigDecimal getProductPriceFromProductDb(String productCode, String tenderType) {
		String productDbPath = prop.getProperty("pos.product-db.path");
		if (productDbPath == null || productDbPath.trim().isEmpty()) {
			LoggerHelper.error("Property 'pos.product-db.path' not configured");
			return null;
		}

		File productDbFile = new File(productDbPath.trim());
		if (!productDbFile.exists()) {
			LoggerHelper.error("product-db.xml not found at: " + productDbPath);
			return null;
		}

		try {
			DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
			DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
			Document doc = dBuilder.parse(productDbFile);
			doc.getDocumentElement().normalize();

			// Try both uppercase and lowercase product tags
			NodeList productNodes = doc.getElementsByTagName("Product");
			if (productNodes.getLength() == 0) {
				productNodes = doc.getElementsByTagName("product");
			}

			for (int i = 0; i < productNodes.getLength(); i++) {
				Node node = productNodes.item(i);
				if (node.getNodeType() != Node.ELEMENT_NODE) {
					continue;
				}

				Element product = (Element) node;

				// Try both uppercase and lowercase ProductCode
				String code = getDirectChildText(product, "ProductCode");
				if (code == null || code.trim().isEmpty()) {
					code = getDirectChildText(product, "productcode");
				}

				if (productCode.equals(code)) {
					LoggerHelper.info("Found product " + productCode + " in product-db.xml");

					// Get price based on tender type (priceCode)
					String priceCode = resolvePriceCode(tenderType);
					BigDecimal price = getProductPriceFromXml(product, priceCode);
					if (price == null) {
						LoggerHelper.error("Could not find price for product code " + productCode + " with priceCode " + priceCode);
						return null;
					}

					return price;
				}
			}

			LoggerHelper.error("Product code not found in product-db.xml: " + productCode);
			return null;

		} catch (Exception e) {
			LoggerHelper.error("Error reading product-db.xml: " + e.getMessage());
			e.printStackTrace();
			return null;
		}
	}

	/**
	 * Retrieves tax entry ID from product-db.xml for a given product code.
	 *
	 * @param productCode The product code to search for (e.g., "2037")
	 * @param tenderType  The tender type to determine which price code to use ("EATIN" or "TAKEOUT")
	 * @return Tax entry ID as String, or "1" as default if not found
	 */
	private String getTaxEntryFromProductDb(String productCode, String tenderType) {
		String productDbPath = prop.getProperty("pos.product-db.path");
		if (productDbPath == null || productDbPath.trim().isEmpty()) {
			LoggerHelper.error("Property 'pos.product-db.path' not configured");
			return "1";
		}

		File productDbFile = new File(productDbPath.trim());
		if (!productDbFile.exists()) {
			LoggerHelper.error("product-db.xml not found at: " + productDbPath);
			return "1";
		}

		try {
			DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
			DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
			Document doc = dBuilder.parse(productDbFile);
			doc.getDocumentElement().normalize();

			// Try both uppercase and lowercase product tags
			NodeList productNodes = doc.getElementsByTagName("Product");
			if (productNodes.getLength() == 0) {
				productNodes = doc.getElementsByTagName("product");
			}

			for (int i = 0; i < productNodes.getLength(); i++) {
				Node node = productNodes.item(i);
				if (node.getNodeType() != Node.ELEMENT_NODE) {
					continue;
				}

				Element product = (Element) node;

				// Try both uppercase and lowercase ProductCode
				String code = getDirectChildText(product, "ProductCode");
				if (code == null || code.trim().isEmpty()) {
					code = getDirectChildText(product, "productcode");
				}

				if (productCode.equals(code)) {
					LoggerHelper.info("Found product " + productCode + " in product-db.xml for tax lookup");

					// Get price code
					String priceCode = resolvePriceCode(tenderType);

					// Get tax information - try multiple approaches
					String taxEntry = getTaxEntryFromProduct(product, priceCode);

					if (taxEntry == null || taxEntry.trim().isEmpty()) {
						LoggerHelper.warning("No tax information found in product-db.xml for product code: " + productCode + ". Using default tax entry: 1");
						return "1";
					}

					LoggerHelper.info("Tax entry: " + taxEntry);
					return taxEntry;
				}
			}

			LoggerHelper.error("Product code not found in product-db.xml: " + productCode);
			return "1";

		} catch (Exception e) {
			LoggerHelper.error("Error reading product-db.xml: " + e.getMessage());
			e.printStackTrace();
			return "1";
		}
	}

	/**
	 * Extracts tax entry from a product element, trying multiple locations.
	 */
	private String getTaxEntryFromProduct(Element product, String priceCode) {
		String taxEntry = null;

		// Approach 1: Tax as direct child of PriceTag (uppercase)
		Element priceTag = getFirstDirectChildElement(product, "PriceTag");
		if (priceTag != null) {
			Element tax = getFirstDirectChildElement(priceTag, "Tax");
			if (tax != null) {
				taxEntry = extractTaxEntryFromElement(tax);
				if (taxEntry != null) {
					LoggerHelper.info("Found tax info in PriceTag/Tax (uppercase)");
					return taxEntry;
				}
			}
		}

		// Approach 2: tax as direct child of pricetag (lowercase)
		priceTag = getFirstDirectChildElement(product, "pricetag");
		if (priceTag != null) {
			Element tax = getFirstDirectChildElement(priceTag, "tax");
			if (tax != null) {
				taxEntry = extractTaxEntryFromElement(tax);
				if (taxEntry != null) {
					LoggerHelper.info("Found tax info in pricetag/tax (lowercase)");
					return taxEntry;
				}
			}
		}

		// Approach 3: tax inside pricing elements
		taxEntry = getTaxEntryFromPricingElements(product, priceCode);
		if (taxEntry != null) {
			return taxEntry;
		}
		return null;
	}

	/**
	 * Extracts tax entry from a tax element's attributes.
	 */
	private String extractTaxEntryFromElement(Element taxElement) {
		String entry = taxElement.getAttribute("entry");

		// If attributes are empty, try text content
		if ((entry == null || entry.trim().isEmpty()) && taxElement.getTextContent() != null) {
			entry = taxElement.getTextContent().trim();
		}

		// Only return if we have a valid entry
		if (entry != null && !entry.trim().isEmpty()) {
			return entry.trim();
		}
		return null;
	}

	/**
	 * Searches for tax entry inside pricing elements.
	 */
	private String getTaxEntryFromPricingElements(Element product, String priceCode) {
		// Try uppercase PriceList first
		Element priceList = getFirstDirectChildElement(product, "PriceList");
		if (priceList == null) {
			priceList = getFirstDirectChildElement(product, "pricelist");
		}

		if (priceList == null) {
			return null;
		}

		// Try uppercase then lowercase pricing tags
		NodeList pricingNodes = priceList.getElementsByTagName("Pricing");
		if (pricingNodes.getLength() == 0) {
			pricingNodes = priceList.getElementsByTagName("pricing");
		}

		for (int i = 0; i < pricingNodes.getLength(); i++) {
			Node pricingNode = pricingNodes.item(i);
			if (pricingNode.getNodeType() != Node.ELEMENT_NODE) {
				continue;
			}

			Element pricing = (Element) pricingNode;
			String currentPriceCode = pricing.getAttribute("priceCode");

			// Check first pricing element or matching priceCode
			if (i == 0 || currentPriceCode.equalsIgnoreCase(priceCode)) {
				// Try uppercase Tax first
				Element tax = getFirstDirectChildElement(pricing, "Tax");
				if (tax == null) {
					tax = getFirstDirectChildElement(pricing, "tax");
				}

				if (tax != null) {
					String taxEntry = extractTaxEntryFromElement(tax);
					if (taxEntry != null) {
						return taxEntry;
					}
				}
				// If matched priceCode but no tax, stop searching
				if (currentPriceCode.equalsIgnoreCase(priceCode)) {
					break;
				}
			}
		}

		return null;
	}

	/**
	 * Extracts the product price from the Product element based on priceCode.
	 */
	private BigDecimal getProductPriceFromXml(Element product, String priceCode) {
		// Try uppercase PriceList first
		Element priceList = getFirstDirectChildElement(product, "PriceList");
		if (priceList == null) {
			priceList = getFirstDirectChildElement(product, "pricelist");
		}

		if (priceList == null) {
			return null;
		}
		// Try uppercase Pricing first
		NodeList pricingNodes = priceList.getElementsByTagName("Pricing");
		if (pricingNodes.getLength() == 0) {
			pricingNodes = priceList.getElementsByTagName("pricing");
		}

		for (int i = 0; i < pricingNodes.getLength(); i++) {
			Node pricingNode = pricingNodes.item(i);
			if (pricingNode.getNodeType() != Node.ELEMENT_NODE) {
				continue;
			}

			Element pricingElement = (Element) pricingNode;
			String code = pricingElement.getAttribute("priceCode");

			if (priceCode.equalsIgnoreCase(code)) {
				// Try uppercase Price first
				String priceValue = getDirectChildText(pricingElement, "Price");
				if (priceValue == null || priceValue.isEmpty()) {
					priceValue = getDirectChildText(pricingElement, "price");
				}

				if (priceValue != null && !priceValue.isEmpty()) {
					try {
						return new BigDecimal(priceValue.trim());
					} catch (NumberFormatException e) {
						LoggerHelper.error("Invalid price format: " + priceValue);
						return null;
					}
				}
			}
		}
		return null;
	}

	/**
	 * Resolves the price code to use based on tender type.
	 */
	private String resolvePriceCode(String tenderType) {
		if (tenderType == null || tenderType.trim().isEmpty()) {
			return "TAKEOUT";
		}
		String normalized = tenderType.trim().toUpperCase();

		switch (normalized) {
			case "EATIN":
			case "EAT_IN":
			case "DINE_IN":
				return "EATIN";
			case "TAKEOUT":
			case "TAKE_OUT":
			case "PICKUP":
				return "TAKEOUT";
			default:
				LoggerHelper.warning("Unknown tender type: " + tenderType + ", defaulting to TAKEOUT");
				return "TAKEOUT";
		}
	}

	/**
	 * Retrieves tax percentage from store-db.xml for a given tax ID.
	 */
	private BigDecimal getTaxPercentageFromStoreDb(String taxId) {
		String storeDbPath = prop.getProperty("pos.store-db.path");
		if (storeDbPath == null || storeDbPath.trim().isEmpty()) {
			LoggerHelper.error("Property 'pos.store-db.path' not configured");
			return null;
		}

		File storeDbFile = new File(storeDbPath.trim());
		if (!storeDbFile.exists()) {
			LoggerHelper.error("store-db.xml not found at: " + storeDbPath);
			return null;
		}

		try {
			DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
			DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
			Document doc = dBuilder.parse(storeDbFile);
			doc.getDocumentElement().normalize();

			// Try multiple tag names for tax entries
			NodeList taxNodes = doc.getElementsByTagName("TaxType");
			if (taxNodes.getLength() == 0) {
				taxNodes = doc.getElementsByTagName("taxtype");
			}

			// Second try: Tax (old format)
			if (taxNodes.getLength() == 0) {
				taxNodes = doc.getElementsByTagName("Tax");
			}
			if (taxNodes.getLength() == 0) {
				taxNodes = doc.getElementsByTagName("tax");
			}

			for (int i = 0; i < taxNodes.getLength(); i++) {
				Node node = taxNodes.item(i);
				if (node.getNodeType() != Node.ELEMENT_NODE) {
					continue;
				}

				Element taxElement = (Element) node;
				String id = null;
				String percentageStr = null;

				// Try to get TaxId and TaxRate from child elements (new format)
				String taxIdFromChild = getDirectChildText(taxElement, "TaxId");
				if (taxIdFromChild == null || taxIdFromChild.trim().isEmpty()) {
					taxIdFromChild = getDirectChildText(taxElement, "taxid");
				}

				if (taxIdFromChild != null && !taxIdFromChild.trim().isEmpty()) {
					// New format: TaxId and TaxRate are child elements
					id = taxIdFromChild;

					// Get TaxRate from child element
					percentageStr = getDirectChildText(taxElement, "TaxRate");
					if (percentageStr == null || percentageStr.trim().isEmpty()) {
						percentageStr = getDirectChildText(taxElement, "taxrate");
					}
					if (percentageStr == null || percentageStr.trim().isEmpty()) {
						percentageStr = getDirectChildText(taxElement, "TaxPercentage");
					}
				} else {
					// Old format: try attributes
					id = taxElement.getAttribute("taxid");
					if (id == null || id.trim().isEmpty()) {
						id = taxElement.getAttribute("taxId");
					}
					if (id == null || id.trim().isEmpty()) {
						id = taxElement.getAttribute("id");
					}
					if (id == null || id.trim().isEmpty()) {
						id = taxElement.getAttribute("entry");
					}

					// Try multiple attribute names for percentage
					percentageStr = taxElement.getAttribute("percentage");
					if (percentageStr == null || percentageStr.trim().isEmpty()) {
						percentageStr = taxElement.getAttribute("rate");
					}
					if (percentageStr == null || percentageStr.trim().isEmpty()) {
						percentageStr = taxElement.getAttribute("value");
					}
				}

				// Trim both values for comparison
				String trimmedId = (id != null) ? id.trim() : "";
				String trimmedTaxId = (taxId != null) ? taxId.trim() : "";

				if (trimmedTaxId.equals(trimmedId)) {
					if (percentageStr != null && !percentageStr.trim().isEmpty()) {
						LoggerHelper.info("Found tax rate in store-db.xml: " + percentageStr + "% for tax ID: " + taxId);
						return new BigDecimal(percentageStr.trim());
					} else {
						LoggerHelper.error("Tax element found for ID " + taxId + " but no rate/percentage value");
					}
				}
			}

			LoggerHelper.error("Tax ID not found in store-db.xml: " + taxId);
			LoggerHelper.info("Total tax elements found in store-db.xml: " + taxNodes.getLength());

			return null;

		} catch (Exception e) {
			LoggerHelper.error("Error reading store-db.xml: " + e.getMessage());
			e.printStackTrace();
			return null;
		}
	}

	/**
	 * Determines if the packaging type is BYO (Bring Your Own).
	 * Checks if the packaging type string contains any of the BYO-related keywords:
	 * "BYO", "BRING", "OWN BOX", or "OWNBOX" (case-insensitive).
	 *
	 * @param packagingType the packaging type string to check
	 * @return true if the packaging type is BYO-related, false otherwise
	 */
	public boolean isByoPackaging(String packagingType) {
		if (packagingType == null) {
			return false;
		}
		String normalized = packagingType.trim().toUpperCase();
		return normalized.contains("BYO") || normalized.contains("BRING") || normalized.contains("OWN BOX") || normalized.contains("OWNBOX");
	}

}

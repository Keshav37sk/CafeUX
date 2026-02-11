package FOEHelperMethods;

import java.io.FileNotFoundException;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

/**
 * Helper class for FOE methods, specifically for storing orders from staging.
 * This class reads an XML file, encodes it in Base64, and then enciphers the Base64 string
 * before sending it to a specified FOE method.
 */
public class FOEMethodHelper {
    /**
     * A dictionary for enciphering characters.
     * Maps each character to its enciphered counterpart.
     */
    private final Map<Character, Character> encipherDict = createEncipherDict();

    private static String lastShortCode;
    public static String getLastShortCode() {
        return lastShortCode;
    }

    /**
     * Stores an order from staging by reading the XML file, encoding it in Base64,
     * enciphering the Base64 string, and sending it to the FOE method.
     * @throws IOException If there is an error reading the XML file.
     * @throws InterruptedException If the thread is interrupted while sending the request.
     */
    public void storeOrderFromStaging() throws IOException, InterruptedException {
        String xmlFileName= "ProdInfo.xml";
        updateProdInfoXML(xmlFileName);
        processFoeMethod("DoFoeStoreStaging", xmlFileName);
    }

    /**
     * Transfers an order from staging by reading the XML file, encoding it in Base64,
     * enciphering the Base64 string, and sending it to the FOE method.
     * @throws IOException If there is an error reading the XML file.
     * @throws InterruptedException If the thread is interrupted while sending the request.
     */
    public void transferOrderFromStaging() throws IOException, InterruptedException {
        processFoeMethod("TransferFromStaging", "Transfer_Order.xml");
    }

    /**
     * Processes a FOE method by reading the specified XML file, encoding it in Base64,
     * enciphering the Base64 string, and sending it to the FOE request helper.
     * @param methodName The name of the FOE method to be called.
     * @param xmlFileName The name of the XML file to read from resources.
     * @throws IOException If there is an error reading the XML file.
     * @throws InterruptedException If the thread is interrupted while sending the request.
     */
    private void processFoeMethod(String methodName, String xmlFileName) throws IOException, InterruptedException {
        String normalOrderData;
        // Read the XML file from resources/ProdInfoXmls
        String resourcePath = "ProdInfoXmls/" + xmlFileName;
        try (InputStream inputStream = FOEMethodHelper.class.getClassLoader().getResourceAsStream(resourcePath)) {
            System.out.println("inputStream: " + inputStream);
            if (inputStream == null) {
                throw new FileNotFoundException("File not found in resources: " + resourcePath);
            }
            normalOrderData = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        }

        // encode the XML data in Base64
        String base64EncodedData = Base64.getEncoder()
                .encodeToString(normalOrderData.getBytes(StandardCharsets.UTF_8))
                .replaceAll("\\s+", "");

        // Encipher the Base64 encoded data
        String encipheredData = encipherBase64(base64EncodedData);

        System.out.println("Enciphered Base64 Data:\n" + encipheredData);

        // Send the enciphered data to the FOE request helper
        FOERequestHelper.sendFoeRequest(methodName, encipheredData);
    }

    /**
     * Creates a dictionary for enciphering characters.
     * Each character is mapped to its enciphered counterpart.
     * @return A map containing the character enciphering pairs.
     */
    private Map<Character, Character> createEncipherDict() {
        Map<Character, Character> map = new HashMap<>();
        String[][] pairs = {
                {"!", "!"}, {"\"", "\""}, {"#", "#"}, {"$", "$"}, {"%", "%"}, {"&", "&"},
                {"'", "'"}, {"(", "("}, {")", ")"}, {"*", "*"}, {"+", "+"}, {",", ","},
                {"-", "-"}, {".", "."}, {"/", "/"}, {"0", "0"}, {"1", "1"}, {"2", "2"},
                {"3", "3"}, {"4", "4"}, {"5", "5"}, {"6", "6"}, {"7", "7"}, {"8", "8"},
                {"9", "9"}, {":", ":"}, {";", ";"}, {"<", "<"}, {"=", "="}, {">", ">"},
                {"?", "?"}, {"@", "e"}, {"A", "J"}, {"B", "c"}, {"C", "Z"}, {"D", "b"},
                {"E", "u"}, {"F", "P"}, {"G", "W"}, {"H", "s"}, {"I", "C"}, {"J", "w"},
                {"K", "g"}, {"L", "`"}, {"M", "I"}, {"N", "G"}, {"O", "D"}, {"P", "]"},
                {"Q", "O"}, {"R", "S"}, {"S", "@"}, {"T", "x"}, {"U", "M"}, {"V", "K"},
                {"W", "A"}, {"X", "^"}, {"Y", "Q"}, {"Z", "d"}, {"[", "["}, {"\\", "k"},
                {"]", "t"}, {"^", "m"}, {"_", "F"}, {"`", "j"}, {"a", "Y"}, {"b", "q"},
                {"c", "n"}, {"d", "U"}, {"e", "v"}, {"f", "z"}, {"g", "r"}, {"h", "_"},
                {"i", "h"}, {"j", "R"}, {"k", "H"}, {"l", "B"}, {"m", "X"}, {"n", "T"},
                {"o", "f"}, {"p", "N"}, {"q", "E"}, {"r", "y"}, {"s", "p"}, {"t", "\\"},
                {"u", "l"}, {"v", "V"}, {"w", "L"}, {"x", "o"}, {"y", "i"}, {"z", "a"},
                {"{", "{"}, {"|", "|"}, {"}", "}"}, {"~", "~"}
        };
        for (String[] pair : pairs) {
            map.put(pair[0].charAt(0), pair[1].charAt(0));
        }
        return map;
    }

    /**
     * Enciphers the Base64 encoded string using the predefined character mapping.
     * @param base64 The Base64 encoded string to be enciphered.
     * @return The enciphered string.
     */
    private String encipherBase64(String base64) {
        StringBuilder result = new StringBuilder();
        for (char ch : base64.toCharArray()) {
            result.append(encipherDict.getOrDefault(ch, ch));
        }
        return result.toString();
    }

    public void updateProdInfoXML(String xmlFileName) throws IOException {
        String xmlFilePath = resolveXmlFilePath(xmlFileName);
        updateShortCode(xmlFilePath);
        updateSaleDate(xmlFilePath);
    }

    private String resolveXmlFilePath(String xmlFileName) {
        // Resolves the XML file path using getClassLoader
        String resourcePath = "ProdInfoXmls/" + xmlFileName;
        java.net.URL url = FOEMethodHelper.class.getClassLoader().getResource(resourcePath);
        if (url == null) {
            throw new RuntimeException("Resource not found: " + resourcePath);
        }
        return new File(url.getPath()).getAbsolutePath();
    }

    public String updateShortCode(String xmlFilePath) throws IOException {
        // Only use DocumentBuilderFactory for XML parsing
        helperMethods.CommonUtils utils = new helperMethods.CommonUtils(new java.util.Properties());
        String randomKey = String.valueOf(utils.generateFourDigitRandomNumber());
        lastShortCode = randomKey;
        System.out.println("Generated shortCode: " + randomKey); // Debug line
        try {
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(new File(xmlFilePath));
            doc.getDocumentElement().normalize();

            NodeList orderNodes = doc.getElementsByTagName("Order");
            if (orderNodes.getLength() == 0) {
                throw new IOException("<Order> block not found in XML");
            }
            Element orderElement = (Element) orderNodes.item(0);
            orderElement.setAttribute("shortCode", randomKey);

            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            DOMSource source = new DOMSource(doc);
            StreamResult result = new StreamResult(new File(xmlFilePath));
            transformer.transform(source, result);
        } catch (Exception e) {
            throw new IOException("Failed to update shortCode in XML: " + e.getMessage(), e);
        }
        return randomKey;
    }

    public  String updateSaleDate(String xmlFilePath) throws IOException {

        helperMethods.CommonUtils utils = new helperMethods.CommonUtils(new java.util.Properties());
        String currentDate = String.valueOf(utils.getCurrentDateString());

        try {
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(xmlFilePath);
            doc.getDocumentElement().normalize();

            NodeList orderNodes = doc.getElementsByTagName("Order");
            if (orderNodes.getLength() == 0) {
                throw new IOException("<Order> block not found in XML");
            }
            Element orderElement = (Element) orderNodes.item(0);
            orderElement.setAttribute("saleDate", currentDate);
            orderElement.setAttribute("businessDate", currentDate);

            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            DOMSource source = new DOMSource(doc);
            StreamResult result = new StreamResult(xmlFilePath);
            transformer.transform(source, result);
        } catch (Exception e) {
            throw new IOException("Failed to update saleDate in XML: " + e.getMessage(), e);
        }
        return currentDate;
    }
//    public  void main(String[] args) {
//        try {
//            storeOrderFromStaging();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
}
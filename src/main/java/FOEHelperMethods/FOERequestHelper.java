package FOEHelperMethods;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.apache.commons.text.StringEscapeUtils;
import org.xml.sax.InputSource;

public class FOERequestHelper {
    /**
     * Sends a FOE request to the local server with the specified method and encoded data.
     * @param FOEMethod   The FOE method to be called.
     * @param encodedData The data to be sent, encoded as required.
     * @throws IOException          If an I/O error occurs during the request.
     * @throws InterruptedException If the thread is interrupted while waiting.
     */
    public static void sendFoeRequest(String FOEMethod, String encodedData) throws IOException, InterruptedException {
        int maxRetries = 5;
        int attempt = 0;
        // Validate inputs
        if (FOEMethod == null || FOEMethod.isEmpty()) {
            throw new IllegalArgumentException("FOE Method cannot be null or empty.");
        }
        //Read the XML template file
        String xmlTemplate = loadXmlFile("FoeRequest.xml");
        if (xmlTemplate.isEmpty()) {
            throw new FileNotFoundException("XML template file not found or is empty.");
        }

        // Set the body values in the XML template
        String body = setBodyValues(xmlTemplate, FOEMethod, encodedData);
        System.out.println("Request Body:\n---\n" + body + "\n---");
        if (!isValidXml(body)) {
            System.err.println("Invalid XML format in request body.");
            return;
        }

        // Send the request with retries
        while (attempt < maxRetries) {
            attempt++;

            HttpURLConnection connection = (HttpURLConnection) new URL("http://localhost:8088/RPC2").openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "text/xml; charset=utf-8");
            connection.setDoOutput(true);

            try (OutputStream os = connection.getOutputStream();
                 OutputStreamWriter writer = new OutputStreamWriter(os, StandardCharsets.UTF_8)) {
                if (!isValidXml(body)) {
                    return;
                }
                writer.write(StringEscapeUtils.unescapeXml(body));
                writer.flush();
            }

            int responseCode = connection.getResponseCode();
            String responseBody = readResponse(connection);

            System.out.println("Response Code: " + responseCode);
            System.out.println("Response Body:\n" + responseBody);

            if (responseCode == 200 && !responseBody.contains("<fault>")) {
                return;
            } else if (attempt < maxRetries) {
                System.out.println("Retrying request, attempt " + attempt);
                String newToken = String.valueOf(new Random().nextInt(90000000) + 10000000);
                body = String.format(xmlTemplate, newToken, encodedData);
                Thread.sleep(1000);
            }
        }

    }

    /**
     * Enciphers the Base64 encoded data using a predefined character mapping.
     * @param fileName The Base64 encoded data to be enciphered.
     * @return The enciphered string.
     */
    private static String loadXmlFile(String fileName) throws IOException {
        // Load from resources/ProdInfoXmls dynamically using the class loader
        String resourcePath = "/ProdInfoXmls/" + fileName;
        InputStream inputStream = FOERequestHelper.class.getResourceAsStream(resourcePath);
        if (inputStream == null) {
            throw new FileNotFoundException("Resource not found: " + resourcePath);
        }
        try (inputStream) {
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8).trim();
        }
    }

    /**
     * Enciphers the Base64 encoded data using a predefined character mapping.
     * @return The enciphered string.
     */
    private static String setBodyValues(String bodyTemplate, String foeMethod, String encipheredData) {
        int token = new Random().nextInt(90000000) + 10000000;
        System.out.println("Generated Token: " + token);

        return bodyTemplate
                .replace("{METHOD}", foeMethod)
                .replace("{TOKEN}", String.valueOf(token))
                .replace("{DATA}", encipheredData.replaceAll("\\r|\\n", ""));
    }

    /**
     * Validates if the given XML content is well-formed.
     * @param xmlContent The XML content to validate.
     * @return true if the XML is valid, false otherwise.
     */
    public static boolean isValidXml(String xmlContent) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            builder.parse(new InputSource(new StringReader(xmlContent)));
            return true;
        } catch (Exception e) {
            System.err.println("XML Validation Error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Reads the response from the HttpURLConnection.
     * @param connection The HttpURLConnection to read the response from.
     * @return The response body as a String.
     * @throws IOException If an I/O error occurs while reading the response.
     */
    public static String readResponse(HttpURLConnection connection) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line).append("\n");
            }
            return response.toString().trim();
        }
    }
}

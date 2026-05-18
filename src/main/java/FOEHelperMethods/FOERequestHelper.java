package FOEHelperMethods;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import java.util.logging.Logger;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import helperMethods.LoggerHelper;
import org.apache.commons.text.StringEscapeUtils;
import org.xml.sax.InputSource;

public class FOERequestHelper {
    private static String CASHLESS_SWIPE_URL = "http://localhost:8814/cashless/swipe";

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
            LoggerHelper.error("FOE Method cannot be null or empty.");
        }
        //Read the XML template file
        String xmlTemplate = loadXmlFile("FoeRequest.xml");
        if (xmlTemplate.isEmpty()) {
            LoggerHelper.error("XML template file not found or is empty.");
        }

        // Set the body values in the XML template
        String body = setBodyValues(xmlTemplate, FOEMethod, encodedData);
        LoggerHelper.info("Request Body:\n---\n" + body + "\n---");
        if (!isValidXml(body)) {
            LoggerHelper.error("Invalid XML format in request body.");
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

            LoggerHelper.info( "Response Code: " + responseCode);
            LoggerHelper.info("Response Body:\n" + responseBody);

            if (responseCode == 200 && !responseBody.contains("<fault>")) {
                return;
            } else if (attempt < maxRetries) {
                LoggerHelper.info("Retrying request, attempt " + attempt);
                String newToken = String.valueOf(new Random().nextInt(90000000) + 10000000);
                body = String.format(xmlTemplate, newToken, encodedData);
                Thread.sleep(1000);
            }
        }

    }

    /**
     * Sends a cashless swipe response with only Approved or Decline as valid values.
     * @param message Approved or Decline (case-insensitive).
     */
    public static void sendCashlessSwipe(String message,String nodeName) {
        if ("FC".equalsIgnoreCase(nodeName)) {
            CASHLESS_SWIPE_URL = "http://localhost:8801/cashless/swipe";
        }

        if (message == null) {
            LoggerHelper.error("Message cannot be null. Use Approved or Decline.");
            return;
        }

        String normalizedMessage = message.trim();
        if ("approved".equalsIgnoreCase(normalizedMessage)) {
            normalizedMessage = "Approved";
        } else if ("decline".equalsIgnoreCase(normalizedMessage)) {
            normalizedMessage = "Decline";
        } else {
            LoggerHelper.error("Invalid message. Use Approved or Decline.");
            return;
        }

        try {
            String requestBody = "{\"Message\":\"" + normalizedMessage + "\"}";

            HttpURLConnection connection = (HttpURLConnection) new URL(CASHLESS_SWIPE_URL).openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setDoOutput(true);

            try (OutputStream os = connection.getOutputStream()) {
                os.write(requestBody.getBytes(StandardCharsets.UTF_8));
            }

            int responseCode = connection.getResponseCode();
            String responseBody = readHttpResponse(connection, responseCode);
            LoggerHelper.info("Cashless swipe response code: " + responseCode);
            LoggerHelper.info("Cashless swipe response body: " + responseBody);

            if (responseBody.toLowerCase().contains("no active transaction")) {
                LoggerHelper.info("No active transaction yet. Retrying cashless swipe once...");
                Thread.sleep(500);

                HttpURLConnection retryConnection = (HttpURLConnection) new URL(CASHLESS_SWIPE_URL).openConnection();
                retryConnection.setRequestMethod("POST");
                retryConnection.setRequestProperty("Content-Type", "application/json");
                retryConnection.setDoOutput(true);

                try (OutputStream os = retryConnection.getOutputStream()) {
                    os.write(requestBody.getBytes(StandardCharsets.UTF_8));
                }

                int retryResponseCode = retryConnection.getResponseCode();
                String retryResponseBody = readHttpResponse(retryConnection, retryResponseCode);
                LoggerHelper.info("Cashless swipe retry response code: " + retryResponseCode);
                LoggerHelper.info("Cashless swipe retry response body: " + retryResponseBody);
            }
        } catch (IOException e) {
            LoggerHelper.error("Failed to send cashless swipe request: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LoggerHelper.error("Cashless swipe wait interrupted: " + e.getMessage());
        }
    }

    private static String readHttpResponse(HttpURLConnection connection, int responseCode) throws IOException {
        InputStream responseStream = responseCode >= 200 && responseCode < 300
                ? connection.getInputStream()
                : connection.getErrorStream();

        if (responseStream == null) {
            return "";
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(responseStream, StandardCharsets.UTF_8))) {
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line).append("\n");
            }
            return response.toString().trim();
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
            LoggerHelper.error("Resource not found: " + resourcePath);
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
            LoggerHelper.error("XML Validation Error: " + e.getMessage());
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

    public static void sendGiftCardApprovedRequest(String nodeName) {
        String requestBody = "{\"Message\" : \"Approved\",\n \"Cardtype\": \"giftcard\"}";
        try {
            if (nodeName.equals("FC")) {
                CASHLESS_SWIPE_URL = "http://localhost:8801/cashless/swipe";
            }

            HttpURLConnection connection = (HttpURLConnection) new URL(CASHLESS_SWIPE_URL).openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setDoOutput(true);

            try (OutputStream os = connection.getOutputStream()) {
                os.write(requestBody.getBytes(StandardCharsets.UTF_8));
            }

            int responseCode = connection.getResponseCode();
            String responseBody = readHttpResponse(connection, responseCode);
            LoggerHelper.info("Giftcard swipe response code: " + responseCode);
            LoggerHelper.info("Giftcard swipe response body: " + responseBody);

            if (responseBody.toLowerCase().contains("no active transaction")) {
                LoggerHelper.info("No active transaction yet. Retrying giftcard swipe once...");
                Thread.sleep(500);

                HttpURLConnection retryConnection = (HttpURLConnection) new URL(CASHLESS_SWIPE_URL).openConnection();
                retryConnection.setRequestMethod("POST");
                retryConnection.setRequestProperty("Content-Type", "application/json");
                retryConnection.setDoOutput(true);

                try (OutputStream os = retryConnection.getOutputStream()) {
                    os.write(requestBody.getBytes(StandardCharsets.UTF_8));
                }

                int retryResponseCode = retryConnection.getResponseCode();
                String retryResponseBody = readHttpResponse(retryConnection, retryResponseCode);
                LoggerHelper.info("Giftcard swipe retry response code: " + retryResponseCode);
                LoggerHelper.info("Giftcard swipe retry response body: " + retryResponseBody);
            }
        } catch (IOException e) {
            LoggerHelper.error("Failed to send giftcard swipe request: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LoggerHelper.error("Giftcard swipe wait interrupted: " + e.getMessage());
        }
    }

    public static void sendGiftCardPartialPaymentApprovedRequest(String nodeName, String discountAmount) {
        String requestBody = "{\"Message\":\"Approved\",\"Cardtype\":\"giftcard\",\"Amount\":\"" + discountAmount + "\"}";
        try {
            if ("FC".equalsIgnoreCase(nodeName)) {
                CASHLESS_SWIPE_URL = "http://localhost:8801/cashless/swipe";
            }

            HttpURLConnection connection = (HttpURLConnection) new URL(CASHLESS_SWIPE_URL).openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setDoOutput(true);

            try (OutputStream os = connection.getOutputStream()) {
                os.write(requestBody.getBytes(StandardCharsets.UTF_8));
            }

            int responseCode = connection.getResponseCode();
            String responseBody = readHttpResponse(connection, responseCode);
            LoggerHelper.info("Giftcard partial payment response code: " + responseCode);
            LoggerHelper.info("Giftcard partial payment response body: " + responseBody);

            if (responseBody.toLowerCase().contains("no active transaction")) {
                LoggerHelper.info("No active transaction yet. Retrying giftcard partial payment once...");
                Thread.sleep(500);

                HttpURLConnection retryConnection = (HttpURLConnection) new URL(CASHLESS_SWIPE_URL).openConnection();
                retryConnection.setRequestMethod("POST");
                retryConnection.setRequestProperty("Content-Type", "application/json");
                retryConnection.setDoOutput(true);

                try (OutputStream os = retryConnection.getOutputStream()) {
                    os.write(requestBody.getBytes(StandardCharsets.UTF_8));
                }

                int retryResponseCode = retryConnection.getResponseCode();
                String retryResponseBody = readHttpResponse(retryConnection, retryResponseCode);
                LoggerHelper.info("Giftcard partial payment retry response code: " + retryResponseCode);
                LoggerHelper.info("Giftcard partial payment retry response body: " + retryResponseBody);
            }
        } catch (IOException e) {
            LoggerHelper.error("Failed to send giftcard partial payment request: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LoggerHelper.error("Giftcard partial payment wait interrupted: " + e.getMessage());
        }
    }
}
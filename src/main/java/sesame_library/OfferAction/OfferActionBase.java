package sesame_library.OfferAction;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import helperMethods.LoggerHelper;
import org.mockserver.client.MockServerClient;
import org.mockserver.integration.ClientAndServer;
import org.mockserver.model.HttpRequest;
import org.mockserver.model.HttpResponse;
import org.mockserver.model.MediaType;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Manages the creation and activation of offer mocks for testing using MockServer.
 * This is the Java translation of cypost's OfferActions.ts, using the standard
 * Java MockServer library to serve mock responses for loyalty/offer endpoints.
 */
public class OfferActionBase {

    private static final int MOCK_SERVER_PORT = 8195;
    private static final int MAX_START_ATTEMPTS = 3;
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private ClientAndServer mockServer;
    private MockServerClient mockServerClient;

    private String lastOfferCustomerName;
    private String lastOfferCustomerLastName;
    private String lastOfferCustomerEmail;
    private String lastOfferDescription;
    private String customerId;
    private int customerType;
    private String customerDcsId;
    private String customerHashDcsId;
    private String cardType;
    private String cardLastFour;
    private String expirationDate;
    private final String loyaltyLabel = "MyMcDonald's";
    private final Map<String, String> promotionIds = new HashMap<>();

    private static final Map<String, String> MARKET_LANGUAGES = Map.of(
            "CA", "en-CA",
            "US", "en-US",
            "AU", "en-AU",
            "UK", "en-UK",
            "PT", "pt-PT",
            "DE", "de-DE"
    );

    private final Random random = new Random();

    /**
     * Enables the offer mock by configuring MockServer expectations based on the provided data.
     *
     * @param offerMock The object containing all data for the offer mock.
     */
    public void enableOfferMockFor(OfferMockData offerMock) {
        LoggerHelper.info("Offer Actions: Setting up mock server expectations");

        cardType = randomArrayElement(new String[]{"Visa", "MasterCard"});
        cardLastFour = generateNumericString(4);
        int expMonth = random.nextInt(12) + 1;
        int expYear = Calendar.getInstance().get(Calendar.YEAR) + random.nextInt(3) + 1;
        expirationDate = String.format("%02d/%02d", expMonth, expYear % 100);

        List<Integer> tokens = new ArrayList<>();
        offerMock = verifyParameters(offerMock);

        for (OfferMainData mainData : offerMock.getOfferMainData()) {
            int token = getToken();
            tokens.add(token);
            promotionIds.put(mainData.getPromotionCode(), String.valueOf(token));
        }

        resetMockExpectations();
        configureExpectations(offerMock, tokens);
        LoggerHelper.info("Offer Actions: Mock server expectations configured successfully");
    }

    /**
     * Starts the MockServer instance with retry logic.
     */
    public void startMockServer() {
        for (int attempt = 1; attempt <= MAX_START_ATTEMPTS; attempt++) {
            try {
                LoggerHelper.info("Attempting to start mock server (Attempt " + attempt + "/" + MAX_START_ATTEMPTS + ")");
                mockServer = ClientAndServer.startClientAndServer(MOCK_SERVER_PORT);
                mockServerClient = new MockServerClient("localhost", MOCK_SERVER_PORT);
                LoggerHelper.info("Mock server is running on port " + MOCK_SERVER_PORT);
                return;
            } catch (Exception e) {
                LoggerHelper.error("Mock server start failed: " + e.getMessage());
                if (attempt < MAX_START_ATTEMPTS) {
                    LoggerHelper.info("Retrying... (" + (MAX_START_ATTEMPTS - attempt) + " attempts left)");
                    try {
                        Thread.sleep(2000);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
        }
        throw new RuntimeException("Mock server failed to start after " + MAX_START_ATTEMPTS + " attempts.");
    }

    /**
     * Stops the MockServer instance.
     */
    public void stopMockServer() {
        LoggerHelper.info("Stopping mock server...");
        if (mockServer != null && mockServer.isRunning()) {
            mockServer.stop();
            LoggerHelper.info("Mock server stopped successfully.");
        }
    }

    /**
     * Gets the offer name for a given promotion code from the promotions JSON.
     *
     * @param promotionCode The promotion code.
     * @return The name of the offer.
     */
    public String getOfferName(String promotionCode) {
        JsonNode promotion = getPromotionsFromFile(promotionCode);
        if (promotion != null) {
            return promotion.get("PromotionName").asText();
        }
        throw new RuntimeException("The promotion code was not found: " + promotionCode);
    }

    public String getOfferCustomerName() {
        return lastOfferCustomerName;
    }

    public String getOfferCustomerLastName() {
        return lastOfferCustomerLastName;
    }

    public String getOfferCustomerEmail() {
        return lastOfferCustomerEmail;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getDcsId() {
        return customerDcsId;
    }

    public String getHashDcsId() {
        return customerHashDcsId;
    }

    public String getCardType() {
        return cardType;
    }

    public String getCardLastFour() {
        return cardLastFour;
    }

    public String getExpirationDate() {
        return expirationDate;
    }

    public String getLoyaltyLabel() {
        return loyaltyLabel;
    }

    public String getPromotionId(String promotionCode) {
        if (promotionIds.containsKey(promotionCode)) {
            return promotionIds.get(promotionCode);
        }
        throw new RuntimeException("There is no promotion ID for this Promotion Code: " + promotionCode);
    }

    // ==================== Private Methods ====================

    private void resetMockExpectations() {
        if (mockServerClient != null) {
            mockServerClient.reset();
            LoggerHelper.info("Offer Actions: Mock server expectations reset");
        }
    }

    private void configureExpectations(OfferMockData offerMock, List<Integer> tokens) {
        configureDealStackExpectation(offerMock, tokens);
        configureLoginExpectation();
        configureRandomOfferExpectation();
        configureRedeemOffersExpectation();
        configureExchangePointsExpectation(offerMock, tokens);
        configureLinkedPaymentExpectation(offerMock);
        configureCancelLinkedPaymentExpectation();
        configureRefundLinkedPaymentExpectation();
        configureFlybuyGatewayExpectation();
        configureEcpGenericExpectation(offerMock);
    }

    private void configureDealStackExpectation(OfferMockData offerMock, List<Integer> tokens) {
        String responseBody = buildDealStackResponse(offerMock, tokens);
        mockServerClient.when(
                HttpRequest.request()
                        .withMethod("GET")
                        .withPath("/customerByCode")
        ).respond(
                HttpResponse.response()
                        .withStatusCode(200)
                        .withContentType(MediaType.APPLICATION_JSON)
                        .withBody(responseBody)
        );
    }

    private void configureLoginExpectation() {
        String responseBody = "{\"confirmed\":true,\"sessionId\":\"c87319f6f1035c20bb042853ec074c64\"}";
        mockServerClient.when(
                HttpRequest.request()
                        .withMethod("POST")
                        .withPath("/login")
        ).respond(
                HttpResponse.response()
                        .withStatusCode(200)
                        .withContentType(MediaType.APPLICATION_JSON)
                        .withBody(responseBody)
        );
    }

    private void configureRandomOfferExpectation() {
        String responseBody = "{\"customer\":{\"id\":50,\"customerType\":1,\"displayName\":\"Guarana\","
                + "\"displayNamePreference\":0,\"email\":\"offer@mcd.com\",\"firstName\":\"Lion\","
                + "\"lastName\":\"King\",\"dcsId\":\"1234\",\"selectedOffer\":{\"Id\":154,\"type\":\"OFFER\","
                + "\"PromotionId\":125,\"PromotionXml\":\"<Promotion id=\\\"125\\\" exclusive=\\\"false\\\"/>\","
                + "\"Selected\":true},\"tagId\":\"AAAA\"}}";
        mockServerClient.when(
                HttpRequest.request()
                        .withMethod("GET")
                        .withPath("/customerByRandomCode")
        ).respond(
                HttpResponse.response()
                        .withStatusCode(200)
                        .withContentType(MediaType.APPLICATION_JSON)
                        .withBody(responseBody)
        );
    }

    private void configureRedeemOffersExpectation() {
        mockServerClient.when(
                HttpRequest.request()
                        .withMethod("POST")
                        .withPath("/redeemOffers")
        ).respond(
                HttpResponse.response()
                        .withStatusCode(200)
                        .withContentType(MediaType.APPLICATION_JSON)
                        .withBody("{\"confirmed\":true}")
        );
    }

    private void configureExchangePointsExpectation(OfferMockData offerMock, List<Integer> tokens) {
        String responseBody = buildExchangePointsResponse(offerMock, tokens);
        mockServerClient.when(
                HttpRequest.request()
                        .withMethod("POST")
                        .withPath("/ExchangePoints")
        ).respond(
                HttpResponse.response()
                        .withStatusCode(200)
                        .withContentType(MediaType.APPLICATION_JSON)
                        .withBody(responseBody)
        );
    }

    private void configureLinkedPaymentExpectation(OfferMockData offerMock) {
        String responseBody = buildLinkedPaymentResponse(offerMock);
        mockServerClient.when(
                HttpRequest.request()
                        .withMethod("POST")
                        .withPath("/{storeId}/executeLinkedPayment")
        ).respond(
                HttpResponse.response()
                        .withStatusCode(200)
                        .withContentType(MediaType.APPLICATION_JSON)
                        .withBody(responseBody)
        );
    }

    private void configureCancelLinkedPaymentExpectation() {
        String responseBody = "{\"status\":{\"code\":20000,\"type\":\"Success\",\"message\":\"The call was successful.\"}}";
        mockServerClient.when(
                HttpRequest.request()
                        .withMethod("POST")
                        .withPath("/{storeId}/cancelLinkedPayment")
        ).respond(
                HttpResponse.response()
                        .withStatusCode(200)
                        .withContentType(MediaType.APPLICATION_JSON)
                        .withBody(responseBody)
        );
    }

    private void configureRefundLinkedPaymentExpectation() {
        String responseBody = "{\"status\":{\"code\":20000,\"type\":\"Success\",\"message\":\"The call was successful.\"}}";
        mockServerClient.when(
                HttpRequest.request()
                        .withMethod("POST")
                        .withPath("/{storeId}/RefundLinkedPayment")
        ).respond(
                HttpResponse.response()
                        .withStatusCode(200)
                        .withContentType(MediaType.APPLICATION_JSON)
                        .withBody(responseBody)
        );
    }

    private void configureFlybuyGatewayExpectation() {
        String responseBody = "{\"data\":[{\"presence_id\":\"3031323334353637\","
                + "\"mac_address\":\"f5:ad:e1:2b:66:f2\",\"presence_level\":0.0576,"
                + "\"presence_pct\":28,\"present\":true,\"area\":\"1\"}]}";
        mockServerClient.when(
                HttpRequest.request()
                        .withMethod("GET")
                        .withPath("/api/v1/locators")
        ).respond(
                HttpResponse.response()
                        .withStatusCode(200)
                        .withContentType(MediaType.APPLICATION_JSON)
                        .withBody(responseBody)
        );
    }

    private void configureEcpGenericExpectation(OfferMockData offerMock) {
        String ecpPayload = buildEcpGenericPayload(offerMock);
        String base64Encoded = Base64.getEncoder().encodeToString(ecpPayload.getBytes(StandardCharsets.UTF_8));
        String responseBody = "{\"Success\":true,\"Payload\":\"" + base64Encoded + "\"}";
        mockServerClient.when(
                HttpRequest.request()
                        .withMethod("POST")
                        .withPath("/RestaurantRequest")
        ).respond(
                HttpResponse.response()
                        .withStatusCode(200)
                        .withContentType(MediaType.APPLICATION_JSON)
                        .withBody(responseBody)
        );
    }

    // ==================== Response Builders ====================

    private String buildDealStackResponse(OfferMockData offerMock, List<Integer> tokens) {
        StringBuilder offersArray = buildOffersArray(offerMock.getOfferMainData(), tokens);
        StringBuilder offerPropositionsArray = buildOfferPropositionsArray(offerMock, tokens);

        StringBuilder response = new StringBuilder();
        response.append("{\"status\":{\"code\":2000,\"type\":\"Success\",\"message\":\"The get profile call was successful\"},");
        response.append("\"response\":{\"customer\":{");
        response.append("\"id\":\"").append(offerMock.getCustomerId()).append("\",");
        response.append("\"customerType\":\"").append(offerMock.getCustomerType()).append("\",");
        response.append("\"dcsId\":\"").append(customerDcsId).append("\",");
        response.append("\"hashDcsId\":\"").append(customerHashDcsId).append("\",");
        response.append("\"tagId\":\"").append(offerMock.getCustomerId()).append("\",");
        response.append("\"firstName\":\"").append(offerMock.getCustomerFirstName()).append("\",");
        response.append("\"lastName\":\"").append(offerMock.getCustomerLastName()).append("\",");
        response.append("\"email\":\"").append(lastOfferCustomerEmail).append("\",");
        response.append("\"loyalty\":\"").append(offerMock.isLoyalty()).append("\",");
        response.append("\"profanityDetectedOrCustomerOptedOut\":\"").append(offerMock.getProfanityCustomerOptedOut()).append("\",");
        response.append("\"pId\":\"").append(offerMock.isLinkedPayment() ? generateNumericString(4) : "").append("\"");
        response.append("},");
        response.append("\"offers\":[").append(offersArray).append("],");
        response.append("\"offerPropositions\":[").append(offerPropositionsArray).append("]");

        if (offerMock.isLinkedPayment()) {
            response.append(",\"linkedPayment\":");
            response.append(buildLinkedPaymentSection(offerMock));
        }

        response.append("}}");
        return response.toString();
    }

    private String buildLinkedPaymentSection(OfferMockData offerMock) {
        LinkedPaymentType type = offerMock.getLinkedPaymentType();
        if (type == LinkedPaymentType.STORED_VALUE_FC
                || type == LinkedPaymentType.STORED_VALUE_DECLINED
                || type == LinkedPaymentType.STORED_VALUE_ACCEPTED) {
            return "{\"data\":{\"paymentMethods\":[{\"pspId\":\"Fiserv\",\"type\":\"StoredValueAccount\","
                    + "\"storedPaymentId\":\"" + UUID.randomUUID() + "\","
                    + "\"paymentMethodDisplayName\":\"Arch Card Balance\","
                    + "\"details\":{\"cardNumber\":\"" + offerMock.getSvCardNumber() + "\","
                    + "\"availableBalanceInMinorUnit\":\"" + offerMock.getSvBalance() + "\"}}],"
                    + "\"resultCode\":20000,\"resultCategory\":20000,\"isSuccess\":true}}";
        }
        return "{\"storedPaymentId\":\"1234\",\"pspId\":3,\"resultCode\":20000,"
                + "\"paymentSchema\":\"" + cardType + "\","
                + "\"card\":{\"lastFour\":\"" + cardLastFour + "\","
                + "\"expiration\":\"" + expirationDate + "\"}}";
    }

    private StringBuilder buildOffersArray(List<OfferMainData> offerMainData, List<Integer> tokens) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < offerMainData.size(); i++) {
            if (i > 0) sb.append(",");
            OfferMainData mainData = offerMainData.get(i);
            int token = tokens.get(i);
            sb.append("{\"OfferType\":\"").append(mainData.getOfferType().getValue()).append("\",");
            sb.append("\"OfferId\":").append(mainData.getOfferType() == OfferType.REWARD ? "0" : token).append(",");
            sb.append("\"OfferPropositionId\":\"").append(token).append("\",");
            sb.append("\"DynamicWorkflow\":").append(mainData.getOfferType() == OfferType.REWARD).append("}");
        }
        return sb;
    }

    private StringBuilder buildOfferPropositionsArray(OfferMockData offerMock, List<Integer> tokens) {
        StringBuilder sb = new StringBuilder();
        List<OfferMainData> offerMainData = offerMock.getOfferMainData();
        for (int i = 0; i < offerMainData.size(); i++) {
            if (i > 0) sb.append(",");
            OfferMainData mainData = offerMainData.get(i);
            int token = tokens.get(i);
            JsonNode promotion = getPromotionsFromFile(mainData.getPromotionCode());
            if (promotion == null) {
                throw new RuntimeException("Promotion " + mainData.getPromotionCode() + " not found");
            }

            String promotionXml = promotion.get("PromotionXml").asText();
            promotionXml = processPromotionXml(promotionXml, String.valueOf(token), mainData.getItemCodeGroups());
            promotionXml = escapeSingleQuotesInTags(promotionXml);

            sb.append("{\"OfferPropositionId\":\"").append(token).append("\",");
            if (mainData.getCrewMessage() != null && !mainData.getCrewMessage().isEmpty()) {
                sb.append("\"StoreCrewMessage\":{\"").append(getMarketLanguage()).append("\":\"")
                        .append(mainData.getCrewMessage()).append("\"},");
            } else {
                sb.append("\"StoreCrewMessage\":null,");
            }
            sb.append("\"PromotionXML\":\"").append(escapeJsonString(promotionXml)).append("\"}");
        }
        return sb;
    }

    private String buildExchangePointsResponse(OfferMockData offerMock, List<Integer> tokens) {
        StringBuilder successOffers = new StringBuilder("[");
        int rewardIndex = 0;
        List<OfferMainData> offerMainData = offerMock.getOfferMainData();
        for (int i = 0; i < offerMainData.size(); i++) {
            OfferMainData mainData = offerMainData.get(i);
            if (mainData.getOfferType() == OfferType.REWARD) {
                if (rewardIndex > 0) successOffers.append(",");
                int token = tokens.get(i);
                String sessionId = UUID.randomUUID().toString();
                successOffers.append("{\"index\":").append(rewardIndex).append(",");
                successOffers.append("\"offerId\":\"").append(token).append("\",");
                successOffers.append("\"sessionMId\":\"").append(sessionId).append("\",");
                successOffers.append("\"promotionId\":\"").append(token).append("\",");
                successOffers.append("\"error\":{\"errorCode\":1,\"errorMessage\":\"Success\"}}");
                rewardIndex++;
            }
        }
        successOffers.append("]");

        return "{\"customerId\":" + offerMock.getCustomerId() + ","
                + "\"customerType\":1,"
                + "\"dcsId\":\"" + customerDcsId + "\","
                + "\"successOffers\":" + successOffers + ","
                + "\"error\":{\"errorCode\":0,\"errorMessage\":\"string\"}}";
    }

    private String buildLinkedPaymentResponse(OfferMockData offerMock) {
        LinkedPaymentType type = offerMock.getLinkedPaymentType();

        if (type == LinkedPaymentType.STORED_VALUE_DECLINED) {
            return buildStoredValueDeclinedResponse(offerMock);
        } else if (type == LinkedPaymentType.STORED_VALUE_ACCEPTED) {
            return buildStoredValueApprovedResponse(offerMock);
        }

        String successMessage = "Transaction approved. " + cardType + " card ending in "
                + cardLastFour + " expiring in " + expirationDate;

        return "{\"response\":{\"pspTransactionId\":\"4525914406883158\",\"pspId\":3,"
                + "\"tenderCode\":20,\"printFlag\":false,\"paymentApproved\":true,"
                + "\"resultCode\":20000,"
                + "\"clientTransactionId\":\"POS0054:970011746:80c3cd44-a7e2-11ea-a024-2ea4fe2b5e84\","
                + "\"authorizedAmount\":\"" + offerMock.getOrderTotal() + "\","
                + "\"authorizedCurrency\":\"USD\","
                + "\"merchantAccount\":\"MCD-US-2455-OwnerOperator\","
                + "\"paymentSchema\":\"" + cardType + "\","
                + "\"card\":{\"lastFour\":\"" + cardLastFour + "\","
                + "\"expiration\":\"" + expirationDate + "\"},\"balance\":null},"
                + "\"status\":{\"code\":20000,\"type\":\"Success\","
                + "\"message\":\"" + successMessage + "\",\"errors\":null}}";
    }

    private String buildStoredValueApprovedResponse(OfferMockData offerMock) {
        return "{\"data\":{\"clientTransactionId\":\"eb8a4fcd-c397-4cf1-8a03-43d649606118\","
                + "\"transactionDate\":\"2025-09-03T13:14:18.4323958Z\","
                + "\"paymentState\":\"PaymentApproved\",\"fraudDecision\":\"Approved\","
                + "\"transactionDetails\":[{\"sequence\":1,"
                + "\"pspTransactionId\":\"TXR7C8L34JHKGK82\",\"pspId\":\"Fiserv\","
                + "\"amountInMinorUnit\":\"" + offerMock.getAmountMinorUnit() + "\","
                + "\"paymentState\":\"PaymentApproved\","
                + "\"fundingSource\":{\"paymentMethodDisplayName\":\"Arch Card Balance\","
                + "\"cardBrand\":\"GiftCard\","
                + "\"details\":{\"availableBalanceInMinorUnit\":1000,"
                + "\"cardNumber\":\"7777559480760726\"}},"
                + "\"restaurantInfo\":{\"tenderCode\":24,\"printFlag\":true,"
                + "\"merchantAccount\":\"MCD_US_INT_789\"}}]},"
                + "\"resultCode\":20000,\"resultCategory\":20000,\"isSuccess\":true}";
    }

    private String buildStoredValueDeclinedResponse(OfferMockData offerMock) {
        return "{\"data\":{\"clientTransactionId\":\"eb8a4fcd-c397-4cf1-8a03-43d649606118\","
                + "\"transactionDate\":\"2025-09-03T13:14:18.4323958Z\","
                + "\"paymentState\":\"PaymentDeclined\",\"fraudDecision\":\"Declined\","
                + "\"transactionDetails\":[{\"sequence\":1,"
                + "\"pspTransactionId\":\"TXR7C8L34JHKGK82\",\"pspId\":\"Fiserv\","
                + "\"amountInMinorUnit\":\"" + offerMock.getAmountMinorUnit() + "\","
                + "\"paymentState\":\"PaymentDeclined\","
                + "\"fundingSource\":{\"paymentMethodDisplayName\":\"Arch Card Balance\","
                + "\"cardBrand\":\"GiftCard\","
                + "\"details\":{\"availableBalanceInMinorUnit\":100,"
                + "\"cardNumber\":\"7777559480760726\"}},"
                + "\"restaurantInfo\":{\"tenderCode\":24,\"printFlag\":true}}]},"
                + "\"resultCode\":20000,\"resultCategory\":20000,\"isSuccess\":true}";
    }

    private String buildEcpGenericPayload(OfferMockData offerMock) {
        return "<?xml version=\"1.0\" encoding=\"utf-8\"?> "
                + "<OrderPaymentStatus orderNumber=\"3\" npOrderKey=\"" + offerMock.getOrderKey()
                + "\" paymentStatus=\"1\" podName=\"FOE0019\">"
                + "<Tender code=\"10\" qty=\"1\" value=\"" + offerMock.getOrderTotal() + "\">"
                + "<cashless cardProv=\"XXXX\" cardNum=\"***********4701\" expire=\"10/10\" "
                + "auth=\"594991\" printFlag=\"false\" seqNo=\"5007\" account=\"0\" GCBalance=\"15.76\"/>"
                + "</Tender></OrderPaymentStatus>";
    }

    // ==================== Promotion XML Processing ====================

    private String processPromotionXml(String promotionXml, String token, List<List<String>> itemCodeGroups) {
        verifyPromoDataPlaceholders(promotionXml, itemCodeGroups.size());
        promotionXml = promotionXml.replace("{PROMO_ID}", token);

        for (int i = 0; i < itemCodeGroups.size(); i++) {
            int productIndex = i + 1;
            String productCodes = String.join("|", itemCodeGroups.get(i));
            promotionXml = promotionXml.replaceAll("\\{PRODUCT_CODES_" + productIndex + "}", productCodes);
            promotionXml = promotionXml.replace("{PRODUCT_SWAP_CODES_" + productIndex + "}", productCodes);
        }
        return promotionXml;
    }

    private void verifyPromoDataPlaceholders(String promotionXml, int itemCodeGroupsQty) {
        if (!promotionXml.contains("{PROMO_ID}")) {
            throw new RuntimeException("The promotion XML must contain the placeholder {PROMO_ID}");
        }
        int itemCodeGroupsOnFile = countItemCodeGroupsOnFile(promotionXml);
        if (itemCodeGroupsOnFile != itemCodeGroupsQty) {
            throw new RuntimeException("The promotion must contain the same quantity of Item Code Groups as the parameter. "
                    + "Expected: " + itemCodeGroupsQty + " found: " + itemCodeGroupsOnFile);
        }
    }

    private int countItemCodeGroupsOnFile(String promotionXml) {
        String[] patterns = {
                "<SaleAmount[^>]*?(includeCodes|excludeCodes)=",
                "<ItemsQuantity[^>]*?(includeCodes|excludeCodes)=",
                "<ProductSet[^>]*?codes=",
                "<AddItem[^>]*?code=",
                "<SetSaleDiscount[^>]*?(includeCodes|excludeCodes)=",
                "<ReplaceItem[^>]*?item="
        };
        int count = 0;
        for (String patternStr : patterns) {
            Pattern pattern = Pattern.compile(patternStr);
            Matcher matcher = pattern.matcher(promotionXml);
            while (matcher.find()) {
                count++;
            }
        }
        return count;
    }

    private String escapeSingleQuotesInTags(String xml) {
        String[] tags = {"Name", "ShortDescription", "LongDescription", "ImageName"};
        for (String tag : tags) {
            Pattern regex = Pattern.compile("(<" + tag + ".*?>)(.*?)(</" + tag + ">)", Pattern.DOTALL);
            Matcher matcher = regex.matcher(xml);
            StringBuilder result = new StringBuilder();
            while (matcher.find()) {
                String content = matcher.group(2).replace("'", "&apos;");
                matcher.appendReplacement(result, Matcher.quoteReplacement(matcher.group(1) + content + matcher.group(3)));
            }
            matcher.appendTail(result);
            xml = result.toString();
        }
        return xml;
    }

    // ==================== Validation ====================

    private OfferMockData verifyParameters(OfferMockData offerMock) {
        offerMock = setDefaultValues(offerMock);
        verifyRequiredParameters(offerMock);
        LoggerHelper.info("Offer Actions: Parameters verified successfully");
        return offerMock;
    }

    private OfferMockData setDefaultValues(OfferMockData offerMock) {
        if (offerMock.getCustomerFirstName() == null) {
            offerMock.setCustomerFirstName("TestUser" + generateNumericString(4));
        }
        if (offerMock.getCustomerLastName() == null) {
            offerMock.setCustomerLastName("McTest" + generateNumericString(3));
        }
        if (offerMock.getCustomerId() == null) {
            offerMock.setCustomerId(generateNumericString(8));
        }

        lastOfferCustomerName = offerMock.getCustomerFirstName();
        customerId = offerMock.getCustomerId();
        lastOfferCustomerLastName = offerMock.getCustomerLastName();
        lastOfferCustomerEmail = "test" + generateNumericString(5) + "@mcd-test.com";

        if (offerMock.getProfanityCustomerOptedOut() == null) {
            offerMock.setProfanityCustomerOptedOut("N");
        }
        offerMock.setLoyalty(offerMock.isLoyalty());
        if (offerMock.getLinkedPaymentType() == null) {
            offerMock.setLinkedPaymentType(LinkedPaymentType.NONE);
        }
        if (offerMock.getSvCardNumber() == null) {
            offerMock.setSvCardNumber(generateNumericString(16));
        }
        if (offerMock.getSvBalance() == 0) {
            offerMock.setSvBalance(1000);
        }
        if (offerMock.getAmountMinorUnit() == 0) {
            offerMock.setAmountMinorUnit(1000);
        }
        if (offerMock.getOrderKey() == null) {
            offerMock.setOrderKey("UNDEFINED");
        }
        if (offerMock.getOfferMainData() == null) {
            offerMock.setOfferMainData(new ArrayList<>());
        }
        for (OfferMainData mainData : offerMock.getOfferMainData()) {
            if (mainData.getCrewMessage() == null) {
                mainData.setCrewMessage("");
            }
            if (mainData.getItemCodeGroups() == null) {
                mainData.setItemCodeGroups(new ArrayList<>());
            }
        }

        customerType = offerMock.getCustomerType() > 0 ? offerMock.getCustomerType() : 1;
        offerMock.setCustomerType(customerType);

        customerDcsId = offerMock.getDcsId() != null ? offerMock.getDcsId() : UUID.randomUUID().toString();
        customerHashDcsId = sha256(customerDcsId);

        return offerMock;
    }

    private void verifyRequiredParameters(OfferMockData offerMock) {
        for (OfferMainData mainData : offerMock.getOfferMainData()) {
            if (mainData.getOfferType() == null || mainData.getPromotionCode() == null) {
                throw new RuntimeException("The promotion XML code and offer type are required on the offer main data object.");
            }
            if (!mainData.getPromotionCode().contains("MRKT-")) {
                throw new RuntimeException("The promotion XML code must be a valid promotion code and include 'MRKT-'.");
            }
            JsonNode promotionOnFile = getPromotionsFromFile(mainData.getPromotionCode());
            if (promotionOnFile != null && !mainData.getPromotionCode().equals(promotionOnFile.get("PromotionCode").asText())) {
                throw new RuntimeException("The promotion code " + mainData.getPromotionCode()
                        + " does not match the promotion code on file " + promotionOnFile.get("PromotionCode").asText());
            }
            if (!mainData.getItemCodeGroups().isEmpty()) {
                for (int idx = 0; idx < mainData.getItemCodeGroups().size(); idx++) {
                    if (mainData.getItemCodeGroups().get(idx).isEmpty()) {
                        throw new RuntimeException("The Item Code Group (" + idx + ") is empty for promotion "
                                + mainData.getPromotionCode());
                    }
                }
            }
        }
        verifyLinkedPayment(offerMock);
    }

    private void verifyLinkedPayment(OfferMockData offerMock) {
        if (offerMock.isLinkedPayment() && offerMock.getOrderTotal() == 0.0) {
            throw new RuntimeException("The order total must be greater than 0.00 for Offers with Linked Payment.");
        }
    }

    // ==================== Promotions File Access ====================

    private JsonNode getPromotionsFromFile(String promotionCode) {
        JsonNode promotions = loadPromotionsJson();
        if (promotions == null) return null;

        String market = getMarketFromConfig();
        JsonNode promotion = findPromotion(promotions, promotionCode, market);
        if (promotion == null) {
            promotion = findPromotion(promotions, promotionCode, "Global");
        }
        if (promotion != null) {
            LoggerHelper.info("Offer Actions: Promotion " + promotionCode + " found successfully");
            setLastOfferDescription(promotion.get("PromotionXml").asText());
        }
        return promotion;
    }

    private JsonNode findPromotion(JsonNode promotions, String promotionCode, String market) {
        for (JsonNode marketPromotions : promotions) {
            if (market.equals(marketPromotions.get("Market").asText())) {
                JsonNode promotionList = marketPromotions.get("PromotionList");
                if (promotionList != null) {
                    for (JsonNode promo : promotionList) {
                        if (promotionCode.equals(promo.get("PromotionCode").asText())) {
                            return promo;
                        }
                    }
                }
            }
        }
        return null;
    }

    private JsonNode loadPromotionsJson() {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("mock/PromotionXmls.json")) {
            if (is == null) {
                LoggerHelper.error("PromotionXmls.json not found in resources");
                return null;
            }
            JsonNode root = OBJECT_MAPPER.readTree(is);
            return root.get("Promotions");
        } catch (IOException e) {
            LoggerHelper.error("Failed to load PromotionXmls.json: " + e.getMessage());
            return null;
        }
    }

    private void setLastOfferDescription(String xml) {
        Pattern pattern = Pattern.compile("<Name>(.*?)</Name>");
        Matcher matcher = pattern.matcher(xml);
        List<String> names = new ArrayList<>();
        while (matcher.find()) {
            names.add(matcher.group(1));
        }
        lastOfferDescription = String.join(", ", names);
    }

    // ==================== Utility Methods ====================

    private int getToken() {
        return ThreadLocalRandom.current().nextInt(1000, 10000);
    }

    private String generateNumericString(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }

    private String randomArrayElement(String[] array) {
        return array[random.nextInt(array.length)];
    }

    private String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    private String escapeJsonString(String input) {
        return input.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private String getMarketLanguage() {
        String market = getMarketFromConfig();
        return MARKET_LANGUAGES.getOrDefault(market, "en-US");
    }

    private String getMarketFromConfig() {
        String market = System.getProperty("market", "US");
        return market.toUpperCase();
    }
}

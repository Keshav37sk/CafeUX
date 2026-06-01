package Scale_API.readLogFile;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Service class to fetch JSON objects from RavenDB through REST API
 */
public class RavenDbService {
    
    private static final String RAVENDB_BASE_URL = "http://localhost:9900";
    private static final String DATABASE_NAME = "ScaleIntegration";
    private static final int TIMEOUT_SECONDS = 30;
    
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    
    public RavenDbService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(TIMEOUT_SECONDS))
                .build();
        this.objectMapper = new ObjectMapper();
    }
    
    /**
     * Fetch JSON objects from RavenDB where OrderKey matches the specified value
     * 
     * @param orderKey The OrderKey to search for (e.g., "POS0012:928673709")
     * @return JsonNode containing the matching document(s), or null if not found
     * @throws IOException if there's an error communicating with RavenDB
     * @throws InterruptedException if the request is interrupted
     */
    public JsonNode fetchByOrderKey(String orderKey) throws IOException, InterruptedException {
        System.out.println("=== Fetching from RavenDB ===");
        System.out.println("Database: " + DATABASE_NAME);
        System.out.println("OrderKey: " + orderKey);
        
        // Build RQL query to find documents by OrderKey
        String rqlQuery = String.format("from @all_docs where OrderKey = '%s'", orderKey);
        
        return executeQuery(rqlQuery);
    }
    
    /**
     * Execute a RQL query against RavenDB and return the results
     * 
     * @param rqlQuery The RQL query to execute
     * @return JsonNode containing the query results
     * @throws IOException if there's an error communicating with RavenDB
     * @throws InterruptedException if the request is interrupted
     */
    public JsonNode executeQuery(String rqlQuery) throws IOException, InterruptedException {
        String encodedQuery = URLEncoder.encode(rqlQuery, StandardCharsets.UTF_8);
        // allowStale=false forces RavenDB to wait until its index is fully up-to-date
        // before returning results, preventing stale/previous-order data from being returned.
        String queryUrl = String.format("%s/databases/%s/queries?query=%s&allowStale=false", 
                RAVENDB_BASE_URL, DATABASE_NAME, encodedQuery);
        
        System.out.println("Query URL: " + queryUrl);
        System.out.println("RQL Query: " + rqlQuery);
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(queryUrl))
                .timeout(Duration.ofSeconds(TIMEOUT_SECONDS))
                .header("Accept", "application/json")
                .GET()
                .build();
        
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        System.out.println("Response Status: " + response.statusCode());
        
        if (response.statusCode() == 200) {
            JsonNode resultJson = objectMapper.readTree(response.body());
            System.out.println("Query executed successfully");
            return resultJson;
        } else {
            System.err.println("Error response from RavenDB: " + response.body());
            return null;
        }
    }
    
    /**
     * Fetch a specific document by its ID from RavenDB
     * 
     * @param documentId The document ID to fetch
     * @return JsonNode containing the document, or null if not found
     * @throws IOException if there's an error communicating with RavenDB
     * @throws InterruptedException if the request is interrupted
     */
    public JsonNode fetchDocumentById(String documentId) throws IOException, InterruptedException {
        String encodedId = URLEncoder.encode(documentId, StandardCharsets.UTF_8);
        String documentUrl = String.format("%s/databases/%s/docs?id=%s", 
                RAVENDB_BASE_URL, DATABASE_NAME, encodedId);
        
        System.out.println("Fetching document: " + documentId);
        System.out.println("URL: " + documentUrl);
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(documentUrl))
                .timeout(Duration.ofSeconds(TIMEOUT_SECONDS))
                .header("Accept", "application/json")
                .GET()
                .build();
        
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() == 200) {
            JsonNode documentJson = objectMapper.readTree(response.body());
            System.out.println("Document fetched successfully");
            return documentJson;
        } else {
            System.err.println("Error fetching document: " + response.statusCode());
            return null;
        }
    }
    
    /**
     * Fetch all documents from a specific collection in RavenDB
     * 
     * @param collectionName The collection name to query
     * @return JsonNode containing all documents in the collection
     * @throws IOException if there's an error communicating with RavenDB
     * @throws InterruptedException if the request is interrupted
     */
    public JsonNode fetchFromCollection(String collectionName) throws IOException, InterruptedException {
        String rqlQuery = String.format("from %s", collectionName);
        return executeQuery(rqlQuery);
    }
    
    /**
     * Fetch JSON object by OrderKey and store into a JsonNode object
     * This method demonstrates storing the fetched data into a JSON object
     * 
     * @param orderKey The OrderKey to search for
     * @return JsonNode containing the stored JSON object
     * @throws IOException if there's an error communicating with RavenDB
     * @throws InterruptedException if the request is interrupted
     */
    public JsonNode fetchAndStoreByOrderKey(String orderKey) throws IOException, InterruptedException {
        JsonNode queryResult = fetchByOrderKey(orderKey);
        
        if (queryResult != null && queryResult.has("Results")) {
            JsonNode results = queryResult.get("Results");
            if (results.isArray() && results.size() > 0) {
                // Store the first matching document into a JSON object
                JsonNode storedJsonObject = results.get(0);
                System.out.println("\nStored JSON Object for OrderKey '" + orderKey + "':");
                System.out.println(storedJsonObject.toPrettyString());
                return storedJsonObject;
            }
        }
        
        System.out.println("No document found for OrderKey: " + orderKey);
        return null;
    }
    
    /**
     * Get all documents matching OrderKey and return as a list
     * 
     * @param orderKey The OrderKey to search for
     * @return List of JsonNode containing all matching documents
     * @throws IOException if there's an error communicating with RavenDB
     * @throws InterruptedException if the request is interrupted
     */
    public List<JsonNode> fetchAllByOrderKey(String orderKey) throws IOException, InterruptedException {
        List<JsonNode> documents = new ArrayList<>();
        JsonNode queryResult = fetchByOrderKey(orderKey);
        
        if (queryResult != null && queryResult.has("Results")) {
            JsonNode results = queryResult.get("Results");
            if (results.isArray()) {
                for (JsonNode doc : results) {
                    documents.add(doc);
                }
            }
        }
        
        System.out.println("Found " + documents.size() + " document(s) for OrderKey: " + orderKey);
        return documents;
    }
}

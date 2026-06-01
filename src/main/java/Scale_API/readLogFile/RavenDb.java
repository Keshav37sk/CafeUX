
package Scale_API.readLogFile;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.List;

/**
 * Demo application class to fetch JSON objects from RavenDB
 * Connects to RavenDB at http://localhost:9900
 * Database: ScaleIntegration
 */
public class RavenDb {

    // ✅ Reusable method with the same logic as your original main
    public static void runRavenDbDemo(String orderKey) {
        System.out.println("=== RavenDB JSON Fetcher Demo ===\n");
        System.out.println("Target OrderKey: " + orderKey);
        System.out.println("RavenDB URL: http://localhost:9900/studio/index.html#databases/documents?&database=ScaleIntegration");
        System.out.println();

        RavenDbService ravenDbService = new RavenDbService();

        try {
            // 1. Fetch and store JSON object by OrderKey
            System.out.println("\n--- 1. Fetching JSON Object by OrderKey ---");
            JsonNode orderDocument = ravenDbService.fetchAndStoreByOrderKey(orderKey);

            if (orderDocument != null) {
                System.out.println("\nJSON Object stored successfully!");
                System.out.println("Document content:");
                System.out.println(orderDocument.toPrettyString());

                // Extract specific fields if available
                if (orderDocument.has("OrderKey")) {
                    System.out.println("\nExtracted OrderKey: " + orderDocument.get("OrderKey").asText());
                }
                if (orderDocument.has("ORBID")) {
                    System.out.println("Extracted ORBID: " + orderDocument.get("ORBID").asText());
                }
            }

            // 2. Fetch all documents matching OrderKey
            System.out.println("\n--- 2. Fetching All Documents by OrderKey ---");
            List<JsonNode> allDocuments = ravenDbService.fetchAllByOrderKey(orderKey);

            for (int i = 0; i < allDocuments.size(); i++) {
//                System.out.println("\nDocument " + (i + 1) + ":");
//                System.out.println(allDocuments.get(i).toPrettyString());
            }

            // 3. Execute custom RQL query
            System.out.println("\n--- 3. Custom RQL Query ---");
            String customQuery = "from @all_docs where OrderKey = '" + orderKey + "' limit 10";
            JsonNode queryResult = ravenDbService.executeQuery(customQuery);

            if (queryResult != null) {
//                System.out.println("\nQuery Result:");
//                System.out.println(queryResult.toPrettyString());
            }

        } catch (Exception e) {
            System.err.println("Error connecting to RavenDB: " + e.getMessage());
            System.err.println("\nMake sure RavenDB is running at http://localhost:9900");
            System.err.println("and the database 'ScaleIntegration' exists.");
            e.printStackTrace();
        }
    }
}

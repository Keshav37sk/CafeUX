# Scale API Integration Documentation

## Overview

This document explains how the Scale API integration is implemented in `CafeUX`, how it is configured, and how the end-to-end validation flow works.

The implementation currently lives under:

- `src/main/java/Scale_API/readLogFile/ScaleIntegrationFlow.java`
- `src/main/java/Scale_API/readLogFile/ReadSalesPanelLive.java`
- `src/main/java/Scale_API/readLogFile/RavenDbService.java`
- `src/main/java/Scale_API/readLogFile/JsonComparator.java`
- `src/main/java/Scale_API/readLogFile/RavenDb.java`

At a high level, the integration flow does the following:

1. Reads NP6 debug logs
2. Extracts the outgoing Scale/OuiCheck payload
3. Extracts the payload received by `TestEndPointOne`
4. Derives the `POSOrderKey`
5. Reads live Sales Panel data from the POS UI, with file/log fallback support
6. Fetches the persisted order document from RavenDB
7. Optionally checks KVS state for the same order key
8. Compares all data sources
9. Generates an Extent HTML report
10. Calls the OuiCheck endpoint and records the response in the report

---

## Main Components

### `ScaleIntegrationFlow`

Primary orchestration class.

**Responsibilities**
- Finds the latest relevant debug log
- Extracts outgoing and incoming payloads
- Parses the order key from payloads/logs
- Reads Sales Panel data from POS or fallback sources
- Generates the Extent report
- Performs KVS and OuiCheck reporting steps

**Important methods**
- `runLogReader()`
- `getLatestFolder(String path)`
- `getPreferredDebugLogFileWithPayload(File latestDateFolder)`
- `getLatestOccurrence(...)`
- `getLatestOccurrenceForOrderKey(...)`
- `extractPayload(String logLine)`
- `readSalesPanelFromPOS(String posUrl)`
- `generateExtentReport(...)`

### `ReadSalesPanelLive`

Sales Panel extraction and validation utility.

**Responsibilities**
- Navigates to the POS page with Playwright/McPlay wrapper support
- Extracts Sales Panel parent/child rows into JSON
- Compares outgoing payload vs incoming payload
- Compares RavenDB vs outgoing payload
- Compares Sales Panel vs outgoing payload
- Applies name normalization and fuzzy matching rules

**Important methods**
- `readLiveSalesPanel(...)`
- `validateOutgoingVsIncoming(...)`
- `postToOuiCheck(...)`
- `validateRavenDB(...)`
- `validateSalesPanelVsOutgoing(...)`
- `normalizeName(String value)`
- `findPanelItemAtAnyLevel(...)`
- `findPanelChild(...)`

### `RavenDbService`

Low-level RavenDB REST client.

**Responsibilities**
- Executes RQL queries through RavenDB HTTP endpoints
- Fetches documents by `OrderKey`
- Fetches documents by document ID
- Returns JSON responses as Jackson `JsonNode`

**Important methods**
- `fetchByOrderKey(String orderKey)`
- `executeQuery(String rqlQuery)`
- `fetchDocumentById(String documentId)`
- `fetchAllByOrderKey(String orderKey)`

### `JsonComparator`

Recursive payload comparator.

**Responsibilities**
- Compares JSON object trees recursively
- Supports verbose report mode, console mode, and silent mode
- Ignores expected transient fields during comparison

**Comparison modes**
- `compare(...)` → Extent report logging
- `compareConsole(...)` → console-only logging
- `compareSilent(...)` → pass/fail only

### `RavenDb`

Small demo/helper wrapper around `RavenDbService`.

---

## Integration Flow

## 1. Log Discovery

The flow starts by locating the newest relevant NP6 debug log.

Current implementation details in `ScaleIntegrationFlow`:
- Base log path variable: `basePath`
- Current hard-coded value: `C:\latest\Out\Logs\LIN51012401`
- The code then searches within the latest subfolder structure for the newest non-empty debug log
- It prefers a log that already contains an outgoing OuiCheck payload

## 2. Outgoing Payload Extraction

The log reader searches for this marker:

- `Payload for sending to OuiCheck is:`

The JSON found after this text is treated as the source-of-truth outgoing payload.

## 3. Order Key Resolution

The code first attempts to parse:

- `Order.POSOrderKey`

from the outgoing payload JSON.

If that fails, it falls back to a log line containing:

- `Storing order with order key`

Example format:

```text
POS0013:928673709
```

## 4. Incoming Payload Extraction

The log reader then searches for:

- `Payload received at TestEndPointOne is:`

The latest matching line for the same order key is preferred.

## 5. Sales Panel Capture

Sales Panel data is collected in this order:

1. Pre-captured file fallback
   - `C:\CafeUX\sales-panel-captured.json` effectively resolves from `REPORTS_DIR + "/../sales-panel-captured.json"`
2. Live Playwright extraction from POS
3. Debug-log fallback using `[InternalRefreshSalesPanel] Sending Message`

The extracted structure is normalized into parent rows with nested child rows.

## 6. RavenDB Lookup

The flow queries RavenDB for documents matching the order key.

Current query pattern:

```sql
from @all_docs where OrderKey = 'POS0013:928673709'
```

The implementation uses `allowStale=false` to reduce stale results.

## 7. Validation Layers

The implementation currently validates:

1. Outgoing payload vs TestEndPointOne payload
2. RavenDB payload vs outgoing payload
3. Sales Panel vs outgoing payload
4. KVS contains the same `OrderKey`
5. OuiCheck endpoint call returns success

## 8. HTML Report Generation

The report is generated through ExtentReports and written to:

- `C:\CafeUX\reports`

Filename pattern:

- `us_scaleIntegration_SalesPanelVsLog_<timestamp>.html`

---

## Current Runtime Configuration

The current implementation uses several values directly in code.

### Hard-coded values from `ScaleIntegrationFlow`

| Setting | Current Value |
|---|---|
| Log base path | `C:\latest\Out\Logs\LIN51012401` |
| POS URL | `http://localhost:8123/npsharp/Pos/POS0013/` |
| OuiCheck URL | `http://127.0.0.1:8123/npsharp/Services/ScaleIntegration/TestEndPointOne` |
| KVS State URL | `http://localhost:8123/npsharp/KVS/KVS3320/api/KvsState` |
| Chromium path | `C:\Program Files\Chromium\Application\chrome.exe` |
| Reports directory | `C:\CafeUX\reports` |
| RavenDB base URL | `http://localhost:9900` |
| RavenDB database | `ScaleIntegration` |

### Related values from `src/main/resources/configProperties/global.properties`

These are useful environment references, although the Scale API flow does not currently read all of them directly:

| Property | Value |
|---|---|
| `pos.defaultIP` | `http://localhost:8123` |
| `pos.fcIP` | `http://localhost:8123/npsharp/Middleware/POS0001/` |
| `pos.otIP` | `http://localhost:8123/npsharp/Middleware/POS0012/` |
| `pos.csIP` | `http://localhost:8123/npsharp/Middleware/POS0014/` |
| `kvs1` | `http://localhost:8123/npsharp/KVS/KVS3110/` |
| `kvs2` | `http://localhost:8123/npsharp/KVS/KVS3120/` |

---

## Prerequisites

Before using the Scale API flow, make sure the following are available.

### Application/runtime prerequisites
- NP6/POS environment running locally
- POS page accessible on localhost
- KVS endpoint accessible, if KVS validation is required
- RavenDB running on `http://localhost:9900`
- Database `ScaleIntegration` available in RavenDB
- Debug logs being written under the expected log directory

### Java/build prerequisites
From `pom.xml`, the project currently uses:
- Maven project `CafeUX`
- Java compiler properties set to `22`
- Maven compiler plugin release set to `20`

### Key dependencies
- `com.microsoft.playwright:playwright:1.57.0`
- `org.seleniumhq.selenium:selenium-java:4.19.1`
- `org.testng:testng:7.8.0`
- `com.aventstack:extentreports:5.1.2`
- `com.fasterxml.jackson.dataformat:jackson-dataformat-xml:2.15.2`
- `ch.qos.logback:logback-classic:1.4.14`
- `org.slf4j:slf4j-api:2.0.12`
- `mcd.qa.automation:mcplay:2.2.8`

### Browser prerequisites
The implementation prefers Chromium from:

```text
C:\Program Files\Chromium\Application\chrome.exe
```

If that path is not present, the code falls back to the Playwright-managed browser.

---

## Data Sources Used in Validation

The integration combines multiple independent data sources.

| Data Source | Purpose | Access Method |
|---|---|---|
| NP6 debug log | Outgoing/incoming payload extraction | File scan |
| POS Sales Panel | UI truth source for visible order state | Playwright DOM extraction |
| RavenDB | Persisted order document validation | RavenDB REST API |
| KVS API | Order key presence validation | HTTP GET |
| OuiCheck endpoint | Endpoint availability and response validation | HTTP POST |

---

## Payload Markers and Parsing Rules

### Outgoing marker
```text
Payload for sending to OuiCheck is:
```

### Incoming marker
```text
Payload received at TestEndPointOne is:
```

### Order-key fallback marker
```text
Storing order with order key
```

### Sales Panel fallback marker
```text
[InternalRefreshSalesPanel] Sending Message
```

---

## Expected Payload Shape

The code expects the outgoing payload to contain an order object similar to:

```json
{
  "Order": {
    "POSOrderKey": "POS0013:928673709",
    "Items": [
      {
        "Name": "Big Mac",
        "Quantity": 1,
        "PLU": 12345,
        "Type": "Food",
        "GrillModifications": [],
        "Packaging": []
      }
    ]
  }
}
```

For child validation, the implementation inspects:
- `GrillModifications[]`
- `Packaging[]`

For Sales Panel extraction, the normalized structure looks like:

```json
[
  {
    "type": "Parent",
    "displayName": "1 Big Mac",
    "name": "Big Mac",
    "quantity": 1,
    "price": "4.99",
    "children": [
      {
        "type": "Sub-item",
        "displayName": "1 SINGLEUSE-PACKAGING",
        "name": "SINGLEUSE-PACKAGING",
        "quantity": 1,
        "price": ""
      }
    ]
  }
]
```

---

## JSON Comparison Rules

`JsonComparator` recursively compares objects and arrays.

### Excluded fields
The following fields are intentionally skipped:
- `ProcessedDateTime`
- `PublishedAt`
- `@metadata`
- `Response`
- `SubmitDateTime`

### Comparison behavior
- Objects are compared key by key
- Arrays are compared by size and then index
- Primitive values are compared directly
- A single mismatch marks the comparison as failed

---

## Sales Panel Matching Rules

Sales Panel validation is intentionally more tolerant than raw JSON comparison.

### Name normalization rules
The implementation normalizes names by:
- converting to lowercase
- stripping leading quantities
- stripping `NO` or `* NO` prefixes
- replacing punctuation and symbols
- collapsing extra whitespace
- in `ReadSalesPanelLive`, replacing hyphens with spaces before final cleanup

### Matching strategy
Depending on code path, the validator uses:
1. exact normalized match
2. contains match
3. fuzzy/shared-word match
4. abbreviation/subsequence matching for some cases

### Child-item rules
- Child names come from `GrillModifications` and `Packaging`
- Grill modifications with `Quantity=0` are skipped because they represent removed items
- `BRINGYOUROWN-PACKAGING` is skipped by rule and does not fail validation

---

## RavenDB Integration Details

`RavenDbService` uses Java `HttpClient` and calls RavenDB REST APIs directly.

### Base settings
- Base URL: `http://localhost:9900`
- Database: `ScaleIntegration`
- Timeout: `30` seconds

### Query endpoint format
```text
http://localhost:9900/databases/ScaleIntegration/queries?query=<encoded-rql>&allowStale=false
```

### Example query
```sql
from @all_docs where OrderKey = 'POS0013:928673709'
```

### Notes
- No authentication headers are added in the current implementation
- The code assumes RavenDB is reachable without additional auth configuration
- The first matching document is used for validation

---

## KVS Validation Details

`ScaleIntegrationFlow` calls the KVS state API and looks for the same order key in:

- `OrdersInfo.Orders[].OrderKey`

Current endpoint:

```text
http://localhost:8123/npsharp/KVS/KVS3320/api/KvsState
```

The report marks this section as:
- pass if the order key is present
- fail if the API returns non-200 or the key is not found

---

## OuiCheck API Details

The current endpoint is:

```text
http://127.0.0.1:8123/npsharp/Services/ScaleIntegration/TestEndPointOne
```

The flow sends:
- `Content-Type: application/json`
- request body = outgoing payload JSON

The report records:
- HTTP status code
- response body
- pass/fail based on HTTP `200`

---

## Report Structure

The current implementation of `generateExtentReport(...)` writes these sections:

1. Payload for sending to OuiCheck
2. Payload received at TestEndPointOne
3. RavenDB payload
4. KVS order-key validation
5. Validation: OuiCheck payload vs TestEndPointOne payload
6. Validation: RavenDB vs OuiCheck payload
7. Sales Panel table
8. Sales Panel validation (name, quantity, children)
9. OuiCheck API call result

---

## Typical Execution Sequence

A typical run follows this sequence:

1. Call `runLogReader()`
2. Retrieve outgoing and incoming payloads from system properties
3. Parse them into `JsonNode`
4. Read Sales Panel using `readSalesPanelFromPOS(...)`
5. Query RavenDB for the same `OrderKey`
6. Generate the Extent report with all sections
7. Review the generated HTML output

---

## Known Limitations and Important Notes

### 1. Several settings are hard-coded
The current flow does not fully externalize important Scale API settings such as:
- POS URL
- OuiCheck URL
- KVS state URL
- RavenDB URL/database
- reports directory
- log root path

### 2. POS node references are fixed in code
Current examples are tied to:
- `POS0013`
- `KVS3320`

If a different store topology is used, these values must be updated.

### 3. Browser fallback behavior exists
The flow is more resilient than a simple browser-only implementation:
- it can use Playwright-managed Chromium if the configured Chromium path is missing
- it can fall back to a captured Sales Panel JSON file
- it can fall back to a debug-log-based Sales Panel extraction path

### 4. Comparison logic is intentionally not uniform everywhere
There are slightly different normalization/matching strategies between:
- `ScaleIntegrationFlow`
- `ReadSalesPanelLive`

If future failures look inconsistent, align those rules first.

### 5. Authentication is not implemented for RavenDB
If the environment requires RavenDB auth, `RavenDbService` must be extended.

### 6. Retry timing in docs may differ from code
Always trust the current code implementation over older documentation.

---

## Troubleshooting

## No outgoing payload found
Check:
- logs exist under the configured `basePath`
- the newest debug log is non-empty
- the log contains `Payload for sending to OuiCheck is:`

## No incoming payload found
Check:
- the log contains `Payload received at TestEndPointOne is:`
- the incoming payload for the same order key has already been written

## Sales Panel extraction returns empty
Check:
- POS URL is reachable
- the Sales Panel DOM has rendered
- Chromium or Playwright browser can start
- fallback file `sales-panel-captured.json` is not stale or malformed
- fallback debug log contains `[InternalRefreshSalesPanel] Sending Message`

## RavenDB returns no data
Check:
- RavenDB is running on `http://localhost:9900`
- the `ScaleIntegration` database exists
- the order has already been persisted
- the `OrderKey` in the query matches the payload exactly

## KVS validation fails
Check:
- KVS endpoint is reachable
- the configured node is correct for the environment
- the order has propagated to the KVS state API

## OuiCheck API returns non-200
Check:
- local service availability on port `8123`
- the endpoint path is correct
- the outgoing payload is valid JSON and accepted by the service

---

## Recommended Improvements

To make this integration easier to maintain, the following improvements are recommended:

1. Move hard-coded URLs and paths into properties files
2. Unify name normalization logic across all validators
3. Add explicit authentication support for RavenDB if needed
4. Make POS node and KVS node configurable by market/store
5. Add a dedicated runner or TestNG entrypoint for the Scale API flow
6. Add sample input/output payload files for debugging
7. Add retry and timeout settings to external configuration
8. Add automated tests for name-matching edge cases

---

## Related Files

- `Scale_API_Execution_Flow.md`
- `src/main/java/Scale_API/readLogFile/ScaleIntegrationFlow.java`
- `src/main/java/Scale_API/readLogFile/ReadSalesPanelLive.java`
- `src/main/java/Scale_API/readLogFile/RavenDbService.java`
- `src/main/java/Scale_API/readLogFile/JsonComparator.java`
- `src/main/java/Scale_API/readLogFile/RavenDb.java`
- `src/main/resources/configProperties/global.properties`
- `pom.xml`

---

## Summary

The current Scale API integration in `CafeUX` is an end-to-end validation utility that correlates log payloads, UI state, persisted RavenDB data, KVS state, and endpoint responses into a single report. Its core strength is cross-system comparison. Its main maintenance concern is that several environment values are still embedded directly in code rather than configuration.


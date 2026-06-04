# Scale API Integration Execution Flow

## Executive Summary

This document describes the **step-by-step execution flow** of the Scale API integration framework, from order placement through validation and report generation. It details how data flows through each component, decision points, and parallel/sequential operations.

---

## Complete Execution Flow Diagram

```
START: ScaleIntegrationFlow.generateExtentReport()
│
├─ PHASE 1: LOG READING & PAYLOAD EXTRACTION
│  │
│  ├─ Step 1.1: Locate Latest NP6 Log Folder
│  │  └─ getLatestFolder("C:\latest\Out\Logs")
│  │     └─ Scans date folders, returns: LIN51012401 (most recent)
│  │
│  ├─ Step 1.2: Find Latest Debug Log File
│  │  └─ getLatestDebugLogFile()
│  │     └─ Returns: logfile_YYYYMMDD_HHmmss.log
│  │
│  ├─ Step 1.3: Search for Outgoing Payload Marker
│  │  └─ getLatestOccurrence("Payload for sending to OuiCheck is:")
│  │     └─ Extracts line containing outgoing payload JSON
│  │
│  ├─ Step 1.4: Parse Outgoing Payload
│  │  └─ extractPayload(line)
│  │     └─ Returns: JsonNode (outgoing order data)
│  │        ├─ Order details
│  │        ├─ Items with Name, Quantity, Price
│  │        └─ Children (modifications, packaging)
│  │
│  ├─ Step 1.5: Extract OrderKey from Payload
│  │  └─ parseOrderKeyFromPayload(outgoingPayload)
│  │     └─ Returns: "POS0013:928673709"
│  │
│  └─ Step 1.6: Search for Incoming Payload Marker
│     └─ getLatestOccurrence("Payload received at TestEndPointOne is:")
│        └─ Extracts line containing incoming payload JSON
│           └─ extractPayload(line)
│              └─ Returns: JsonNode (incoming order data)
│
├─ PHASE 2: LIVE POS PANEL CAPTURE (via Browser Automation)
│  │
│  ├─ Step 2.1: Initialize Playwright Browser
│  │  └─ browser = chromium.launch()
│  │     └─ Location: C:\Program Files\Chromium\Application\chrome.exe
│  │
│  ├─ Step 2.2: Navigate to POS URL
│  │  └─ page.navigate("http://localhost:8123/npsharp/Pos/POS0013/")
│  │
│  ├─ Step 2.3: Wait for Sales Panel to Load
│  │  └─ page.waitForSelector("[data-id='salesPanel']", timeout: 10000ms)
│  │
│  ├─ Step 2.4: Extract Sales Panel DOM as JSON
│  │  └─ page.evaluate(buildSalesPanelExtractionScript())
│  │     └─ Executes JavaScript to parse DOM
│  │     └─ Returns: JSON array with items, quantities, children
│  │        ├─ Item names
│  │        ├─ Quantities
│  │        ├─ Prices
│  │        └─ Children (sides, modifications, packaging)
│  │
│  └─ Step 2.5: Close Browser
│     └─ browser.close()
│
├─ PHASE 3: VALIDATION LAYER 1 (Outgoing vs Incoming)
│  │
│  ├─ Step 3.1: Call validateOutgoingVsIncoming()
│  │  └─ ReadSalesPanelLive.validateOutgoingVsIncoming()
│  │
│  ├─ Step 3.2: Compare via JsonComparator
│  │  └─ JsonComparator.compare(outgoingPayload, incomingPayload)
│  │     ├─ Recursively compares all fields
│  │     ├─ Logs matches ✅
│  │     ├─ Logs mismatches ❌
│  │     └─ Excludes: ProcessedDateTime, PublishedAt, @metadata, Response
│  │
│  └─ Step 3.3: Log Results to ExtentReport
│     └─ report.createTest("Validation 1: Outgoing vs Incoming")
│        ├─ If PASS: report.pass() ✅
│        └─ If FAIL: report.fail(mismatchDetails) ❌
│
├─ PHASE 4: VALIDATION LAYER 2 (RavenDB vs Outgoing)
│  │
│  ├─ Step 4.1: Call validateRavenDB()
│  │  └─ ReadSalesPanelLive.validateRavenDB(orderKey, outgoingPayload)
│  │
│  ├─ Step 4.2: Query RavenDB with Retry Logic
│  │  └─ fetchRavenPayloadWithRetry(orderKey, maxRetries: 10, delay: 1000ms)
│  │     │
│  │     ├─ Attempt 1: Query RavenDB via REST API
│  │     │  └─ RavenDbService.fetchByOrderKey("POS0013:928673709")
│  │     │     └─ RQL: from Orders where OrderKey = 'POS0013:928673709'
│  │     │
│  │     ├─ Document Found? ─→ YES ─→ Return JsonNode payload
│  │     │                       │
│  │     │                       └─ Go to Step 4.3
│  │     │
│  │     └─ Document Not Found? ─→ Wait 1000ms, Retry (max 10 attempts)
│  │        └─ If still not found after 10 retries: FAIL ❌
│  │
│  ├─ Step 4.3: Compare RavenDB Payload vs Outgoing
│  │  └─ JsonComparator.compare(ravenDbPayload, outgoingPayload)
│  │     ├─ Recursively compares all fields
│  │     ├─ Logs matches ✅
│  │     ├─ Logs mismatches ❌
│  │     └─ Excludes same fields as Layer 1
│  │
│  └─ Step 4.4: Log Results to ExtentReport
│     └─ report.createTest("Validation 2: RavenDB vs Outgoing")
│        ├─ If PASS: report.pass() ✅
│        └─ If FAIL: report.fail(mismatchDetails) ❌
│
├─ PHASE 5: VALIDATION LAYER 3 (Sales Panel vs Outgoing)
│  │
│  ├─ Step 5.1: Call validateSalesPanelVsOutgoing()
│  │  └─ ScaleIntegrationFlow.validateSalesPanelVsOutgoing()
│  │
│  ├─ Step 5.2: Normalize Sales Panel JSON
│  │  └─ Convert sales panel structure to match payload structure
│  │     ├─ Parse name/displayName mappings
│  │     ├─ Extract quantities
│  │     ├─ Build children array
│  │     └─ Return normalized JSON
│  │
│  ├─ Step 5.3: Compare Normalized Panel vs Outgoing
│  │  └─ JsonComparator.compare(normalizedSalesPanel, outgoingPayload)
│  │     ├─ Name matching (remove quantity prefix)
│  │     ├─ Quantity matching
│  │     ├─ Children validation (all sub-items present)
│  │     ├─ Modifications detected (isModification flag)
│  │     └─ Packaging items validated
│  │
│  └─ Step 5.4: Log Results to ExtentReport
│     └─ report.createTest("Validation 3: Sales Panel vs Outgoing")
│        ├─ Item-by-item comparison
│        ├─ Children comparison
│        ├─ If PASS: report.pass() ✅
│        └─ If FAIL: report.fail(mismatchDetails) ❌
│
├─ PHASE 6: REPORT GENERATION
│  │
│  ├─ Step 6.1: Generate Section 1: Outgoing Payload
│  │  └─ report.createTest("Section 1: Outgoing Payload from NP6 Log")
│  │     └─ Pretty-print JSON (formatted with indentation)
│  │
│  ├─ Step 6.2: Generate Section 2: Incoming Payload
│  │  └─ report.createTest("Section 2: Incoming Payload from API")
│  │     └─ Pretty-print JSON (formatted with indentation)
│  │
│  ├─ Step 6.3: Generate Section 3: RavenDB Payload
│  │  └─ report.createTest("Section 3: RavenDB Stored Document")
│  │     └─ Pretty-print JSON with OrderKey and document ID
│  │
│  ├─ Step 6.4: Generate Section 4: Sales Panel Summary Table
│  │  └─ report.createTest("Section 4: Live Sales Panel Captured")
│  │     └─ Build table:
│  │        ├─ Column: Item Name
│  │        ├─ Column: Quantity
│  │        ├─ Column: Price
│  │        └─ Column: Children (comma-separated list)
│  │
│  ├─ Step 6.5: Append Validation Test Results
│  │  └─ Attach all 3 validation layer results to report
│  │
│  ├─ Step 6.6: Flush Report
│  │  └─ extent.flush()
│  │
│  └─ Step 6.7: Save HTML Report File
│     └─ Location: C:\CafeUX\reports\
│        └─ Filename: us_scaleIntegration_SalesPanelVsLog_DD_Mon_YYYY_HH_MM_SS_mmm.html
│
└─ END: Report Generated ✅
   └─ User opens HTML file to review validation results
```

---

## Detailed Phase Breakdown

### Phase 1: Log Reading & Payload Extraction

**Objective**: Extract order data from NP6 debug logs

**Flow**:
1. Scan `C:\latest\Out\Logs\` for most recent date-partitioned folder
2. Locate newest `.log` file in that folder
3. Search the log file line-by-line for marker: `"Payload for sending to OuiCheck is:"`
4. Parse JSON from that line → **Outgoing Payload**
5. Extract `POSOrderKey` from JSON → **OrderKey** (e.g., `POS0013:928673709`)
6. Search for marker: `"Payload received at TestEndPointOne is:"`
7. Parse JSON from that line → **Incoming Payload**

**Key Variables**:
- `outgoingPayload`: JsonNode object with complete order data
- `incomingPayload`: JsonNode object with API-received order data
- `orderKey`: String (e.g., `POS0013:928673709`)

**Failure Points**:
- ❌ Log folder not found
- ❌ No debug log files found
- ❌ Markers not found in log file
- ❌ JSON parsing fails

---

### Phase 2: Live POS Panel Capture

**Objective**: Extract the actual sales panel DOM from the running POS UI

**Flow**:
1. Launch Chromium browser (headless or headed mode)
2. Navigate to `http://localhost:8123/npsharp/Pos/POS0013/`
3. Wait up to 10 seconds for sales panel DOM element to load
4. Execute JavaScript injection to extract sales panel as structured JSON:
   ```javascript
   // Pseudo-code of extraction script
   const items = [];
   document.querySelectorAll('[data-item]').forEach(element => {
     const item = {
       name: element.textContent.split(' ')[1],      // Remove quantity
       displayName: element.textContent,              // Full text
       quantity: parseInt(element.attributes['qty']),
       price: element.attributes['price'],
       children: []
     };
     // Extract children...
     items.push(item);
   });
   return items;
   ```
5. Close browser

**Key Variables**:
- `salesPanelJson`: Array of item objects with hierarchy
- `itemCount`: Total count of parent items

**Failure Points**:
- ❌ Browser cannot launch (Chromium not found at path)
- ❌ POS URL not reachable
- ❌ Sales panel DOM element not found within timeout
- ❌ JavaScript injection fails

**Browser Automation Details**:
- Framework: Playwright
- Browser: Chromium
- Path: `C:\Program Files\Chromium\Application\chrome.exe`
- Timeout: 10,000ms for page load

---

### Phase 3: Validation Layer 1 - Outgoing vs Incoming

**Objective**: Verify the API received exactly what was sent

**Flow**:
1. Receive `outgoingPayload` and `incomingPayload` from Phase 1
2. Call `JsonComparator.compare(outgoing, incoming, extentReport)`
3. Compare recursively:
   - For each key in outgoing:
     - ✅ If value matches incoming: Log PASS
     - ❌ If value differs: Log FAIL with actual/expected
     - ⏭️ If key missing in incoming: Log MISSING
4. Log all findings to ExtentReport
5. Return boolean: `validationPassed`

**Excluded Fields** (allowed to differ):
```
ProcessedDateTime
PublishedAt
@metadata
Response
SubmitDateTime
```

**Example Comparison**:
```
✅ Order.POSOrderKey: "POS0013:928673709" == "POS0013:928673709"
✅ Order.Items[0].Name: "Big Mac" == "Big Mac"
✅ Order.Items[0].Quantity: 2 == 2
❌ Order.ProcessedDateTime: SKIPPED (excluded field)
```

**Failure Points**:
- ❌ Any field value mismatch
- ❌ Missing fields in incoming payload

---

### Phase 4: Validation Layer 2 - RavenDB vs Outgoing

**Objective**: Verify the database stored the correct order data

**Flow**:
1. Receive `orderKey` and `outgoingPayload` from Phase 1
2. Initialize retry loop: `maxRetries = 10`, `retryDelayMs = 1000`
3. Loop:
   - Attempt: Query RavenDB via REST API
     ```
     GET http://localhost:9900/databases/ScaleIntegration/queries
     Body: from Orders where OrderKey = 'POS0013:928673709'
     ```
   - Response received?
     - ✅ **YES**: Extract document JSON → go to comparison
     - ❌ **NO**: Increment retry count, wait 1000ms, loop again
   - Max retries exceeded?
     - ✅ **NO**: Continue retrying
     - ❌ **YES**: Fail validation (document not found)
4. Compare RavenDB document vs outgoing payload using `JsonComparator`
5. Log all findings to ExtentReport
6. Return boolean: `validationPassed`

**Retry Strategy**:
```
Attempt 1: Query immediately
Attempt 2-10: Wait 1000ms between retries (9 seconds total retry window)
Failure: After 10 attempts (11 total seconds elapsed)
```

**Why Retry?**:
- RavenDB persistence is asynchronous
- Network latency can delay indexing
- Document may not be immediately queryable after API call

**Failure Points**:
- ❌ Cannot connect to RavenDB
- ❌ Document not found after 10 retries
- ❌ Retrieved document doesn't match outgoing payload

---

### Phase 5: Validation Layer 3 - Sales Panel vs Outgoing

**Objective**: Verify the POS UI captured the order correctly

**Flow**:
1. Receive `salesPanelJson` from Phase 2 and `outgoingPayload` from Phase 1
2. Normalize sales panel structure to match payload structure:
   - Extract item names (remove quantity prefix)
   - Parse quantities
   - Map children array
   - Handle special cases:
     - `*NO` prefix (modifications)
     - `*` prefix (modifications)
     - Packaging items (REUSABLE-PACKAGING, SINGLEUSE-PACKAGING)
3. Compare normalized panel vs outgoing payload:
   - ✅ Name matches
   - ✅ Quantity matches
   - ✅ All children present
   - ✅ Modification flags match
4. Log all findings to ExtentReport
5. Return boolean: `validationPassed`

**Name Normalization Example**:
```
Sales Panel:    "2 Big Mac" → name: "Big Mac", quantity: 2
Payload:        Name: "Big Mac", Quantity: 2
Result:         ✅ Match
```

**Children Normalization Example**:
```
Sales Panel:    "*NO Pickles" → name: "Pickles", isModification: true
Payload:        Name: "Pickles", IsModification: true
Result:         ✅ Match
```

**Failure Points**:
- ❌ Item name mismatch
- ❌ Quantity mismatch
- ❌ Child items missing
- ❌ Modification flags don't match

---

### Phase 6: Report Generation

**Objective**: Create comprehensive HTML report with all validation results

**Report Structure**:

```
ExtentSpark Report
├─ Test 1: Outgoing Payload
│  └─ Pretty-printed JSON
├─ Test 2: Incoming Payload
│  └─ Pretty-printed JSON
├─ Test 3: RavenDB Payload
│  └─ Pretty-printed JSON + OrderKey
├─ Test 4: Sales Panel Captured
│  └─ Table format (Name | Qty | Price | Children)
├─ Test 5: Validation 1 - Outgoing vs Incoming
│  ├─ Field-by-field comparison table
│  ├─ Status: ✅ PASS / ❌ FAIL
│  └─ Details: Mismatches (if any)
├─ Test 6: Validation 2 - RavenDB vs Outgoing
│  ├─ Field-by-field comparison table
│  ├─ Status: ✅ PASS / ❌ FAIL
│  └─ Details: Mismatches (if any)
└─ Test 7: Validation 3 - Sales Panel vs Outgoing
   ├─ Item-by-item comparison
   ├─ Children comparison
   ├─ Status: ✅ PASS / ❌ FAIL
   └─ Details: Mismatches (if any)
```

**Report File Location**:
```
C:\CafeUX\reports\us_scaleIntegration_SalesPanelVsLog_28_May_2026_14_30_45_123.html
```

**Filename Convention**:
```
us_scaleIntegration_SalesPanelVsLog_DD_Mon_YYYY_HH_MM_SS_mmm.html
```

---

## Sequential vs Parallel Operations

### Sequential Operations (Must Run in Order)
```
Phase 1 (Log Reading)
      ↓
Phase 2 (Browser Capture) ← Depends on Phase 1 (orderKey for validation)
      ↓
Phase 3 (Val Layer 1) ← Depends on Phase 1
      ↓
Phase 4 (Val Layer 2) ← Depends on Phase 1
      ↓
Phase 5 (Val Layer 3) ← Depends on Phase 1 + Phase 2
      ↓
Phase 6 (Report Gen) ← Depends on all validations
```

### Potential Parallel Opportunities (Not Currently Implemented)
```
Phase 3 (Val Layer 1) ─┐
                       ├─→ Phase 6 (Report Gen)
Phase 4 (Val Layer 2) ─┤
                       └─→ 
Phase 5 (Val Layer 3) ─┘
```
*Could be parallelized, but currently serial for simplicity*

---

## Error Handling & Recovery

### Phase 1 Failure: Log Not Found
```
❌ Log Reading fails
   ├─ Report generated showing ERROR
   ├─ Phase 2-6 SKIPPED
   └─ HTML report indicates "No log data available"
```

### Phase 2 Failure: Browser Cannot Launch
```
❌ Browser fails to launch
   ├─ ValidationLayer 3 SKIPPED
   ├─ Phases 1, 3, 4 proceed normally
   └─ HTML report shows "Sales Panel: NOT CAPTURED"
```

### Phase 4 Failure: RavenDB Not Responding
```
❌ RavenDB unreachable after 10 retries
   ├─ ValidationLayer 2 FAILS
   ├─ Phases 1, 3, 5 proceed normally
   └─ HTML report shows "RavenDB: DOCUMENT NOT FOUND"
```

### Partial Failure Handling
- Each validation layer is independent
- Failure in Layer N does not stop execution of Layer N+1
- Report aggregates all results, even if some validations fail
- User can see which layers passed and which failed

---

## Data Transformation Pipeline

### Data Flow Through Phases

```
Phase 1 Output:
├─ outgoingPayload: {Order: {POSOrderKey, Items[]}}
├─ incomingPayload: {Order: {POSOrderKey, Items[]}}
└─ orderKey: "POS0013:928673709"

Phase 2 Output:
└─ salesPanelJson: [{name, displayName, quantity, price, children[]}]

Phase 3 Input:
├─ outgoingPayload (from Phase 1)
└─ incomingPayload (from Phase 1)

Phase 3 Output:
└─ validation1Result: {passed: boolean, mismatches: [{field, actual, expected}]}

Phase 4 Input:
├─ outgoingPayload (from Phase 1)
├─ orderKey (from Phase 1)
└─ retry loop: max 10 attempts, 1s delay

Phase 4 Output:
├─ ravenDbPayload: {OrderKey, Items[]}
└─ validation2Result: {passed: boolean, mismatches: [{field, actual, expected}]}

Phase 5 Input:
├─ salesPanelJson (from Phase 2)
└─ outgoingPayload (from Phase 1)

Phase 5 Processing:
├─ Normalize salesPanelJson structure
└─ Compare with outgoingPayload

Phase 5 Output:
└─ validation3Result: {passed: boolean, itemMatches: [{name, quantity, status}]}

Phase 6 Input:
├─ outgoingPayload
├─ incomingPayload
├─ ravenDbPayload
├─ salesPanelJson
├─ validation1Result
├─ validation2Result
└─ validation3Result

Phase 6 Output:
└─ HTML Report File (ExtentSpark format)
```

---

## Performance Characteristics

### Typical Execution Timeline

| Phase | Component | Typical Duration | Notes |
|-------|-----------|-------------------|-------|
| Phase 1.1 | Locate log folder | 50ms | Fast file system scan |
| Phase 1.2 | Find debug log | 100ms | Single file lookup |
| Phase 1.3-1.6 | Parse payloads | 200ms | Depends on log file size |
| **Phase 1 Total** | **Log Reading** | **~350ms** | |
| Phase 2.1 | Browser launch | 2-3s | Chromium startup |
| Phase 2.2-2.4 | Navigate & capture | 2-5s | POS responsiveness |
| Phase 2.5 | Browser close | 500ms | Cleanup |
| **Phase 2 Total** | **Browser Capture** | **~5-8s** | |
| Phase 3 | Val Layer 1 | 100-500ms | JSON comparison size |
| Phase 4 | Val Layer 2 | 1-11s | RavenDB retry logic |
| Phase 5 | Val Layer 3 | 200-1000ms | Normalization & comparison |
| Phase 6 | Report gen | 500-2000ms | HTML generation |
| **Total** | **Full Execution** | **~8-20s** | Dominated by browser & RavenDB |

### Performance Bottlenecks

1. **Browser Automation** (5-8s)
   - Chromium launch is slow (~2-3s)
   - POS page load varies by network

2. **RavenDB Retry Loop** (up to 11s)
   - If document not persisted yet, waits through retries
   - Network latency adds to each attempt

3. **Report Generation** (500-2000ms)
   - Depends on payload size
   - ExtentSpark HTML formatting

---

## Debug Tracing Points

### Key Trace Points for Troubleshooting

```
Trace Point 1 (Phase 1):
└─ Log file path: C:\latest\Out\Logs\LIN51012401\logfile_20260528_143000.log
└─ Outgoing payload size: 2.5 KB
└─ Incoming payload size: 2.5 KB
└─ OrderKey extracted: POS0013:928673709

Trace Point 2 (Phase 2):
└─ Browser launched: Chromium v120
└─ POS URL: http://localhost:8123/Pos/POS0013/
└─ Sales panel found: YES
└─ Items captured: 3
└─ Total children: 8

Trace Point 3 (Phase 3):
└─ Outgoing payload records: 3
└─ Incoming payload records: 3
└─ Fields compared: 15
└─ Mismatches: 0
└─ Result: ✅ PASS

Trace Point 4 (Phase 4):
└─ RavenDB query attempt: 1
└─ Document found: YES (attempt 1)
└─ RavenDB payload records: 3
└─ Fields compared: 15
└─ Mismatches: 0
└─ Result: ✅ PASS

Trace Point 5 (Phase 5):
└─ Sales panel items: 3
└─ Payload items: 3
└─ Item name matches: 3
└─ Quantity matches: 3
└─ Children matches: 3
└─ Result: ✅ PASS

Trace Point 6 (Phase 6):
└─ Report HTML generated
└─ File: C:\CafeUX\reports\us_scaleIntegration_SalesPanelVsLog_28_May_2026_14_30_45_123.html
└─ File size: 450 KB
└─ Status: ✅ SUCCESS
```

---

## Failure Scenario Examples

### Scenario A: Outgoing vs Incoming Mismatch

```
Phase 1: ✅ Payloads extracted successfully
  ├─ Outgoing: {Items: [{Name: "Big Mac", Qty: 2}]}
  └─ Incoming: {Items: [{Name: "Big Mac", Qty: 1}]} ← Qty differs!

Phase 3: ❌ Validation Layer 1 FAILS
  └─ Mismatch detected:
     ├─ Field: Order.Items[0].Quantity
     ├─ Expected: 2 (from outgoing)
     ├─ Actual: 1 (from incoming)
     └─ Severity: ERROR

Report: Shows ❌ for ValLayer1, includes mismatch detail
```

### Scenario B: RavenDB Delay

```
Phase 4: Attempt to fetch RavenDB
  ├─ Attempt 1 (T+0s):   ❌ Document not found
  ├─ Attempt 2 (T+1s):   ❌ Document not found
  ├─ Attempt 3 (T+2s):   ❌ Document not found
  ├─ Attempt 4 (T+3s):   ✅ Document found!
  │                        └─ Retrieved, proceed to comparison

Phase 4: ✅ Validation Layer 2 PASSES
  └─ Document persisted, data matches
     └─ Total retry wait: 3 seconds (3 failed attempts + 1 success)
```

### Scenario C: Browser Cannot Launch

```
Phase 2: ❌ Browser launch FAILS
  └─ Error: Chromium not found at "C:\Program Files\Chromium\Application\chrome.exe"

Phase 5: ⏭️ Validation Layer 3 SKIPPED
  └─ Reason: Sales panel not captured

Report: Shows ⏭️ for ValLayer3, notes "Sales Panel: NOT CAPTURED"
        Layers 1 & 2 still show results if they passed
```

---

## Next Steps for Users

### After Report Generation

```
1. Open Generated HTML Report
   └─ C:\CafeUX\reports\us_scaleIntegration_SalesPanelVsLog_28_May_2026_*.html

2. Review Each Validation Layer
   ├─ Scroll to "Validation 1: Outgoing vs Incoming"
   ├─ Check if all fields match (✅ indicators)
   ├─ Review "Validation 2: RavenDB vs Outgoing"
   ├─ Check if database persisted correctly
   └─ Review "Validation 3: Sales Panel vs Outgoing"
       └─ Verify POS captured order correctly

3. Investigate Any ❌ Failures
   ├─ Check actual vs expected values in report
   ├─ Look for specific field mismatches
   ├─ Review "Mismatch Details" section
   └─ Determine root cause (POS UI issue, API issue, DB issue, etc.)

4. Diagnostic Actions (if failures found)
   ├─ Check POS system logs
   ├─ Check API logs
   ├─ Check RavenDB database
   └─ Rerun Scale API validation after fixes
```

---

## Summary Table: Execution at a Glance

| Phase | Duration | Input | Output | Key Operation | Failure Impact |
|-------|----------|-------|--------|----------------|----------------|
| 1 | ~350ms | Log file path | Payloads + OrderKey | File I/O + JSON parse | All other phases skipped |
| 2 | ~5-8s | POS URL | Sales panel JSON | Browser automation | Layer 3 validation skipped |
| 3 | ~200ms | Both payloads | Comparison result | JSON recursive compare | Critical (API layer) |
| 4 | ~1-11s | OrderKey + payload | RavenDB data + result | API query + retry | Critical (DB layer) |
| 5 | ~200ms | Sales panel + payload | Comparison result | Name/qty/children match | Affects user trust |
| 6 | ~500ms | All results | HTML report | ExtentSpark generation | Report not created |

---

## Related Documentation

- **General Overview**: [Scale_API_Integration_Documentation.md](Scale_API_Integration_Documentation.md)
- **Source Code**: `src/main/java/Scale_API/readLogFile/`
- **Generated Reports**: `reports/` directory
- **Test Integration**: `src/main/java/SesameCTR/ScaleAPI_SampleDTCTR.java`

---

**Last Updated**: May 28, 2026

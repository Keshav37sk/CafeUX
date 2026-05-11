# 🖥️ Multi-Tab Architecture — Deep Dive

## The Problem We Solved

In the original design, **all nodes (FC, KVS, ORB, FCX) shared a single `McdPage` (browser tab)**. So when the test navigated to KVS to validate, it would literally leave the FC POS screen. Then to validate ORB, it would leave KVS. Each navigation destroyed the previous context. This was especially painful with `invocationCount=10` — the test was essentially playing musical chairs with one browser tab.

```
❌ OLD FLOW (Single Tab)
Browser Tab 1 → FC → [navigate] → KVS → [navigate] → ORB → [navigate] → back to FC
                          ☠️ Previous page lost on every navigate
```

---

## The Solution — How We Built It

### Step 1: Multiple `McdPage` Objects in `PlaywrightManager`

```java
// PlaywrightManager.java
@Getter
protected McdPage page;       // ← default/fallback tab
protected McdPage FCpage;     // ← dedicated FC POS tab
protected McdPage KVSpage;    // ← dedicated KVS (MFY1/MFY2) tab
protected McdPage Orbpage;    // ← dedicated ORB tab
protected McdPage DTOTpage;   // ← reserved for DT Order Taker
protected McdPage DTCSpage;   // ← reserved for DT Customer Screen
```

### Step 2: Create All Tabs at Session Start

```java
// startPlaywrightSession() — called once in @BeforeSuite
page    = new McdPage(browserManager.getBrowser());   // Tab 1
FCpage  = new McdPage(browserManager.getBrowser());   // Tab 2
KVSpage = new McdPage(browserManager.getBrowser());   // Tab 3
Orbpage = new McdPage(browserManager.getBrowser());   // Tab 4
```

> 💡 **Key insight:** Each `new McdPage(browserManager.getBrowser())` opens a **new browser context/tab** backed by the same Chromium instance. They are independent — navigating one does not affect others.

### Step 3: The Router — `getPageForNode(String node)`

```java
public McdPage getPageForNode(String node) {
    switch (node.trim().toUpperCase()) {
        case "FC":   return FCpage;
        case "KVS":  return KVSpage;
        case "ORB":  return Orbpage;
        case "DTOT": return DTOTpage;
        case "DTCS": return DTCSpage;
        default:     return page;      // ← fallback to default
    }
}
```

Think of this as a **switchboard** — given a node name, it hands back the correct tab.

---

## Step 4: How Test Classes Use It

```java
// CTR_T80774_Heracross.java — @Test method
POSActionBaseLegacy FCPage  = POSActionsFactoryLegacy.getInstance(prop, market, "FC");
POSActionBaseLegacy kvsPage = POSActionsFactoryLegacy.getInstance(prop, market, "KVS");
POSActionBaseLegacy fcxPage = POSActionsFactoryLegacy.getInstance(prop, market, "FCX");
POSActionBaseLegacy orbPage = POSActionsFactoryLegacy.getInstance(prop, market, "ORB");
```

Each `getInstance(prop, market, "FC")` internally calls:
```java
// POSActionBaseLegacy constructor
page = PlaywrightManager.getInstance().getPageForNode(nodeName);
//        ↑ Returns FCpage, KVSpage, Orbpage etc. — NOT the same object
```

So `FCPage.page` ≠ `kvsPage.page` ≠ `orbPage.page` — **they are different tab references**.

---

## Step 5: Parallel Tab Launching

```java
// All 4 tabs navigate simultaneously (sequentially in code, but independently in browser)
FCPage.launchURL("FC");     // Tab 2 → http://localhost:8123 (POS)
kvsPage.launchURL("MFY1");  // Tab 3 → http://<kvs-ip>/mfy1
fcxPage.launchURL("FCX");   // Tab 3 → http://<fcx-ip>
orbPage.launchURL("ORB");   // Tab 4 → http://<orb-ip>
```

---

## Step 6: Smart Skip on Re-Iteration

Because `invocationCount=10`, `launchURL` is called 10 times. Without protection, it would reload FC POS 10 times and re-login each time. This is avoided:

```java
// launchURL() — inside POSActionBaseLegacy
if (baseURL.contains("FC") &&
    page.getByLocator(prop.getProperty("pos.Change")).isVisible()             // ← On tender screen?
    || page.getByLocator(prop.getProperty("pos.cashierLoginInfo")).isVisible() // ← Already logged in?
) {
    LoggerHelper.info("POS screen already loaded, skipping navigation.");
    // ✅ No navigate(), no login — just continue
} else {
    page.navigate(baseURL);  // First time only
}
```

---

## Complete Flow Diagram

```
@BeforeSuite → startPlaywrightSession()
│
├── Chromium Browser (1 instance)
│     ├── Tab 1 (page)    → Default/Fallback
│     ├── Tab 2 (FCpage)  → FC POS  [http://localhost:8123]
│     ├── Tab 3 (KVSpage) → KVS MFY1/MFY2  [http://<kvs-ip>]
│     └── Tab 4 (Orbpage) → ORB  [http://<orb-ip>]
│
@Test (invocationCount=10) → Each iteration:
│
├── FCPage.launchURL("FC")    → Tab 2 navigates to POS (only iter 1 does full login)
├── kvsPage.launchURL("MFY1") → Tab 3 navigates to KVS
├── orbPage.launchURL("ORB")  → Tab 4 navigates to ORB
│
├── FCPage.selectMeal(...)        ← operates on Tab 2 only
├── FCPage.takeOutTotal()         ← operates on Tab 2 only
├── FCPage.selectExactCash()      ← operates on Tab 2 only
│
├── kvsPage.kvsValidateGeneralInformation("FC","MFY1","Paid") ← Tab 3
├── kvsPage.kvsValidateGeneralInformation("FC","FCX1","Paid") ← Tab 3
├── orbPage.validateORB("orb","InProgress")                   ← Tab 4
│
├── kvsPage.serveOrder("kvs")           ← Tab 3
├── kvsPage.miniOrbValidation("MiniOrb") ← Tab 3
│
@AfterMethod → cleanUp("FC") → Tab 2 (never touches Tab 3 or 4)
```

---

## Why This Architecture Works

| Concern | How It's Handled |
|---------|-----------------|
| Tab isolation | Each `McdPage` is a separate browser context — navigating one never affects another |
| Session lifecycle | Single `PlaywrightManager` singleton — tabs created once, reused across all 10 iterations |
| Node routing | `getPageForNode()` acts as a central switchboard — zero hardcoding in test classes |
| Login efficiency | `loginUser()` checks if already logged in — skips re-login on iterations 2–10 |
| Fallback safety | If a node-specific page is null, falls back to the default `page` object |
| Thread safety | `PlaywrightManager` uses `synchronized` methods — safe for future parallel execution |


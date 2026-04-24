# 🏗️ Legacy Library Isolation — Deep Dive

## What Does "Isolated" Mean Here?

The modern test framework lives in `sesame_library` and is **6907 lines of code** built for the current POS UI (SesameUX). The legacy POS runs a **completely different UI** — different locators, different HTML structure, different login flow, different sales panel format. Using the modern library for legacy tests would either break both or require ugly if/else branching everywhere.

The solution: **build a separate, parallel library** under `sesame_legacy_library` that mirrors the modern one's interface but works independently under the hood.

---

## Side-by-Side Comparison: Modern vs Legacy Stack

```
sesame_library/                        sesame_legacy_library/
├── POSActionsBase.java     ←→         ├── POSActionBaseLegacy.java
├── POSActionsFactory.java  ←→         ├── POSActionsFactoryLegacy.java
└── (uses posOperations/               └── SalesPanelInfoLegacy.java
         SalesPanelInfo.java)
```

| Aspect | Modern (`sesame_library`) | Legacy (`sesame_legacy_library`) |
|--------|--------------------------|----------------------------------|
| Constructor | `POSActionsBase(prop, market)` — 2 params | `POSActionBaseLegacy(prop, market, nodeName)` — 3 params |
| Page resolution | `PlaywrightManager.getPage()` — always default tab | `PlaywrightManager.getPageForNode(nodeName)` — node-specific tab |
| Sales panel reader | `SalesPanelInfo` — parses full order text (subtotal, tax, total, products) | `SalesPanelInfoLegacy` — focused only on order number extraction |
| Properties file | `us.properties` | `us_legacy.properties.properties` layered on top |
| Login flow | Different method chain | `loginUser() → gotoManagerMenu() → loginCashier()` — legacy-specific |

---

## The 3 Classes in Detail

---

### 1️⃣ `POSActionsFactoryLegacy` — The Entry Point

```java
// sesame_legacy_library/POSActionsFactoryLegacy.java
public class POSActionsFactoryLegacy {
    public static POSActionBaseLegacy getInstance(Properties prop, String market, String nodeName) {
        return new POSActionBaseLegacy(prop, market, nodeName);
    }
}
```

**Compare to modern factory:**
```java
// sesame_library/POSActionsFactory.java
public class POSActionsFactory {
    public static POSActionsBase getInstance(Properties prop, String market) {
        return new POSActionsBase(prop, market);  // ← No nodeName, always default page
    }
}
```

**Why it matters:**
- The factory is the **only entry point** test classes use — they never `new` a class directly
- Adding `nodeName` as a 3rd parameter is what enables multi-tab (the tab binding happens inside the constructor)
- Test classes stay clean:

```java
// CTR_T80774_Heracross.java — Before (mixed modern + legacy)
POSActionsBase page = POSActionsFactory.getInstance(prop, market);       // modern
POSActionBaseLegacy pos = new POSActionBaseLegacy(prop, market);         // legacy — direct new, wrong

// After (pure legacy factory)
POSActionBaseLegacy FCPage  = POSActionsFactoryLegacy.getInstance(prop, market, "FC");
POSActionBaseLegacy kvsPage = POSActionsFactoryLegacy.getInstance(prop, market, "KVS");
```

---

### 2️⃣ `POSActionBaseLegacy` — The Core Library Class

This is the main workhorse. It has the **same public method names** as the modern `POSActionsBase` but with a completely different internal implementation for the legacy POS.

**Constructor — where the tab binding happens:**
```java
public POSActionBaseLegacy(Properties inProp, String inMarket, String nodeName) {
    prop = inProp;
    market = inMarket;
    this.nodeName = nodeName;

    // KEY LINE: binds this instance to the correct browser tab
    page = PlaywrightManager.getInstance().getPageForNode(nodeName);

    commonUtils = new CommonUtils(prop);
    posOps = PosOperationFactory.getInstance(prop, market);
    posValid = new POSValidation(prop);
}
```

**Fields — legacy-specific additions:**
```java
SalesPanelInfoLegacy panelInfo;     // ← Legacy version, NOT posOperations.SalesPanelInfo
String cachedOrbOrderNumber = "";   // ← New: stores ORB order number for MiniORB
String baseURL = "";                // ← Navigation state
String nodeName = "";               // ← Which node this instance owns
```

The modern `POSActionsBase` uses:
```java
SalesPanelInfo panelInfo;           // ← posOperations.SalesPanelInfo — 200 line parser
RecallOrderInfo recallOrderInfo;    // ← Not in legacy
String shortCode;                   // ← Not in legacy
```

---

### 3️⃣ `SalesPanelInfoLegacy` — Why a New Class Was Needed

**The problem with the original `SalesPanelInfo`:**

The modern `SalesPanelInfo` (in `posOperations/`) is a **text block parser** — it takes the entire visible text of the sales panel and parses it line-by-line for products, subtotal, tax, and total. It expects a very specific text format from the modern SesameUX POS.

```java
// posOperations/SalesPanelInfo.java — Modern version
public SalesPanelInfo(String orderInfo) {  // ← Takes pre-read text string
    // 200 lines of complex line-by-line parsing
    // Expects: "Order #01\nLane 1\n1\nBig Mac\n$8.69\nSubtotal\n..."
}
```

This was **failing on legacy** because:
1. The legacy POS sales panel has a **different DOM/text structure**
2. The complex parser was crashing trying to parse text it wasn't designed for
3. Result: `panelInfo` was null → `panelInfo.getOrderNum()` → `NullPointerException`

**The solution — `SalesPanelInfoLegacy`:**

```java
// sesame_legacy_library/SalesPanelInfoLegacy.java
public class SalesPanelInfoLegacy {
    private final String rawSalesPanelText;
    private final int orderNum;

    public SalesPanelInfoLegacy(McdPage page, Properties prop) {
        // Reads directly from the page — no pre-reading step needed
        this.rawSalesPanelText = readSalesPanelText(page, prop);
        this.orderNum = extractOrderNum(rawSalesPanelText);
    }
}
```

**How it reads from the page (self-contained):**
```java
private String readSalesPanelText(McdPage page, Properties prop) {
    // Tries TWO locator keys — uses whichever is configured
    String locator = firstConfiguredValue(
        prop.getProperty("pos.orderNumber"),      // ← primary
        prop.getProperty("dt.salePanelOrderNum")  // ← fallback
    );
    return ActionHelper.getText(new McdLocator(page.getByLocator(locator)), "...");
}
```

**Smart order number extraction — handles 3 formats:**
```java
private int extractOrderNum(String rawText) {
    // Format 1: "Order #101" — most common
    Pattern orderPattern = Pattern.compile("(?i)order\\s*#\\s*(\\d+)");
    if (matcher.find()) return parseSafe(matcher.group(1));

    // Format 2: Just a plain number "101"
    if (trimmed.matches("\\d+")) return parseSafe(trimmed);

    // Format 3: Multi-line text — scan each line
    for (String line : rawText.split("\\R")) {
        // Check each line for order pattern or plain number
    }

    return 0; // Safe default — never throws
}
```

---

## How All 3 Work Together in the Test

```
CTR_T80774_Heracross.java
│
├── POSActionsFactoryLegacy.getInstance(prop, market, "FC")
│         │
│         └── new POSActionBaseLegacy(prop, market, "FC")
│                   │
│                   ├── page = getPageForNode("FC")  → FCpage (Tab 2)
│                   └── panelInfo type = SalesPanelInfoLegacy (not SalesPanelInfo)
│
├── FCPage.selectMeal(...)        → operates on FCpage tab
├── FCPage.takeOutTotal()         → operates on FCpage tab
│
├── kvsPage.kvsValidateGeneralInformation("FC", "MFY1", "Paid")
│         │
│         └── resolveCurrentOrderIdFromPos()
│                   │
│                   └── new SalesPanelInfoLegacy(FCpage, prop)
│                             │
│                             ├── Reads "Order #101" from legacy POS DOM
│                             ├── extractOrderNum() → 1
│                             └── Formats as → "Order #101"
│
└── orbPage.validateORB("orb", "InProgress")
          └── caches order number → cachedOrbOrderNumber = "101"
                    └── used later in miniOrbValidation()
```

---

## The Isolation Guarantee

```
sesame_library/                         sesame_legacy_library/
POSActionsBase.java                     POSActionBaseLegacy.java
    ↑                                       ↑
    Used by:                                Used by:
    - FCFunctional-*.xml tests              - CTR_T80774_Heracross.java
    - DTFunctional-*.xml tests              - (future legacy test classes)
    - FCSmoke.xml                           - CTR_T80774_Legacy suite

    Properties: us.properties              Properties: us.properties
                global.properties                    + us_legacy.properties.properties
                                                       (layered on top)
```

**A change in `POSActionsBase.java` (modern) can NEVER break a legacy test — they don't share the execution path.**

**A new locator in `us_legacy.properties.properties` is invisible to modern tests — the file is only loaded in `CTR_T80774_Heracross.setupEnv()`.**


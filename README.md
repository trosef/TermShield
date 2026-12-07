# TermShield
# TermShield — Life Insurance Quote Calculator

**Course:** COMP 5000  
**Authors:** Tommi Rose Fahy & Dominic Piccini  

TermShield is a Java web application that calculates, validates, stores, and compares term life insurance quotes. Built on a Model-View-Controller (MVC) architecture using Java Servlets, JSP, and XML technologies (DTD, XSD, and XSLT), the application performs server-side actuarial calculations and renders structured XML quote histories without relying on third-party CSS frameworks.

---

## Features

- **Server-Side Actuarial Quoting:** Calculates monthly, annual, and full-term cumulative premiums based on age bracket, gender, tobacco use, coverage amount ($100,000–$2,000,000), and policy term (10, 15, 20, or 30 years).
- **Dual-Layer Input Validation:** Combines immediate client-side JavaScript form checks with strict server-side validation in `QuoteServlet` and XML Schema (`XSD`) facets.
- **Persistent XML Quote Storage (CRUD):** Authenticated users can save quotes to `quotes.xml`, revisit individual quotes via URL rewriting (e.g., `quote?id=Q12`), modify existing parameters, or delete saved quotes.
- **XSLT Side-by-Side Comparison (`My Quotes`):** Transforms `quotes.xml` into an interactive comparison view sorted by monthly premium, featuring cross-document rate lookups (`document()`) and view modes for filtering all quotes versus smoker/non-smoker quotes.
- **Session & Cookie Authentication:** Supports user login/logout via `HttpSession` to isolate personal quote histories, alongside a 7-day "Remember Me" HTTP cookie.
- **Responsive Custom UI:** Uses a custom three-panel layout (Input Parameters, Premium Breakdown, and Visual Term Comparison) built with vanilla CSS and SVG/CSS bar visualizations.

---

## How It Works (Architecture & Request Flow)

TermShield follows a standard **Java Servlet + JSP MVC** lifecycle backed by an **XML data layer**:

### 1. Quote Calculation Flow (`QuoteServlet` → `Quote` → `result.jsp`)
1. **User Input (`index.jsp`):** The user enters demographic and policy parameters into the quote form. Client-side JavaScript validates numeric bounds before submission.
2. **Controller & Validation (`QuoteServlet`):** Receives the `POST /quote` request and re-validates every input on the server (age `18–65`, coverage `$100,000–$2,000,000`, term `10/15/20/30`, gender `M/F`, tobacco status). Invalid submissions return to `index.jsp` with error messages displayed via Expression Language (`${errors}`).
3. **XML Rate Lookup (`XmlRateDao`):** Locates the file path from `web.xml` (`<context-param>`) and queries `rates.xml` to retrieve the matching base monthly rate per $1,000 of coverage.
4. **Model Computation (`Quote.java`):** Instantiates a `Quote` JavaBean and computes:
   - $\text{Monthly Premium} = \left(\frac{\text{Coverage Amount}}{1000}\right) \times \text{Base Rate}$
   - $\text{Annual Premium} = \text{Monthly Premium} \times 12$
   - $\text{Total Term Cost} = \text{Annual Premium} \times \text{Term Years}$
5. **View Rendering (`result.jsp`):** `QuoteServlet` attaches the `Quote` object to the request scope (`request.setAttribute("quote", quote)`) and forwards to `result.jsp`, which displays the breakdown using `${quote.*}` EL tags and renders comparative term bars.

### 2. XML Data Layer, DTD & Schema Validation
All data resides in structured XML documents under the custom namespace `http://termshield.example.com/ns/insurance`:
- **`rates.xml`:** Stores baseline actuarial rates segmented by age bracket, gender, tobacco use, and term duration. Each `<rate>` node carries a unique XML `ID` (e.g., `id="R_30_39_M_NS_20"`).
- **`quotes.xml`:** Stores user-saved quotes linked to `rates.xml` via `IDREF` (`rateRef="R_30_39_M_NS_20"`), preserving an exact audit trail of which rate table produced each quote.
- **`termshield.dtd`:** Enforces document structure and validates `ID`/`IDREF` referential integrity between saved quotes and rate entries.
- **`termshield.xsd`:** Enforces strict data types and `<xs:restriction>` facets (`minInclusive`/`maxInclusive` for age and coverage; `<xs:enumeration>` for valid terms, gender, and tobacco values).

### 3. XSLT "My Quotes" Comparison (`my-quotes.xsl`)
- `quotes.xml` includes the `<?xml-stylesheet type="text/xsl" href="my-quotes.xsl"?>` processing instruction.
- **Cross-Document Lookup:** Uses XPath `document('rates.xml')` to look up each quote's `@rateRef` and display the underlying base rate per $1,000.
- **Sorting & Formatting:** Sorts quotes ascending by monthly cost (`<xsl:sort>`) and formats currency outputs via `format-number(..., '$#,##0.00')`.
- **View Modes:** Supports switching between viewing all saved quotes and filtering by smoker vs. non-smoker status, with direct links to inspect (`quote?id=...`), edit, or delete entries.

### 4. Authentication & Shared Layout
- **`AuthServlet` (`/login`, `/logout`):** Authenticates users against `users.xml`, stores the active username in `HttpSession`, and manages an optional 7-day `HttpOnly` cookie for returning users.
- **Shared JSP Includes:** `header.jsp` and `footer.jsp` provide consistent navigation and session status across all views, using `response.encodeURL()` / `<c:url>` for URL rewriting.

---

## Project Structure

```text
TermShield/
├── src/main/java/com/termshield/
│   ├── controller/
│   │   ├── AuthServlet.java        # Login, logout, session & Remember Me cookie handling
│   │   ├── QuoteServlet.java       # Server-side validation, calculation, & quote CRUD
│   │   └── MyQuotesServlet.java    # Serves filtered XML/XSLT quote comparison view
│   ├── dao/
│   │   ├── XmlRateDao.java         # JAXP parser for reading actuarial rates from rates.xml
│   │   └── XmlQuoteDao.java        # Thread-safe XML CRUD operations on quotes.xml
│   └── model/
│       └── Quote.java              # JavaBean holding inputs, rate reference, & cost calculations
└── src/main/webapp/
    ├── index.jsp                   # Main quote calculator form & client-side validation
    ├── login.jsp                   # User login form with Remember Me option
    ├── xml/
    │   └── my-quotes.xsl           # XSLT stylesheet for side-by-side quote comparison
    └── WEB-INF/
        ├── web.xml                 # Servlet mappings, welcome file, context-params, error pages
        ├── data/
        │   ├── rates.xml           # Actuarial rate tables (ID-indexed)
        │   ├── quotes.xml          # Saved user quotes (IDREF-linked + xml-stylesheet)
        │   ├── users.xml           # Registered user accounts
        │   ├── termshield.dtd      # DTD enforcing ID/IDREF relationships
        │   └── termshield.xsd      # XML Schema enforcing input range & enum facets
        └── views/
            ├── result.jsp          # MVC result display using EL (${quote.*}) & term bars
            ├── error.jsp           # Custom 404/500 error page
            └── includes/
                ├── header.jsp      # Shared navigation header with URL rewriting
                └── footer.jsp      # Shared page footer

# Use cases

Diagram: `diagrams/use-cases.puml`. Status: ✅ implemented, ⏳ planned (T-012 subtask or later stage).

| # | Use case | Main flow | Alternatives / errors | Status |
| --- | --- | --- | --- | --- |
| UC1 | Scan barcode | Point the camera at an EAN/UPC barcode; the app reads it and opens the product (UC4). | Unreadable or cancelled scan, unsupported format, or scanner unavailable → matching message. | ✅ Google Code Scanner; ⏳ CNN/TFLite reader (D-040) |
| UC2 | Enter barcode manually | Type the digits on the Scan screen; the format follows from the length and the check digit is validated, then the product opens (UC4). | Invalid length, non-digits or check digit → inline error, nothing sent. | ✅ T-012/S4 |
| UC3 | Search by name | Type a product name in the same Scan field (anything that isn't only digits); the app lists matching catalog products, and tapping one opens it (UC4). Not personalized. | No close matches → "No close matches" with a hint to try the brand or English name; offline → Try again. | ✅ T-012/S5 |
| UC4 | View product | Show name, brand, category, picture, source and attribution, then the recommendations (UC5). | Unknown product → UC8 offer; sources or backend unavailable → Try again. | ✅ |
| UC5 | View recommendations | Show 10 diverse similar products; after 3 distinct products they become "For you". Tap one to open it (UC4). | Empty or unavailable → separate state; the product stays visible. | ✅ |
| UC6 | See why it was recommended | Each recommendation on a product screen shows one short reason under its card: "Because you viewed X", "Something different, for variety", "Same kind of product" or "Similar to the scanned product" (D-046). Search results have none. | — | ✅ T-012/S6 |
| UC7 | Rate a recommendation | Tap 👍 or 👎 on the shown product's card or on any result card (product or search results); tapping it again removes the rating. Ratings stay on the phone, the newest per product counts, and the next request uses them: likes shape "For you", disliked products are no longer recommended (D-047). | Clearing history clears ratings too. | ✅ T-012/S7 |
| UC8 | Add unknown product to Open Food Facts | On "Product not found", tap "Add it to Open Food Facts": the browser opens OFF's add-product form for that barcode (`/cgi/product.pl?type=add&code=…`); OFF asks for a free account first (D-049). | In-store codes get no button; no browser → message. | ✅ T-012/S8 |
| UC9 | View analytics | Show "you vs themes" (PCA map), top themes, data sources and 14-day activity. | No history → empty state; map unavailable → message. | ✅ |
| UC10 | View history | List viewed products (last 50, up to 90 days); tap one to open it (UC4). | Empty history → empty state. | ✅ |
| UC11 | Clear history | Confirm, then delete history, analytics and personalization data on the phone. | Cancel → nothing changes. | ✅ |

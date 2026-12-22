rootProject.name = "webshop"

include("gateway")          // port 8080 — the only public front door
include("product-service")  // port 8081 — the catalogue
include("main-service")     // port 8082 — orders, customers, checkout

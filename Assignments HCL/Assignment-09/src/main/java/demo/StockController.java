package demo;

import org.slf4j.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
class StockController {
    private static final Logger LOG = LoggerFactory.getLogger(StockController.class);
    private final StockService stock;

    StockController(StockService stock) {
        this.stock = stock;
    }

    @GetMapping("/stock")
    ResponseEntity<Boolean> check(@RequestParam(required = false) String quantity) {
        if (quantity == null || !quantity.matches("[1-9][0-9]?|100")) {
            LOG.warn("Invalid stock quantity");
            return ResponseEntity.badRequest().build();
        }
        try {
            boolean available = stock.available(Integer.parseInt(quantity));
            LOG.info("Stock checked");
            return ResponseEntity.ok(available);
        } catch (RuntimeException failure) {
            // Downstream exception messages may contain sensitive data.
            LOG.error("Stock lookup failed");
            return ResponseEntity.internalServerError().build();
        }
    }
}

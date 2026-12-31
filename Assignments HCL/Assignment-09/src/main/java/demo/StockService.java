package demo;

import org.springframework.stereotype.Service;

@Service
class StockService {
    boolean available(int quantity) {
        return quantity <= 50;
    }
}

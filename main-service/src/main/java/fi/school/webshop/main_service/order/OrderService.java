package fi.school.webshop.main_service.order;

import fi.school.webshop.main_service.catalogue.CatalogueClient;
import fi.school.webshop.main_service.catalogue.CatalogueClient.ProductInfo;
import fi.school.webshop.main_service.order.dto.CreateOrderRequest;
import fi.school.webshop.main_service.order.dto.OrderLineRequest;
import fi.school.webshop.main_service.order.dto.OrderResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orders;
    private final CatalogueClient catalogueClient;

    public OrderService(OrderRepository orders, CatalogueClient catalogueClient) {
        this.orders = orders;
        this.catalogueClient = catalogueClient;
    }

    public OrderResponse create(String username, CreateOrderRequest request) {
        Order order = new Order(username);
        order.setStatus(OrderStatus.PENDING);
        for (OrderLineRequest lineReq : request.lines()) {
            Long productId = lineReq.productId();
            // Was a local productRepository.findById: now a request to the Product Service.
            ProductInfo product = catalogueClient.fetchForOrder(productId);
            if (product == null)    throw new ProductNotFoundException(productId);
            if (!product.inStock()) throw new OutOfStockException(productId);
            // The authoritative price comes from the catalogue, never from the client.
            order.addLine(new OrderLine(productId, product.price(), lineReq.quantity()));
        }
        return OrderResponse.from(orders.save(order));
    }

    public OrderResponse findById(Long id, String username) {
        Order order = orders.findById(id)
            .orElseThrow(() -> new OrderNotFoundException(id));
        // Someone else's order looks the same as a missing one,
        // so ids can't be probed to find out which orders exist.
        if (!order.getUsername().equals(username)) {
            throw new OrderNotFoundException(id);
        }
        return OrderResponse.from(order);
    }

    public List<OrderResponse> findFiltered(String username, OrderStatus status, Instant since) {
        String statusName = (status != null) ? status.name() : null;
        return orders.findFiltered(username, statusName, since).stream()
            .map(OrderResponse::from)
            .toList();
    }
}

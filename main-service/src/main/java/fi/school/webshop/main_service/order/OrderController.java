package fi.school.webshop.main_service.order;

import fi.school.webshop.main_service.order.dto.CreateOrderRequest;
import fi.school.webshop.main_service.order.dto.OrderResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;
import java.net.URI;
import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> create(
        @Valid @RequestBody CreateOrderRequest request,
        Authentication auth,
        UriComponentsBuilder ucb
    ) {
        OrderResponse response = orderService.create(auth.getName(), request);
        URI location = ucb
            .path("/api/v1/orders/{id}")
            .buildAndExpand(response.id())
            .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    public OrderResponse findById(@PathVariable Long id, Authentication auth) {
        return orderService.findById(id, auth.getName());
    }

    @GetMapping
    public List<OrderResponse> list(
        Authentication auth,
        @RequestParam(required = false) OrderStatus status,
        @RequestParam(required = false) Instant since
    ) {
        return orderService.findFiltered(auth.getName(), status, since);
    }
}
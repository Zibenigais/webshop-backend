package fi.school.webshop.main_service.order.dto;

import fi.school.webshop.main_service.order.Order;
import fi.school.webshop.main_service.order.OrderStatus;
import java.time.Instant;
import java.util.List;

public record OrderResponse(
    Long id,
    String username,
    OrderStatus status,
    Instant createdAt,
    List<OrderLineResponse> lines
) {

    public static OrderResponse from(Order order) {
        List<OrderLineResponse> lineResponses = order.getLines().stream()
            .map(line -> new OrderLineResponse(
                line.getId(),
                line.getProductId(),
                line.getUnitPrice(),
                line.getQuantity()
            ))
            .toList();
        return new OrderResponse(
            order.getId(),
            order.getUsername(),
            order.getStatus(),
            order.getCreatedAt(),
            lineResponses
        );
    }
}

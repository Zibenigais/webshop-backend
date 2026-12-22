package fi.school.webshop.main_service.order;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("""
            SELECT o FROM Order o
            WHERE o.username = :username
              AND (:status IS NULL OR CAST(o.status AS string) = :status)
              AND (CAST(:since AS timestamp) IS NULL OR o.createdAt >= :since)
            ORDER BY o.createdAt DESC
            """)
    List<Order> findFiltered(
            @Param("username") String username,
            @Param("status") String status,
            @Param("since") Instant since);
}

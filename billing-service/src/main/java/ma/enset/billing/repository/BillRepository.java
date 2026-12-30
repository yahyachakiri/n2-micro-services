package ma.enset.billing.repository;

import ma.enset.billing.entities.Bill;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BillRepository extends JpaRepository<Bill, Long> {

    @Override
    @EntityGraph(attributePaths = "items")
    List<Bill> findAll();

    @Override
    @EntityGraph(attributePaths = "items")
    Optional<Bill> findById(Long id);
}

package sumdu.edu.ua.travel.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sumdu.edu.ua.travel.domain.TravelPlan;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TravelPlanRepository extends JpaRepository<TravelPlan, UUID>, JpaSpecificationExecutor<TravelPlan> {

    /** Пошук із фільтрами; власника завантажуємо одразу, щоб показати його у списку. */
    @Override
    @EntityGraph(attributePaths = "owner")
    Page<TravelPlan> findAll(Specification<TravelPlan> spec, Pageable pageable);

    @Query("select p from TravelPlan p join fetch p.owner where p.id = :id")
    Optional<TravelPlan> findWithOwnerById(@Param("id") UUID id);

    @EntityGraph(attributePaths = "owner")
    List<TravelPlan> findTop6ByPublicPlanTrueOrderByCreatedAtDesc();

    long countByPublicPlanTrue();
}

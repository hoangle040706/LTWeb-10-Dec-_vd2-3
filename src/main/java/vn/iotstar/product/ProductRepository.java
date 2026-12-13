package vn.iotstar.product;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {
    @Query("select p from Product p join fetch p.owner where (:ownerId is null or p.owner.id = :ownerId) and lower(p.name) like lower(concat('%', :term, '%'))")
    Page<Product> search(@Param("ownerId") Long ownerId, @Param("term") String term, Pageable pageable);
    long countByOwnerId(Long ownerId);
}

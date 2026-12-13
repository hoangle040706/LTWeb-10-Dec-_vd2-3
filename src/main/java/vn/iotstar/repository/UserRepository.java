package vn.iotstar.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.iotstar.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
    @Query("select u from User u join fetch u.role where lower(u.username) like lower(concat('%', :term, '%')) or lower(u.email) like lower(concat('%', :term, '%')) or lower(u.fullName) like lower(concat('%', :term, '%'))")
    Page<User> search(@Param("term") String term, Pageable pageable);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByUsernameIgnoreCase(String username);
    @EntityGraph(attributePaths = "role")
    Optional<User> findByEmailIgnoreCase(String email);
    @EntityGraph(attributePaths = "role")
    Optional<User> findByUsernameIgnoreCaseOrEmailIgnoreCase(String username, String email);
}

package cat.udl.eps.softarch.demo.repository;

import cat.udl.eps.softarch.demo.domain.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.data.rest.core.annotation.RestResource;

import java.util.List;

@RepositoryRestResource
public interface UserRepository extends CrudRepository<User, String>, PagingAndSortingRepository<User, String> {

  /* Interface provides automatically, as defined in
   * https://docs.spring.io/spring-data/commons/docs/current/api/org/springframework/data/repository/CrudRepository.html
   * and
   * https://docs.spring.io/spring-data/commons/docs/current/api/org/springframework/data/repository/PagingAndSortingRepository.html
   * the methods: count, delete, deleteAll, deleteById, existsById, findAll, findAllById, findById, save, saveAll,...
   *
   * Additional methods like findByUsernameContaining can be defined following:
   * https://docs.spring.io/spring-data/jpa/docs/current/reference/html/#jpa.query-methods.query-creation
   */

  @RestResource (exported = false)
  List<User> findByIdContaining(@Param("text") String text);

  // Admin only: WebSecurityConfig restricts /users/search/**
  Page<User> findByIdContainingIgnoreCase(@Param("text") String text, Pageable pageable);

  Page<User> findByIdContainingIgnoreCaseAndSuspended(@Param("text") String text,
                                                      @Param("suspended") boolean suspended, Pageable pageable);

  @RestResource (exported = false)
  boolean existsByEmail(String email);
}
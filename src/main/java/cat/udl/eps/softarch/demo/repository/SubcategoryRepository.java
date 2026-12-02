package cat.udl.eps.softarch.demo.repository;

import cat.udl.eps.softarch.demo.domain.Subcategory;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.data.rest.core.annotation.RestResource;

import java.util.List;
import java.util.Optional;

@RepositoryRestResource
public interface SubcategoryRepository extends CrudRepository<Subcategory, Long>, PagingAndSortingRepository<Subcategory, Long> {

    List<Subcategory> findByName(String name);

    @RestResource(exported = false)
    Optional<Subcategory> findByNameAndCategory_Name(String name, String categoryName);

    @RestResource(exported = false)
    boolean existsByNameAndCategory_Name(String name, String categoryName);
}

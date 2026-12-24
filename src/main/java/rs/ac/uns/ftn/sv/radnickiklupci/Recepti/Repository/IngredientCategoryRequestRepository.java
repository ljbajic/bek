package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.CategoryRequestStatus;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.IngredientCategoryRequest;

public interface IngredientCategoryRequestRepository
		extends JpaRepository<IngredientCategoryRequest, Long> {

	Page<IngredientCategoryRequest> findByRequestedBy_UsernameOrderByCreatedAtDesc(
			String username,
			Pageable pageable);

	Page<IngredientCategoryRequest> findByStatus(
			CategoryRequestStatus status,
			Pageable pageable);

	@Query("""
			SELECT r FROM IngredientCategoryRequest r
			WHERE LOWER(r.proposedName) LIKE LOWER(CONCAT('%', :term, '%'))
			   OR LOWER(r.ingredient.name) LIKE LOWER(CONCAT('%', :term, '%'))
			""")
	Page<IngredientCategoryRequest> search(
			@Param("term") String term,
			Pageable pageable);

	@Query("""
			SELECT r FROM IngredientCategoryRequest r
			WHERE r.status = :status
			  AND (LOWER(r.proposedName) LIKE LOWER(CONCAT('%', :term, '%'))
			    OR LOWER(r.ingredient.name) LIKE LOWER(CONCAT('%', :term, '%')))
			""")
	Page<IngredientCategoryRequest> searchByStatus(
			@Param("status") CategoryRequestStatus status,
			@Param("term") String term,
			Pageable pageable);
}

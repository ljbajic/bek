package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeType;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeTypeKind;

public interface RecipeTypeRepository extends JpaRepository<RecipeType, Long> {
	Page<RecipeType> findByKind(RecipeTypeKind kind, Pageable pageable);

	Page<RecipeType> findByKindAndNameContainingIgnoreCase(RecipeTypeKind kind, String name, Pageable pageable);

	boolean existsByKindAndNameIgnoreCase(RecipeTypeKind kind, String name);

	boolean existsByKindAndNameIgnoreCaseAndIdNot(RecipeTypeKind kind, String name, Long id);

	long countByKind(RecipeTypeKind kind);
}

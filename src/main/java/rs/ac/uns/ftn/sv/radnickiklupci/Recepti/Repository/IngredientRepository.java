package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Ingredient;

public interface IngredientRepository
        extends JpaRepository<Ingredient, Long> {

    Page<Ingredient> findByNameContainingIgnoreCase(
            String name,
            Pageable pageable);
}

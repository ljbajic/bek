package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.IngredientCategoryRequest;

public interface IngredientCategoryRequestRepository
		extends JpaRepository<IngredientCategoryRequest, Long> {
}

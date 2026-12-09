package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository;

import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.PantryItem;

public interface PantryRepository extends JpaRepository<PantryItem, Long> {

    @Query("""
        select distinct p.ingredient.id
        from PantryItem p
        where p.account.id = :accountId
        """)
    Set<Long> findIngredientIdsByAccountId(
            @Param("accountId") Long accountId);

    Page<PantryItem> findAllByAccount_Id(Long accountId, Pageable pageable);

    boolean existsByAccount_IdAndIngredient_Id(
            Long accountId,
            Long ingredientId);

    void deleteByAccount_IdAndIngredient_Id(
            Long accountId,
            Long ingredientId);
}
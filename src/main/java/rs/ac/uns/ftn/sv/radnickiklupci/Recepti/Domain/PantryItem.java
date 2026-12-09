package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain;

import java.io.Serializable;

import jakarta.persistence.*;

@Entity
@Table(
    name = "pantry_items",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"account_id", "ingredient_id"}))
public class PantryItem implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ingredient_id", nullable = false)
    private Ingredient ingredient;

    public PantryItem() {}

    public PantryItem(Account account, Ingredient ingredient) {
        this.account = account;
        this.ingredient = ingredient;
    }

    public Long getId() {
        return id;
    }

    public Account getAccount() {
        return account;
    }

    public Ingredient getIngredient() {
        return ingredient;
    }
}

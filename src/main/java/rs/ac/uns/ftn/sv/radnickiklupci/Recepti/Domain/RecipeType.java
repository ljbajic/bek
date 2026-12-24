package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
		name = "recipe_types",
		uniqueConstraints = @UniqueConstraint(columnNames = { "kind", "name" }))
public class RecipeType implements Serializable {
	private static final long serialVersionUID = 4257183615724611845L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(nullable = false)
	private RecipeTypeKind kind;

	@Column(nullable = false)
	private String name;

	public RecipeType() {}

	public RecipeType(RecipeTypeKind kind, String name) {
		this.kind = kind;
		this.name = name;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public RecipeTypeKind getKind() {
		return kind;
	}

	public void setKind(RecipeTypeKind kind) {
		this.kind = kind;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
}

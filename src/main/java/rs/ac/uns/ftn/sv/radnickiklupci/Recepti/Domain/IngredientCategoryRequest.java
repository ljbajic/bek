package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain;

import java.io.Serializable;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "ingredient_category_requests")
public class IngredientCategoryRequest implements Serializable {
	private static final long serialVersionUID = 5639173401886249760L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "proposed_name", nullable = false)
	private String proposedName;

	@Column(length = 500)
	private String description;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "ingredient_id", nullable = false)
	private Ingredient ingredient;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "requested_by_id", nullable = false)
	private Account requestedBy;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(nullable = false)
	private CategoryRequestStatus status = CategoryRequestStatus.PENDING;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "resolved_by_id")
	private Account resolvedBy;

	@Column(name = "resolved_at")
	private Instant resolvedAt;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "resolved_category_id")
	private IngredientCategory resolvedCategory;

	@Column(name = "admin_note", length = 500)
	private String adminNote;

	public IngredientCategoryRequest() {}

	public IngredientCategoryRequest(
			String proposedName,
			String description,
			Ingredient ingredient,
			Account requestedBy,
			Instant createdAt) {
		this.proposedName = proposedName;
		this.description = description;
		this.ingredient = ingredient;
		this.requestedBy = requestedBy;
		this.createdAt = createdAt;
	}

	public Long getId() {
		return id;
	}

	public String getProposedName() {
		return proposedName;
	}

	public String getDescription() {
		return description;
	}

	public Ingredient getIngredient() {
		return ingredient;
	}

	public Account getRequestedBy() {
		return requestedBy;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public CategoryRequestStatus getStatus() {
		return status;
	}

	public void setStatus(CategoryRequestStatus status) {
		this.status = status;
	}

	public Account getResolvedBy() {
		return resolvedBy;
	}

	public void setResolvedBy(Account resolvedBy) {
		this.resolvedBy = resolvedBy;
	}

	public Instant getResolvedAt() {
		return resolvedAt;
	}

	public void setResolvedAt(Instant resolvedAt) {
		this.resolvedAt = resolvedAt;
	}

	public IngredientCategory getResolvedCategory() {
		return resolvedCategory;
	}

	public void setResolvedCategory(IngredientCategory resolvedCategory) {
		this.resolvedCategory = resolvedCategory;
	}

	public String getAdminNote() {
		return adminNote;
	}

	public void setAdminNote(String adminNote) {
		this.adminNote = adminNote;
	}
}

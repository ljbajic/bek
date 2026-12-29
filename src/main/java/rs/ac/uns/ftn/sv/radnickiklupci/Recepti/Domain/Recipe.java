package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

@Entity
public class Recipe implements Serializable {
	private static final long serialVersionUID = -2525060616967191795L;
	@Id
	@GeneratedValue(strategy=GenerationType.TABLE)
	private Long id;
	@Column(nullable = false)
	private String title;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name="author_id", nullable=false)
	private Account author;
	private Double rating;
	private Date creationDate;
	private Integer dinerCount;
	private String image;
	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(
    	name = "recipe_type_assignments",
    	joinColumns = @JoinColumn(name = "recipe_id"),
    	inverseJoinColumns = @JoinColumn(name = "recipe_type_id"))
	private Set<RecipeType> types = new HashSet<>();

	@OneToMany(
    	mappedBy = "recipe",
    	cascade = CascadeType.ALL,
    	orphanRemoval = true)
	private Set<RecipeIngredient> ingredients = new HashSet<>();

	@Column(name = "preparation_time_minutes")
	private Integer preparationTimeMinutes;

	private String description;
	
	@ElementCollection
	@CollectionTable
	@OrderColumn
	private List<RecipeStep> steps = new ArrayList<>();
	
	@Embedded
	private RecipeOrigin origin;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "original_recipe_id")
	private Recipe original;
	
	@OneToMany(mappedBy = "original") // TODO: Nisam siguran da li bi uklanjanje originala trebalo da uzrokuje uništenje izvedenih?
	private Collection<Recipe> derived = new ArrayList<>();
	public Recipe() {}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public Account getAuthor() {
		return author;
	}

	public void setAuthor(Account author) {
		this.author = author;
	}

	public Double getRating() {
		return rating;
	}

	public void setRating(Double rating) {
		this.rating = rating;
	}

	public Date getCreationDate() {
		return creationDate;
	}

	public void setCreationDate(Date creationDate) {
		this.creationDate = creationDate;
	}

	public String getRecipeImage() {
		return image;
	}

	public void setRecipeImage(String recipeImage) {
		this.image = recipeImage;
	}

	public Set<RecipeType> getTypes() {
		return types;
	}

	public void setTypes(Set<RecipeType> types) {
		this.types = types;
	}

	public Set<RecipeIngredient> getIngredients() {
		return ingredients;
	}

	public void setIngredients(Set<RecipeIngredient> ingredients) {
		this.ingredients = ingredients;
	}

	public Integer getPreparationTimeMinutes() {
		return preparationTimeMinutes;
	}

	private int sumStepDurations() {
		if (steps == null) {
			return 0;
		}
		return steps.stream()
				.filter(Objects::nonNull)
				.map(RecipeStep::getDuration)
				.filter(Objects::nonNull)
				.mapToInt(Integer::intValue)
				.sum();
	}

	@PrePersist
	@PreUpdate
	private void updatePreparationTimeMinutes() {
		this.preparationTimeMinutes = sumStepDurations();
	}

	public RecipeOrigin getOrigin() {
		return origin;
	}

	public void setOrigin(RecipeOrigin origin) {
		this.origin = origin;
	}

	public List<RecipeStep> getSteps() {
		return steps;
	}

	public void setSteps(List<RecipeStep> steps) {
		this.steps = steps;
		updatePreparationTimeMinutes();
	}

	public Integer getDinerCount() {
		return dinerCount;
	}

	public void setDinerCount(Integer dinerCount) {
		this.dinerCount = dinerCount;
	}

	public Recipe getOriginal() {
		return original;
	}

	public void setOriginal(Recipe original) {
		this.original = original;
	}

	public Collection<Recipe> getDerived() {
		return derived;
	}

	public void setDerived(Collection<Recipe> derived) {
		this.derived = derived;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}
}
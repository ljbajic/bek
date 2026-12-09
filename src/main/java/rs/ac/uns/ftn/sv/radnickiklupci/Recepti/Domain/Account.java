package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain;

import java.io.Serializable;
import java.util.Collection;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.UniqueConstraint;

@Entity
public class Account implements Serializable {
	private static final long serialVersionUID = -6960481128465651546L;
	@Id
	@GeneratedValue(strategy=GenerationType.TABLE)
	private Long id;
	@Column(unique=true, nullable=false)
	private String email;
	@Column(unique=true, nullable=false)
	private String username;
	private String profilePictureExtension;
	private UserType userType;
	@Column(length = 64)
	private String region = "";
	@Column(length = 1024)
	private String biography = "";
	private String password; // hešovana
	@OneToMany(mappedBy = "author", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private Collection<Recipe> recipes;
	@OneToMany(mappedBy = "user", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
	private Collection<FavoriteRecipe> favorites;
	
	public Account() {}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public UserType getUserType() {
		return userType;
	}

	public void setUserType(UserType userType) {
		this.userType = userType;
	}

	public String getRegion() {
		return region;
	}

	public void setRegion(String region) {
		this.region = region;
	}

	public String getBiography() {
		return biography;
	}

	public void setBiography(String biography) {
		this.biography = biography;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getProfilePictureExtension() {
		return profilePictureExtension;
	}

	public void setProfilePictureExtension(String profilePictureExtension) {
		this.profilePictureExtension = profilePictureExtension;
	}
}

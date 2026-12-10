package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class RecipeOrigin implements Serializable {
	private static final long serialVersionUID = 4645933849403794024L;

	@Column(length = 120)
	private String country;

	@Column(length = 120)
	private String region;

	@Column(length = 120)
	private String city;

	private Double latitude;

	private Double longitude;

	public RecipeOrigin() {}

	public RecipeOrigin(String country, String region) {
		this.country = country;
		this.region = region;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public String getRegion() {
		return region;
	}

	public void setRegion(String region) {
		this.region = region;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public Double getLatitude() {
		return latitude;
	}

	public void setLatitude(Double latitude) {
		this.latitude = latitude;
	}

	public Double getLongitude() {
		return longitude;
	}

	public void setLongitude(Double longitude) {
		this.longitude = longitude;
	}
}

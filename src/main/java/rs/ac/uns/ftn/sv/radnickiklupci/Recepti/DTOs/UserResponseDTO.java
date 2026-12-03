package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Account;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.UserType;

import com.fasterxml.jackson.annotation.JsonProperty;

public class UserResponseDTO {
	private Long id;
	private String email;
	private String username;
	private UserType userType;
	private String region = "";
	private String biography = "";
	
	private String jwt = "";		// šalje se u login/register zahtevima	
	
	public UserResponseDTO() {}
	
	public UserResponseDTO(Account account) {
		this.id = account.getId();
		this.email = account.getEmail();
		this.username = account.getUsername();
		this.userType = account.getUserType();
		this.region = account.getRegion();
		this.biography = account.getBiography();
	}
	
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
	@JsonProperty("JWT")
	public String getJWT() {
		return jwt;
	}
	public void setJWT(String jwt) {
		this.jwt = jwt;
	}
	
}

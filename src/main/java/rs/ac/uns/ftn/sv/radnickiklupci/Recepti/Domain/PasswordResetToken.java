package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain;

import java.util.Date;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class PasswordResetToken {
	@Id
	private Long id;
	private Long userId;
	private String hash;
	private Date expiresAt;
	private Boolean used;
	
	public PasswordResetToken(Long userId, String hash, Date expiresAt) {
		this.userId = userId;
		this.hash = hash;
		this.expiresAt = expiresAt;
		this.used = false;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public String getHash() {
		return hash;
	}

	public void setHash(String hash) {
		this.hash = hash;
	}

	public Date getExpiresAt() {
		return expiresAt;
	}

	public void setExpiresAt(Date expiresAt) {
		this.expiresAt = expiresAt;
	}

	public Boolean getUsed() {
		return used;
	}

	public void setUsed(Boolean used) {
		this.used = used;
	}

	
}

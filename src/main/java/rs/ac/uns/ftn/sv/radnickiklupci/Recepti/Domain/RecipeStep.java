package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class RecipeStep {
	@Column(name = "step_id", unique = true)
	private String id = UUID.randomUUID().toString();
	public String title;
	public String content;
	public PreparationType type;
	public String image;
	public Integer duration; // minutes

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	public String getContent() {
		return content;
	}
	public void setContent(String content) {
		this.content = content;
	}
	public PreparationType getType() {
		return type;
	}
	public void setType(PreparationType type) {
		this.type = type;
	}
	public String getImage() {
		return image;
	}
	public void setImage(String image) {
		this.image = image;
	}
	public Integer getDuration() {
		return duration;
	}
	public void setDuration(Integer duration) {
		this.duration = duration;
	}
	
	
}

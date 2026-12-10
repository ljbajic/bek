package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Controllers;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.RecipeOriginGroupDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service.RecipeOriginGroupService;

@RestController
@RequestMapping("/api/recipes")
public class RecipeOriginGroupController {
	private final RecipeOriginGroupService groupService;

	public RecipeOriginGroupController(RecipeOriginGroupService groupService) {
		this.groupService = groupService;
	}

	@GetMapping("/by-origin")
	public List<RecipeOriginGroupDTO> grouped(
			@RequestParam(required = false) String country,
			@RequestParam(required = false) String region) {
		return groupService.grouped(country, region);
	}
}

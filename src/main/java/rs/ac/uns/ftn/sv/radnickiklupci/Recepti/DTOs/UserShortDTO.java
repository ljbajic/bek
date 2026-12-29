package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Account;

public record UserShortDTO(
		String username,
		String bio,
		String region
		) {

	public UserShortDTO(Account account) {
		this(account.getUsername(), account.getBiography(), account.getRegion());
	}

}

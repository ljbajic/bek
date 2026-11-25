package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Account;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.AccountRepository;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
	@Autowired
	AccountRepository accountRepository;
	
	@Override
	// Možda piše username, ali je u pitanju email
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		Optional<Account> ret = accountRepository.findByEmail(username);
		
		if (!ret.isEmpty()) {
			return org.springframework.security.core.userdetails.User
					.withUsername(username)
					.password(ret.get().getPassword())
					.roles(ret.get().getUserType().toString())
					.build();
		}
		
		throw new UsernameNotFoundException("User not found with this username: " + username);
	}
}

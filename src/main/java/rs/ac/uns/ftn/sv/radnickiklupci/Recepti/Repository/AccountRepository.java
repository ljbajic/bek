package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Account;

public interface AccountRepository extends JpaRepository<Account, Long>{
	Boolean existsByEmailIgnoreCase(String email);
	Boolean existsByUsernameIgnoreCase(String username);
	Optional<Account> findByEmail(String email);
	Optional<Account> findByUsername(String username);
}

package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Account;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.UserType;

public interface AccountRepository extends JpaRepository<Account, Long>{
	Boolean existsByEmailIgnoreCase(String email);
	Boolean existsByUsernameIgnoreCase(String username);
	Boolean existsByUserType(UserType userType);
	Optional<Account> findByEmail(String email);
	Optional<Account> findByEmailIgnoreCase(String email);
	Optional<Account> findByUsername(String username);
	List<Account> findByUserType(UserType userType);
}

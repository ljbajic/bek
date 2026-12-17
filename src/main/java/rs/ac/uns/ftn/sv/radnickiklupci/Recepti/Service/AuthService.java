package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import rs.ac.uns.ftn.sv.radnickiklupci.Exceptions.BadFormException;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.JWTTokenUtil;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.ChangePasswordDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.LoginDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.RegisterDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.UserResponseDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Account;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.UserType;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.AccountRepository;

@Service
public class AuthService {
	@Autowired
	AccountRepository accountRepository;
	@Autowired
	AuthenticationManager authenticationManager;
	@Autowired
	JWTTokenUtil jwtTokenUtil;
	@Autowired
	PasswordEncoder passwordEncoder;
	
	public UserResponseDTO Register(RegisterDTO rdto) {
		Map<String, String> errors = new LinkedHashMap<String, String>();
		
		if (accountRepository.existsByEmailIgnoreCase(rdto.email)) {
			errors.put("email", "inUse");
		}
		if (accountRepository.existsByUsernameIgnoreCase(rdto.username)) {
			errors.put("username", "inUse");
		}
		if (!errors.isEmpty()) {
			throw new BadFormException("Registration failed", errors);
		}
		
		Account novi = new Account();
		novi.setEmail(rdto.email);
		novi.setUsername(rdto.username);
		novi.setPassword(passwordEncoder.encode(rdto.password));
		novi.setUserType(UserType.USER);
		
		Account saved = accountRepository.save(novi);
		String token = jwtTokenUtil.generateToken(saved.getUsername(), saved.getUserType().name());
		UserResponseDTO urdto = new UserResponseDTO(saved);
		urdto.setJWT(token);
		return urdto;
	}
	
	public UserResponseDTO Login(LoginDTO ldto) {
		UsernamePasswordAuthenticationToken authReq = new UsernamePasswordAuthenticationToken(ldto.email(), ldto.password());
		Authentication auth = authenticationManager.authenticate(authReq);
		SecurityContext sc = SecurityContextHolder.getContext();
		sc.setAuthentication(auth);
		
		Account acc = accountRepository.findByEmail(ldto.email()).get();
		String token = jwtTokenUtil.generateToken(acc.getUsername(), acc.getUserType().name());
		UserResponseDTO urdto = new UserResponseDTO(acc);
		urdto.setJWT(token);
		return urdto;
	}
	
	public Boolean changePassword(String username, ChangePasswordDTO cpdto) {
		Optional<Account> oAcc = accountRepository.findByUsername(username);
		if (oAcc.isEmpty()) {
			throw new AuthenticationCredentialsNotFoundException("Username not found");
		}
		Account acc = oAcc.get(); 
		
		UsernamePasswordAuthenticationToken authReq = new UsernamePasswordAuthenticationToken(acc.getEmail(), cpdto.currentPassword());
		Authentication auth = authenticationManager.authenticate(authReq);
		
		acc.setPassword(passwordEncoder.encode(cpdto.newPassword()));
		accountRepository.save(acc);
		return true;
	}
}

package controllers;

import java.util.Objects;

import org.apache.logging.log4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import jakarta.security.auth.message.AuthException;
import jakarta.servlet.http.HttpServletRequest;

@RestController
public class JwtAuthenticationRestController {
	@Value("${sicurezza.header}")
	private String tokenHeader;
	
	@Autowired
	private AuthenticationManager authManager;
	
	@Autowired
	private JwtTokenUtil jwtUtil;
	
	@Autowired
	@Qualifier("customUserDetailsService")
	private UserDetailsService userDetailsService;
	
	private static final Logger logger = (Logger) LoggerFactory.getLogger(JwtAuthenticationRestController.class);
	
	@PostMapping(value="${sicurezza.uri}")
	public ResponseEntity<?> createAuthenticationToken(@RequestBody JwtTokenRequest authRequest) throws AuthenticationException{
		logger.info("Autenticazione e generazione token");
		
		authenticate(authRequest.getUsername(),authRequest.getPassword());
		final UserDetails userDetails = userDetails.loadUserByUsername(authRequest.getUsername());
		final String token = jwtUtil.generateToken(userDetails);
		
		logger.warn(String.format("Token: %s" ,token));
		return ResponseEntity.ok(new JwtTokenResponse(token));
	}
	
	@RequestMapping(value="${sicurezza.uri}",method=RequestMethod.GET)
	public ResponseEntity<?> refreshAndGetAuthToken(HttpServletRequest req){
		String authHeader = req.getHeader(tokenHeader);
		final String token = authHeader.substring(7);
		
		if(jwtUtil.canTokenBeRefreshed(token)) {
			String refreshedToken = jwtUtil.refreshToken(token);
			return ResponseEntity.ok(new JwtTokenResponse(refreshedToken));
		}else return ResponseEntity.badRequest().body(null);
	}
	
	@ExceptionHandler({AuthenticationException.class})
	public ResponseEntity<String> handleAuthException(AuthenticationException e){
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
	}
	
	private void authenticate(String username,String password) {
		Objects.requireNonNull(username);
		Objects.requireNonNull(password);
		
		try {
			authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username,password));
		}catch(DisabledException e) {
			logger.warn("Utente Disabilitato",e);
		}catch(BadCredentialsException e) {
			logger.warn("Credenziali non valide");
			throw new AuthenticationException("Credenziali non valide",e);
		}
	}
	

}

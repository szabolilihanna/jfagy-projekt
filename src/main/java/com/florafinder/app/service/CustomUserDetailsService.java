package com.florafinder.app.service;

import com.florafinder.app.model.AppUser;
import com.florafinder.app.repository.AppUserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Loads application users from the database for Spring Security HTTP Basic authentication.
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

  private final AppUserRepository appUserRepository;

  /**
   * Loads a user's security credentials and authorities by username.
   *
   * @param username the username identifying the user
   * @return Spring Security {@link UserDetails}
   * @throws UsernameNotFoundException if no user matches the given username
   */
  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    AppUser user = appUserRepository.findByUsername(username)
        .orElseThrow(() -> new UsernameNotFoundException(
            "Felhasználó nem található: " + username));

    return User.builder()
        .username(user.getUsername())
        .password(user.getPassword())
        .authorities(List.of(new SimpleGrantedAuthority("ROLE_USER")))
        .build();
  }
}

package com.florafinder.app.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.florafinder.app.model.AppUser;
import com.florafinder.app.repository.AppUserRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

/**
 * Unit tests for {@link CustomUserDetailsService}.
 */
@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

  @Mock
  private AppUserRepository appUserRepository;

  @InjectMocks
  private CustomUserDetailsService customUserDetailsService;

  @Test
  void loadUserByUsernameShouldReturnUserDetailsWhenUserExists() {
    AppUser appUser = AppUser.builder()
        .id(1L)
        .username("admin")
        .password("$2a$10$encodedPassword")
        .build();

    when(appUserRepository.findByUsername("admin")).thenReturn(Optional.of(appUser));

    UserDetails details = customUserDetailsService.loadUserByUsername("admin");

    assertThat(details.getUsername()).isEqualTo("admin");
    assertThat(details.getPassword()).isEqualTo("$2a$10$encodedPassword");
    assertThat(details.getAuthorities())
        .extracting(GrantedAuthority::getAuthority)
        .containsExactly("ROLE_USER");
  }

  @Test
  void loadUserByUsernameShouldThrowWhenUserDoesNotExist() {
    when(appUserRepository.findByUsername("unknown")).thenReturn(Optional.empty());

    assertThatThrownBy(() -> customUserDetailsService.loadUserByUsername("unknown"))
        .isInstanceOf(UsernameNotFoundException.class)
        .hasMessageContaining("unknown");
  }
}

package com.florafinder.app.repository;

import com.florafinder.app.model.AppUser;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA repository for {@link AppUser} entities.
 */
public interface AppUserRepository extends JpaRepository<AppUser, Long> {

  /**
   * Finds a user by unique username.
   *
   * @param username username to look up
   * @return optional matching user
   */
  Optional<AppUser> findByUsername(String username);
}

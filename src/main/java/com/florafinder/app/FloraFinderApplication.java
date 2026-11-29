package com.florafinder.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the FloraFinder Spring Boot application.
 */
@SpringBootApplication
public class FloraFinderApplication {

  /**
   * Starts the FloraFinder application.
   *
   * @param args command-line arguments
   */
  public static void main(String[] args) {
    SpringApplication.run(FloraFinderApplication.class, args);
  }
}

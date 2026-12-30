package org.example.domain.exceptions;

public class InvalidAccessTokenException extends RuntimeException {
  public InvalidAccessTokenException() {
    super("Invalid or expired access token");
  }
}
package org.example.adapters.out.http;

public class AuthorizerUnavailableException extends RuntimeException {

    public AuthorizerUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}

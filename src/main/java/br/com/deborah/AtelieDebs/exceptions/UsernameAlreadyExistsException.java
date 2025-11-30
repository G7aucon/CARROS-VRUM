package br.com.deborah.AtelieDebs.exceptions;

public class UsernameAlreadyExistsException extends IllegalArgumentException {
    public UsernameAlreadyExistsException(String message) {
        super(message);
    }
}

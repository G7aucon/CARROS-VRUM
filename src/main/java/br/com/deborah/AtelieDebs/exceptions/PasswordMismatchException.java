package br.com.deborah.AtelieDebs.exceptions;

public class PasswordMismatchException extends IllegalArgumentException {
    public PasswordMismatchException(String message) {
        super(message);
    }
}

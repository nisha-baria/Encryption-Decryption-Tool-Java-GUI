package com.secureapp.utility;

import com.secureapp.exception.CryptoException;

import java.nio.file.Files;
import java.nio.file.Path;

public class InputValidator {

    public static void validateTextInput(String text, char[] password) throws CryptoException {
        if (text == null || text.trim().isEmpty()) {
            throw new CryptoException("Input text area cannot be empty.");
        }
        validatePassword(password);
    }

    public static void validatePassword(char[] password) throws CryptoException {
        if (password == null || password.length == 0) {
            throw new CryptoException("Password field cannot be empty.");
        }
        if (password.length < 4) {
            throw new CryptoException("Password should be at least 4 characters long.");
        }
    }

    public static void validateFileSelection(Path filePath, char[] password) throws CryptoException {
        if (filePath == null || !Files.exists(filePath)) {
            throw new CryptoException("Selected file does not exist.");
        }
        validatePassword(password);
    }
}
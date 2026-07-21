package com.secureapp.service;

import com.secureapp.crypto.CryptoUtils;
import com.secureapp.exception.CryptoException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileEncryptionService {

    public static Path encryptFile(Path inputPath, char[] password) throws CryptoException, IOException {
        if (!Files.exists(inputPath) || !Files.isRegularFile(inputPath)) {
            throw new IOException("Input path does not exist or is not a valid file.");
        }

        byte[] plainBytes = Files.readAllBytes(inputPath);
        byte[] encryptedBytes = CryptoUtils.encryptData(plainBytes, password);

        Path outputPath = inputPath.resolveSibling(inputPath.getFileName().toString() + ".enc");
        Files.write(outputPath, encryptedBytes);
        return outputPath;
    }

    public static Path decryptFile(Path inputPath, char[] password) throws CryptoException, IOException {
        if (!Files.exists(inputPath) || !Files.isRegularFile(inputPath)) {
            throw new IOException("Input path does not exist or is not a valid file.");
        }

        byte[] packedBytes = Files.readAllBytes(inputPath);
        byte[] decryptedBytes = CryptoUtils.decryptData(packedBytes, password);

        String fileName = inputPath.getFileName().toString();
        String outName = fileName.endsWith(".enc") 
                ? fileName.substring(0, fileName.length() - 4) + ".dec" 
                : fileName + ".dec";

        Path outputPath = inputPath.resolveSibling(outName);
        Files.write(outputPath, decryptedBytes);
        return outputPath;
    }
}
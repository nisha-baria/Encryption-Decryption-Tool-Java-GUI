package com.secureapp.gui;

import com.secureapp.crypto.CryptoUtils;
import com.secureapp.exception.CryptoException;
import com.secureapp.service.FileEncryptionService;
import com.secureapp.utility.InputValidator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.io.File;
import java.nio.file.Path;

public class MainWindow extends JFrame {

    private final JTextArea inputTextArea = new JTextArea(8, 40);
    private final JTextArea outputTextArea = new JTextArea(8, 40);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JCheckBox showPasswordCheckBox = new JCheckBox("Show Password");
    private final JLabel statusLabel = new JLabel("System Ready");
    private final JFileChooser fileChooser = new JFileChooser();

    public MainWindow() {
        super("Encryption Decryption Tool - Professional Edition");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(buildHeaderPanel(), BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildStatusPanel(), BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }

    private JPanel buildHeaderPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        panel.setBackground(new Color(240, 242, 245));

        JLabel titleLabel = new JLabel("AES-256-GCM Authenticated Encryption Utility");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        panel.add(titleLabel);

        return panel;
    }

    private JPanel buildCenterPanel() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setBorder(new EmptyBorder(12, 12, 12, 12));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(6, 6, 6, 6);

        // Password Panel
        JPanel passPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        passPanel.add(new JLabel("Secret Password:"));
        passPanel.add(passwordField);
        
        showPasswordCheckBox.addActionListener(e -> {
            if (showPasswordCheckBox.isSelected()) {
                passwordField.setEchoChar((char) 0);
            } else {
                passwordField.setEchoChar('•');
            }
        });
        passPanel.add(showPasswordCheckBox);

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.weightx = 1.0;
        root.add(passPanel, gbc);

        // Input Text Area
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1; gbc.weighty = 0.5;
        inputTextArea.setLineWrap(true);
        inputTextArea.setWrapStyleWord(true);
        JScrollPane inScroll = new JScrollPane(inputTextArea);
        inScroll.setBorder(BorderFactory.createTitledBorder("Input Text / Ciphertext Payload"));
        root.add(inScroll, gbc);

        // Output Text Area
        gbc.gridx = 1; gbc.gridy = 1;
        outputTextArea.setLineWrap(true);
        outputTextArea.setWrapStyleWord(true);
        outputTextArea.setEditable(false);
        JScrollPane outScroll = new JScrollPane(outputTextArea);
        outScroll.setBorder(BorderFactory.createTitledBorder("Processed Output Payload"));
        root.add(outScroll, gbc);

        // Control Buttons Panel
        JPanel controlsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        
        JButton encryptTextBtn = new JButton("Encrypt Text");
        encryptTextBtn.addActionListener(e -> handleTextOperation(true));

        JButton decryptTextBtn = new JButton("Decrypt Text");
        decryptTextBtn.addActionListener(e -> handleTextOperation(false));

        JButton copyBtn = new JButton("Copy Output");
        copyBtn.addActionListener(e -> {
            String txt = outputTextArea.getText();
            if (!txt.isEmpty()) {
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(txt), null);
                updateStatus("Copied output to clipboard.", false);
            }
        });

        JButton clearBtn = new JButton("Clear All");
        clearBtn.addActionListener(e -> {
            inputTextArea.setText("");
            outputTextArea.setText("");
            passwordField.setText("");
            updateStatus("Cleared input and output forms.", false);
        });

        JButton encryptFileBtn = new JButton("Encrypt File...");
        encryptFileBtn.addActionListener(e -> handleFileOperation(true));

        JButton decryptFileBtn = new JButton("Decrypt File...");
        decryptFileBtn.addActionListener(e -> handleFileOperation(false));

        controlsPanel.add(encryptTextBtn);
        controlsPanel.add(decryptTextBtn);
        controlsPanel.add(copyBtn);
        controlsPanel.add(clearBtn);
        controlsPanel.add(new JSeparator(JSeparator.VERTICAL));
        controlsPanel.add(encryptFileBtn);
        controlsPanel.add(decryptFileBtn);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; gbc.weighty = 0.0;
        root.add(controlsPanel, gbc);

        return root;
    }

    private JPanel buildStatusPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(6, 12, 6, 12));
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        panel.add(statusLabel, BorderLayout.WEST);
        return panel;
    }

    private void handleTextOperation(boolean isEncrypt) {
        try {
            String text = inputTextArea.getText();
            char[] password = passwordField.getPassword();
            InputValidator.validateTextInput(text, password);

            if (isEncrypt) {
                String result = CryptoUtils.encryptTextToBase64(text, password);
                outputTextArea.setText(result);
                updateStatus("Text encrypted successfully.", false);
            } else {
                String result = CryptoUtils.decryptBase64ToText(text, password);
                outputTextArea.setText(result);
                updateStatus("Text decrypted successfully.", false);
            }
        } catch (CryptoException ex) {
            showErrorDialog(ex.getMessage());
            updateStatus("Operation failed: " + ex.getMessage(), true);
        }
    }

    private void handleFileOperation(boolean isEncrypt) {
        int choice = fileChooser.showOpenDialog(this);
        if (choice != JFileChooser.APPROVE_OPTION) return;

        File selectedFile = fileChooser.getSelectedFile();
        Path filePath = selectedFile.toPath();
        char[] password = passwordField.getPassword();

        try {
            InputValidator.validateFileSelection(filePath, password);
            updateStatus("Processing file in background...", false);

            SwingWorker<Path, Void> worker = new SwingWorker<>() {
                @Override
                protected Path doInBackground() throws Exception {
                    return isEncrypt 
                            ? FileEncryptionService.encryptFile(filePath, password)
                            : FileEncryptionService.decryptFile(filePath, password);
                }

                @Override
                protected void done() {
                    try {
                        Path resultPath = get();
                        String msg = (isEncrypt ? "Encrypted file saved: " : "Decrypted file saved: ") 
                                + resultPath.getFileName();
                        JOptionPane.showMessageDialog(MainWindow.this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
                        updateStatus(msg, false);
                    } catch (Exception ex) {
                        String causeMsg = ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
                        showErrorDialog("File processing error: " + causeMsg);
                        updateStatus("File operation failed.", true);
                    }
                }
            };
            worker.execute();

        } catch (CryptoException ex) {
            showErrorDialog(ex.getMessage());
            updateStatus("File selection error: " + ex.getMessage(), true);
        }
    }

    private void updateStatus(String message, boolean isError) {
        statusLabel.setText(message);
        statusLabel.setForeground(isError ? Color.RED : new Color(0, 100, 0));
    }

    private void showErrorDialog(String message) {
        JOptionPane.showMessageDialog(this, message, "Security Error", JOptionPane.ERROR_MESSAGE);
    }
}
package com.hvs0.fileencryptor;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Swing window for {@link FileEncryptor}. Pick a file, type a passphrase, and
 * encrypt or decrypt. Encrypted files get a ".enc" extension; decrypting removes it.
 */
public class FileEncryptorGui extends JFrame {

    private final JTextField fileField = new JTextField(30);
    private final JPasswordField passField = new JPasswordField(30);

    public FileEncryptorGui() {
        super("File Encryptor");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel form = new JPanel(new GridLayout(2, 1, 6, 6));
        JPanel fileRow = new JPanel(new BorderLayout(6, 0));
        fileRow.add(fileField, BorderLayout.CENTER);
        JButton browse = new JButton("Browse...");
        browse.addActionListener(e -> chooseFile());
        fileRow.add(browse, BorderLayout.EAST);
        form.add(labelled("File", fileRow));
        form.add(labelled("Passphrase", passField));

        JButton encrypt = new JButton("Encrypt");
        encrypt.addActionListener(e -> run(true));
        JButton decrypt = new JButton("Decrypt");
        decrypt.addActionListener(e -> run(false));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(encrypt);
        buttons.add(decrypt);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        root.add(form, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);
        pack();
        setLocationRelativeTo(null);
    }

    private static JPanel labelled(String text, java.awt.Component field) {
        JPanel p = new JPanel(new BorderLayout(6, 0));
        p.add(new JLabel(text), BorderLayout.WEST);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private void chooseFile() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            fileField.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    private void run(boolean encrypt) {
        String name = fileField.getText().trim();
        char[] passphrase = passField.getPassword();
        if (name.isEmpty() || passphrase.length == 0) {
            JOptionPane.showMessageDialog(this, "Choose a file and enter a passphrase.");
            return;
        }
        Path input = new File(name).toPath();
        String output = encrypt ? name + ".enc"
                : (name.endsWith(".enc") ? name.substring(0, name.length() - 4) : name + ".dec");
        try {
            if (encrypt) {
                FileEncryptor.encrypt(input, Path.of(output), passphrase);
            } else {
                FileEncryptor.decrypt(input, Path.of(output), passphrase);
            }
            JOptionPane.showMessageDialog(this, "Saved to " + output);
        } catch (GeneralSecurityException ex) {
            JOptionPane.showMessageDialog(this, "Failed: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(passphrase, '\0');
            passField.setText("");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FileEncryptorGui().setVisible(true));
    }
}

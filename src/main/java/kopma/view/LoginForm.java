package kopma.view;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import kopma.dao.KasirDao;
import kopma.model.Kasir;
import kopma.util.Validasi;

public class LoginForm extends JFrame {
    private final JTextField txtUser = new JTextField(16);
    private final JPasswordField txtPass = new JPasswordField(16);
    private final KasirDao kasirDao = new KasirDao();

    public LoginForm() {
        super("SIKopma - Login Kasir");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new EmptyBorder(20, 24, 20, 24));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.anchor = GridBagConstraints.WEST;

        JLabel judul = new JLabel("Sistem Informasi Kasir Koperasi Mahasiswa");
        judul.setFont(judul.getFont().deriveFont(java.awt.Font.BOLD, 15f));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        p.add(judul, g);

        g.gridwidth = 1;
        g.gridy = 1; g.gridx = 0; p.add(new JLabel("Username"), g);
        g.gridx = 1; p.add(txtUser, g);
        g.gridy = 2; g.gridx = 0; p.add(new JLabel("Password"), g);
        g.gridx = 1; p.add(txtPass, g);

        JButton btnLogin = new JButton("Login");
        g.gridy = 3; g.gridx = 1; g.anchor = GridBagConstraints.EAST;
        p.add(btnLogin, g);

        btnLogin.addActionListener(e -> Pesan.jalankan(this, this::login));
        txtPass.addActionListener(e -> Pesan.jalankan(this, this::login));
        getRootPane().setDefaultButton(btnLogin);
        setContentPane(p);
        pack();
        setLocationRelativeTo(null);
    }

    private void login() throws Exception {
        String user = Validasi.wajibIsi(txtUser.getText(), "Username");
        String pass = Validasi.wajibIsi(new String(txtPass.getPassword()), "Password");
        Kasir kasir = kasirDao.login(user, pass);
        if (kasir == null) {
            Pesan.peringatan(this, "Username atau password salah.");
            return;
        }
        new MenuUtama(kasir).setVisible(true);
        dispose();
    }
}

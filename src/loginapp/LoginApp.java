/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
/*******************************************************
 *
 * LOGIN APP — INTERFAZ MODERNA PASTEL
 *
 *******************************************************/

package loginapp;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

public class LoginApp {

    public static void main(String[] args) {

        InMemoryStore.init();

        SwingUtilities.invokeLater(() -> {

            try {
                UIManager.setLookAndFeel(
                        UIManager.getSystemLookAndFeelClassName()
                );
            } catch (Exception ignored) {}

            new LoginFrame().setVisible(true);
        });
    }
}

/*********************** STORE ************************/

class InMemoryStore {

    static final List<User> USERS = new ArrayList<>();

    static void init() {

        if (USERS.isEmpty()) {

            USERS.add(
                    new User(
                            "admin",
                            Crypto.hash("admin"),
                            true
                    )
            );
        }
    }

    static User find(String username) {

        return USERS.stream()
                .filter(u -> u.username.equals(username))
                .findFirst()
                .orElse(null);
    }

    static void save(User u) {

        User existing = find(u.username);

        if (existing == null) {
            USERS.add(u);
        } else {
            existing.passwordHash = u.passwordHash;
            existing.admin = u.admin;
        }
    }
}

/*********************** CRYPTO ************************/

class Crypto {

    static String hash(String plain) {

        try {

            MessageDigest md =
                    MessageDigest.getInstance("SHA-256");

            byte[] digest = md.digest(
                    plain.getBytes(StandardCharsets.UTF_8)
            );

            return Base64
                    .getEncoder()
                    .encodeToString(digest);

        } catch (NoSuchAlgorithmException e) {

            throw new RuntimeException(e);
        }
    }
}

/*********************** MODELS ************************/

class User {

    final String username;
    String passwordHash;
    boolean admin;

    final List<GalleryItem> gallery = new ArrayList<>();

    User(String u, String hash, boolean admin) {

        username = u;
        passwordHash = hash;
        this.admin = admin;
    }
}

class GalleryItem {

    final File file;
    final String description;

    GalleryItem(File f, String d) {

        file = f;
        description = d;
    }
}

/*********************** BACKGROUND ************************/

class SoftBackground extends JPanel {

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        GradientPaint gp = new GradientPaint(
                0,
                0,
                new Color(255, 240, 245),
                getWidth(),
                getHeight(),
                new Color(245, 245, 255)
        );

        g2.setPaint(gp);

        g2.fillRect(0,0,getWidth(),getHeight());

        g2.setColor(new Color(255,182,193,80));
        g2.fillOval(60,80,220,220);

        g2.setColor(new Color(221,160,221,70));
        g2.fillOval(450,100,280,280);

        g2.setColor(new Color(255,228,225,90));
        g2.fillOval(280,420,250,250);
    }
}

/*********************** BUTTON ************************/

class ModernButton extends JButton {

    private final Color normal;
    private final Color hover;

    ModernButton(
            String text,
            Color normal,
            Color hover
    ) {

        super(text);

        this.normal = normal;
        this.hover = hover;

        setFocusPainted(false);

        setBorderPainted(false);

        setForeground(Color.WHITE);

        setCursor(new Cursor(Cursor.HAND_CURSOR));

        setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        14
                )
        );

        setBackground(normal);

        setBorder(
                new EmptyBorder(
                        12,
                        24,
                        12,
                        24
                )
        );

        addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {

                setBackground(hover);
            }

            @Override
            public void mouseExited(MouseEvent e) {

                setBackground(normal);
            }
        });
    }
}

/*********************** LOGIN ************************/

class LoginFrame extends JFrame {

    private final JTextField userField =
            new JTextField(15);

    private final JPasswordField passField =
            new JPasswordField(15);

    LoginFrame() {

        setTitle("Login");

        setSize(500,650);

        setLocationRelativeTo(null);

        setDefaultCloseOperation(EXIT_ON_CLOSE);

        build();
    }

    private void build() {

        SoftBackground bg =
                new SoftBackground();

        bg.setLayout(new GridBagLayout());

        JPanel card = new JPanel();

        card.setPreferredSize(
                new Dimension(360,450)
        );

        card.setBackground(
                new Color(255,255,255,230)
        );

        card.setLayout(new GridBagLayout());

        card.setBorder(
                new CompoundBorder(
                        new EmptyBorder(25,25,25,25),
                        new MatteBorder(
                                0,
                                0,
                                0,
                                0,
                                Color.WHITE
                        )
                )
        );

        GridBagConstraints g =
                new GridBagConstraints();

        g.insets =
                new Insets(12,12,12,12);

        g.fill =
                GridBagConstraints.HORIZONTAL;

        JLabel title =
                new JLabel(
                        "Iniciar Sesión",
                        SwingConstants.CENTER
                );

        title.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        30
                )
        );

        title.setForeground(
                new Color(214,51,108)
        );

        JLabel subtitle =
                new JLabel(
                        "Ingresa tu usuario y contraseña",
                        SwingConstants.CENTER
                );

        subtitle.setForeground(
                new Color(120,120,120)
        );

        subtitle.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        14
                )
        );

        styleField(userField);
        styleField(passField);

        JLabel userLbl =
                createLabel("Usuario");

        JLabel passLbl =
                createLabel("Contraseña");

        ModernButton login =
                new ModernButton(
                        "Entrar",
                        new Color(255,105,135),
                        new Color(255,130,160)
                );

        login.addActionListener(this::onLogin);

        g.gridx = 0;
        g.gridy = 0;
        g.gridwidth = 2;

        card.add(title,g);

        g.gridy++;

        card.add(subtitle,g);

        g.gridy++;
        g.gridwidth = 1;

        card.add(userLbl,g);

        g.gridx = 1;

        card.add(userField,g);

        g.gridx = 0;
        g.gridy++;

        card.add(passLbl,g);

        g.gridx = 1;

        card.add(passField,g);

        g.gridx = 0;
        g.gridy++;
        g.gridwidth = 2;

        card.add(login,g);

        bg.add(card);

        setContentPane(bg);
    }

    private JLabel createLabel(String text){

        JLabel lbl = new JLabel(text);

        lbl.setForeground(
                new Color(80,80,80)
        );

        lbl.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        14
                )
        );

        return lbl;
    }

    private void styleField(JTextField field){

        field.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        14
                )
        );

        field.setBackground(
                new Color(248,248,248)
        );

        field.setBorder(
                new CompoundBorder(
                        new LineBorder(
                                new Color(235,235,235),
                                2,
                                true
                        ),
                        new EmptyBorder(
                                12,
                                12,
                                12,
                                12
                        )
                )
        );
    }

    private void onLogin(ActionEvent e){

        String u =
                userField.getText().trim();

        String p =
                new String(
                        passField.getPassword()
                );

        User user =
                InMemoryStore.find(u);

        if(user != null &&
                user.passwordHash.equals(
                        Crypto.hash(p)
                )){

            dispose();

            new MainFrame(user).setVisible(true);

        }else{

            JOptionPane.showMessageDialog(
                    this,
                    "Credenciales incorrectas"
            );
        }
    }
}

/*********************** MAIN ************************/

class MainFrame extends JFrame {

    private final User user;

    MainFrame(User user){

        this.user = user;

        setTitle("Panel Principal");

        setSize(1250,720);

        setLocationRelativeTo(null);

        setDefaultCloseOperation(EXIT_ON_CLOSE);

        build();
    }

    private void build(){

        setLayout(new BorderLayout());

        JPanel sidebar = new JPanel();

        sidebar.setPreferredSize(
                new Dimension(220,0)
        );

        sidebar.setBackground(Color.WHITE);

        sidebar.setLayout(
                new BoxLayout(
                        sidebar,
                        BoxLayout.Y_AXIS
                )
        );

        JLabel logo =
                new JLabel("Galería");

        logo.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        28
                )
        );

        logo.setForeground(
                new Color(214,51,108)
        );

        logo.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        sidebar.add(Box.createVerticalStrut(40));

        sidebar.add(logo);

        sidebar.add(Box.createVerticalStrut(40));

        ModernButton galleryBtn =
                new ModernButton(
                        "Galería",
                        new Color(255,105,135),
                        new Color(255,130,160)
                );

        ModernButton logoutBtn =
                new ModernButton(
                        "Cerrar sesión",
                        new Color(221,160,221),
                        new Color(230,180,230)
                );

        galleryBtn.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        logoutBtn.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        sidebar.add(galleryBtn);

        sidebar.add(Box.createVerticalStrut(18));

        sidebar.add(logoutBtn);

        logoutBtn.addActionListener(e -> {

            dispose();

            new LoginFrame().setVisible(true);
        });

        JPanel top =
                new JPanel(
                        new BorderLayout()
                );

        top.setBackground(
                new Color(250,250,252)
        );

        top.setBorder(
                new EmptyBorder(
                        20,
                        25,
                        20,
                        25
                )
        );

        JLabel welcome =
                new JLabel(
                        "Bienvenido, " +
                                user.username
                );

        welcome.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        24
                )
        );

        welcome.setForeground(
                new Color(70,70,70)
        );

        top.add(welcome,BorderLayout.WEST);

        JTabbedPane tabs =
                new JTabbedPane();

        tabs.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        14
                )
        );

        tabs.add(
                "Galería",
                new GalleryPanel(user)
        );

        if(user.admin){

            tabs.add(
                    "Usuarios",
                    new UserAdminPanel()
            );
        }

        add(sidebar,BorderLayout.WEST);

        add(top,BorderLayout.NORTH);

        add(tabs,BorderLayout.CENTER);
    }
}

/*********************** GALLERY ************************/

class GalleryPanel extends JPanel {

    private final User user;

    private final JPanel grid =
            new JPanel(
                    new FlowLayout(
                            FlowLayout.LEFT,
                            20,
                            20
                    )
            );

    GalleryPanel(User u){

        super(new BorderLayout());

        user = u;

        setBackground(
                new Color(250,250,252)
        );

        JPanel top =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.LEFT
                        )
                );

        top.setBackground(
                new Color(250,250,252)
        );

        ModernButton add =
                new ModernButton(
                        "Añadir imagen",
                        new Color(255,105,135),
                        new Color(255,130,160)
                );

        add.addActionListener(this::addImage);

        top.add(add);

        grid.setBackground(
                new Color(250,250,252)
        );

        JScrollPane scroll =
                new JScrollPane(grid);

        scroll.setBorder(null);

        add(top,BorderLayout.NORTH);

        add(scroll,BorderLayout.CENTER);

        refresh();
    }

    private void refresh(){

        grid.removeAll();

        for(GalleryItem gi : user.gallery){

            JPanel card =
                    new JPanel(
                            new BorderLayout()
                    );

            card.setPreferredSize(
                    new Dimension(230,290)
            );

            card.setBackground(Color.WHITE);

            card.setBorder(
                    new CompoundBorder(
                            new LineBorder(
                                    new Color(240,240,240),
                                    1,
                                    true
                            ),
                            new EmptyBorder(
                                    12,
                                    12,
                                    12,
                                    12
                            )
                    )
            );

            JLabel img =
                    makeThumb(gi.file);

            JLabel desc =
                    new JLabel(
                            gi.description,
                            SwingConstants.CENTER
                    );

            desc.setFont(
                    new Font(
                            "Segoe UI",
                            Font.BOLD,
                            14
                    )
            );

            desc.setForeground(
                    new Color(80,80,80)
            );

            ModernButton delete =
                    new ModernButton(
                            "Eliminar",
                            new Color(255,105,135),
                            new Color(255,130,160)
                    );

            delete.addActionListener(e -> {

                user.gallery.remove(gi);

                refresh();
            });

            card.add(desc,BorderLayout.NORTH);

            card.add(img,BorderLayout.CENTER);

            card.add(delete,BorderLayout.SOUTH);

            grid.add(card);
        }

        revalidate();
        repaint();
    }

    private void addImage(ActionEvent e){

        JFileChooser fc =
                new JFileChooser();

        if(fc.showOpenDialog(this)
                == JFileChooser.APPROVE_OPTION){

            File img =
                    fc.getSelectedFile();

            String desc =
                    JOptionPane.showInputDialog(
                            this,
                            "Descripción"
                    );

            if(desc == null ||
                    desc.trim().isEmpty()) return;

            user.gallery.add(
                    new GalleryItem(img,desc)
            );

            refresh();
        }
    }

    private JLabel makeThumb(File file){

        ImageIcon icon =
                new ImageIcon(
                        file.getAbsolutePath()
                );

        Image scaled =
                icon.getImage().getScaledInstance(
                        190,
                        160,
                        Image.SCALE_SMOOTH
                );

        JLabel lbl =
                new JLabel(
                        new ImageIcon(scaled)
                );

        lbl.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        return lbl;
    }
}

/*********************** ADMIN ************************/

class UserAdminPanel extends JPanel {

    private final JList<String> list =
            new JList<>();

    UserAdminPanel(){

        super(new BorderLayout());

        setBackground(
                new Color(250,250,252)
        );

        list.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        15
                )
        );

        refreshList();

        JScrollPane scroll =
                new JScrollPane(list);

        scroll.setBorder(null);

        add(scroll,BorderLayout.CENTER);

        ModernButton addBtn =
                new ModernButton(
                        "Nuevo usuario",
                        new Color(255,105,135),
                        new Color(255,130,160)
                );

        addBtn.addActionListener(e -> addUser());

        JPanel bottom = new JPanel();

        bottom.setBackground(
                new Color(250,250,252)
        );

        bottom.add(addBtn);

        add(bottom,BorderLayout.SOUTH);
    }

    private void refreshList(){

        List<String> names =
                InMemoryStore.USERS
                        .stream()
                        .map(u ->
                                u.username +
                                        (u.admin
                                                ? " (admin)"
                                                : "")
                        )
                        .collect(Collectors.toList());

        list.setListData(
                names.toArray(new String[0])
        );
    }

    private void addUser(){

        JTextField user =
                new JTextField();

        JPasswordField pass =
                new JPasswordField();

        JCheckBox admin =
                new JCheckBox("Admin");

        JPanel p =
                new JPanel(
                        new GridLayout(
                                0,
                                2,
                                8,
                                8
                        )
                );

        p.add(new JLabel("Usuario"));
        p.add(user);

        p.add(new JLabel("Contraseña"));
        p.add(pass);

        p.add(new JLabel(""));
        p.add(admin);

        int op =
                JOptionPane.showConfirmDialog(
                        this,
                        p,
                        "Nuevo Usuario",
                        JOptionPane.OK_CANCEL_OPTION
                );

        if(op == JOptionPane.OK_OPTION){

            String u =
                    user.getText().trim();

            String pw =
                    new String(
                            pass.getPassword()
                    );

            if(u.isEmpty() ||
                    pw.isEmpty()){

                JOptionPane.showMessageDialog(
                        this,
                        "Datos requeridos"
                );

                return;
            }

            if(InMemoryStore.find(u)
                    != null){

                JOptionPane.showMessageDialog(
                        this,
                        "Usuario existente"
                );

                return;
            }

            InMemoryStore.save(
                    new User(
                            u,
                            Crypto.hash(pw),
                            admin.isSelected()
                    )
            );

            refreshList();
        }
    }
}
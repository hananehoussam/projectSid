package client;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Charte graphique moderne et professionnelle TrustPay (Style Fintech / BaridiMob).
 * Fournit des composants personnalisés arrondis avec antialiasing pour un rendu haut de gamme.
 */
public class UIUtils {

    // Palette TrustPay
    public static final Color COLOR_NAVY_DARK    = new Color(11, 19, 43);   // #0B132B (Midnight Navy)
    public static final Color COLOR_NAVY_SIDEBAR = new Color(15, 23, 42);   // #0F172A (Deep Slate)
    public static final Color COLOR_NAVY_HOVER   = new Color(30, 41, 59);   // #1E293B
    public static final Color COLOR_PRIMARY      = new Color(37, 99, 235);  // #2563EB (Electric Royal Blue)
    public static final Color COLOR_PRIMARY_HOVER= new Color(29, 78, 216);  // #1D4ED8
    public static final Color COLOR_CYAN_ACCENT  = new Color(14, 165, 233); // #0EA5E9 (Baridi Cyan)
    public static final Color COLOR_BG_LIGHT     = new Color(248, 250, 252);// #F8FAFC (Clean slate)
    public static final Color COLOR_WHITE        = Color.WHITE;
    public static final Color COLOR_TEXT_DARK    = new Color(15, 23, 42);
    public static final Color COLOR_TEXT_MUTED   = new Color(100, 116, 139);
    public static final Color COLOR_BORDER       = new Color(226, 232, 240);
    public static final Color COLOR_BORDER_FOCUS = new Color(37, 99, 235);
    public static final Color COLOR_SUCCESS      = new Color(16, 185, 129); // #10B981 Emerald
    public static final Color COLOR_DANGER       = new Color(239, 68, 68);  // #EF4444 Red

    // Polices soignées
    public static final Font FONT_BRAND = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BIG_NUMBER = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_RIP = new Font("Consolas", Font.BOLD, 16);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);

    /**
     * Formate un numéro de compte 20 chiffres en format RIP lisible BaridiMob.
     * Exemple : 00799999002024000185 -> "007 99999 0020240001 85"
     */
    public static String formaterRip(String rawRip) {
        if (rawRip == null) return "---";
        String clean = rawRip.replaceAll("[\\s-]+", "").trim();
        if (clean.length() == 20) {
            return clean.substring(0, 3) + " " + 
                   clean.substring(3, 8) + " " + 
                   clean.substring(8, 18) + " " + 
                   clean.substring(18, 20);
        }
        return rawRip;
    }

    /**
     * Crée un bouton moderne avec coins arrondis et effet de survol dynamique.
     */
    public static JButton creerBouton(String texte, Color background, Color foreground) {
        JButton btn = new JButton(texte) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BOLD);
        btn.setBackground(background);
        btn.setForeground(foreground);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 18, 10, 18));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(background.darker());
                btn.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(background);
                btn.repaint();
            }
        });

        return btn;
    }

    /**
     * Crée un champ de saisie moderne avec bordure réactive au focus.
     */
    public static JTextField creerTextField(int columns) {
        JTextField tf = new JTextField(columns);
        tf.setFont(FONT_REGULAR);
        tf.setForeground(COLOR_TEXT_DARK);
        tf.setBackground(COLOR_WHITE);
        tf.setCaretColor(COLOR_PRIMARY);
        tf.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(COLOR_BORDER, 1, true),
                new EmptyBorder(9, 12, 9, 12)
        ));

        tf.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                tf.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(COLOR_BORDER_FOCUS, 2, true),
                        new EmptyBorder(8, 11, 8, 11)
                ));
            }

            @Override
            public void focusLost(FocusEvent e) {
                tf.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(COLOR_BORDER, 1, true),
                        new EmptyBorder(9, 12, 9, 12)
                ));
            }
        });
        return tf;
    }

    /**
     * Crée un champ de mot de passe stylisé.
     */
    public static JPasswordField creerPasswordField(int columns) {
        JPasswordField pf = new JPasswordField(columns);
        pf.setFont(FONT_REGULAR);
        pf.setForeground(COLOR_TEXT_DARK);
        pf.setBackground(COLOR_WHITE);
        pf.setCaretColor(COLOR_PRIMARY);
        pf.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(COLOR_BORDER, 1, true),
                new EmptyBorder(9, 12, 9, 12)
        ));

        pf.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                pf.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(COLOR_BORDER_FOCUS, 2, true),
                        new EmptyBorder(8, 11, 8, 11)
                ));
            }

            @Override
            public void focusLost(FocusEvent e) {
                pf.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(COLOR_BORDER, 1, true),
                        new EmptyBorder(9, 12, 9, 12)
                ));
            }
        });
        return pf;
    }

    /**
     * Crée une carte blanche élégante avec bordure douce.
     */
    public static JPanel creerCardPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(COLOR_BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
            }
        };
        panel.setBackground(COLOR_WHITE);
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(18, 20, 18, 20));
        return panel;
    }

    /**
     * Crée une carte de statistique moderne.
     */
    public static JPanel creerStatCard(String titre, String valeur, String sousTitre, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(10, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(COLOR_WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(COLOR_BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                // Barre accent latérale
                g2.setColor(accentColor);
                g2.fillRoundRect(0, 0, 5, getHeight(), 5, 5);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(14, 18, 14, 18));

        JLabel lblTitre = new JLabel(titre.toUpperCase());
        lblTitre.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTitre.setForeground(COLOR_TEXT_MUTED);

        JLabel lblValeur = new JLabel(valeur);
        lblValeur.setFont(FONT_BIG_NUMBER);
        lblValeur.setForeground(COLOR_TEXT_DARK);

        JLabel lblSousTitre = new JLabel(sousTitre);
        lblSousTitre.setFont(FONT_SMALL);
        lblSousTitre.setForeground(COLOR_TEXT_MUTED);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        content.add(lblTitre);
        content.add(Box.createVerticalStrut(5));
        content.add(lblValeur);
        content.add(Box.createVerticalStrut(3));
        content.add(lblSousTitre);

        card.add(content, BorderLayout.CENTER);
        return card;
    }

    /**
     * Crée une carte VIP spéciale pour afficher le RIP BaridiMob avec bouton "Copier".
     */
    public static JPanel creerRipCard(String rip, String titulaire) {
        JPanel card = new JPanel(new BorderLayout(12, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Dégradé bleu nuit vers bleu royal
                GradientPaint gp = new GradientPaint(0, 0, COLOR_NAVY_DARK, getWidth(), getHeight(), new Color(20, 35, 70));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(14, 18, 14, 18));

        // En-tête de la carte RIP
        JPanel topPnl = new JPanel(new BorderLayout());
        topPnl.setOpaque(false);

        JLabel lblTag = new JLabel("BARIDIMOB RIP • CERTIFIÉ TRUSTPAY");
        lblTag.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblTag.setForeground(COLOR_CYAN_ACCENT);

        JLabel lblTitulaire = new JLabel(titulaire.toUpperCase());
        lblTitulaire.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTitulaire.setForeground(COLOR_WHITE);

        topPnl.add(lblTag, BorderLayout.WEST);
        topPnl.add(lblTitulaire, BorderLayout.EAST);

        // Affichage du RIP grand format
        JLabel lblRip = new JLabel(formaterRip(rip));
        lblRip.setFont(FONT_RIP);
        lblRip.setForeground(new Color(241, 245, 249));

        // Bouton copier
        JButton btnCopier = creerBouton("Copier RIP", COLOR_PRIMARY, COLOR_WHITE);
        btnCopier.setFont(FONT_SMALL);
        btnCopier.setBorder(new EmptyBorder(6, 12, 6, 12));
        btnCopier.addActionListener(e -> {
            StringSelection selection = new StringSelection(rip.replaceAll("[\\s-]+", ""));
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, null);
            JOptionPane.showMessageDialog(card, "Numéro RIP BaridiMob copié dans le presse-papiers :\n" + rip, "RIP Copié", JOptionPane.INFORMATION_MESSAGE);
        });

        JPanel bottomPnl = new JPanel(new BorderLayout());
        bottomPnl.setOpaque(false);
        bottomPnl.add(lblRip, BorderLayout.WEST);
        bottomPnl.add(btnCopier, BorderLayout.EAST);

        card.add(topPnl, BorderLayout.NORTH);
        card.add(Box.createVerticalStrut(6), BorderLayout.CENTER);
        card.add(bottomPnl, BorderLayout.SOUTH);

        return card;
    }

    /**
     * Stylisation moderne des JTable : en-têtes navy, hauteur 36px, lignes alternées douces.
     */
    public static void styliserTableau(JTable table) {
        table.setFont(FONT_REGULAR);
        table.setRowHeight(36);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(224, 242, 254)); // Bleu ciel très doux
        table.setSelectionForeground(COLOR_TEXT_DARK);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(COLOR_NAVY_SIDEBAR);
        header.setForeground(COLOR_WHITE);
        header.setOpaque(true);
        header.setPreferredSize(new Dimension(header.getWidth(), 38));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? COLOR_WHITE : new Color(248, 250, 252));
                }
                setBorder(new EmptyBorder(0, 12, 0, 12));
                return c;
            }
        });
    }
}

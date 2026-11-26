package client;

import model.Client;
import model.Compte;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Fenêtre principale de l'espace client TrustPay.
 * Comporte un menu latéral (Sidebar) à gauche avec les 10 options obligatoires :
 * 1. Dashboard
 * 2. Mon compte
 * 3. Dépôt
 * 4. Retrait
 * 5. Virement (RIP BaridiMob)
 * 6. Réception des virements
 * 7. Historique des transactions
 * 8. Taux de change
 * 9. Crédit bancaire & Amortissement
 * 10. Déconnexion
 */
public class MainDashboardView extends JPanel {

    private final Client client;
    private final Compte compte;

    private final CardLayout cardLayout;
    private final JPanel centerPanel;
    private final JLabel lblPageTitle;
    private JLabel lblUserRip;
    private final List<JButton> navButtons = new ArrayList<>();

    // Références vers les 9 panneaux fonctionnels
    private final DashboardPanel pnlDashboard;
    private final AccountPanel pnlAccount;
    private final DepotPanel pnlDepot;
    private final RetraitPanel pnlRetrait;
    private final VirementPanel pnlVirement;
    private final ReceptionVirementsPanel pnlReception;
    private final HistoriqueTransactionsPanel pnlHistorique;
    private final ExchangeRatesPanel pnlExchange;
    private final CreditPanel pnlCredit;

    public MainDashboardView(Client client, Compte compte) {
        this.client = client;
        this.compte = compte;

        setLayout(new BorderLayout());
        setBackground(UIUtils.COLOR_BG_LIGHT);

        // 1. Sidebar à gauche avec les 10 boutons
        JPanel sidebar = creerSidebar();
        add(sidebar, BorderLayout.WEST);

        // 2. Zone principale (TopBar + CardLayout)
        JPanel mainContent = new JPanel(new BorderLayout());
        mainContent.setBackground(UIUtils.COLOR_BG_LIGHT);

        // TopBar avec titre dynamique, badge RIP et bouton d'actualisation
        JPanel topBar = new JPanel(new BorderLayout(15, 0));
        topBar.setBackground(UIUtils.COLOR_WHITE);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 1, 0, UIUtils.COLOR_BORDER),
                new EmptyBorder(12, 25, 12, 25)
        ));

        lblPageTitle = new JLabel("Tableau de Bord");
        lblPageTitle.setFont(UIUtils.FONT_TITLE);
        lblPageTitle.setForeground(UIUtils.COLOR_NAVY_DARK);

        JPanel pnlTopRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        pnlTopRight.setOpaque(false);

        JLabel lblBadge = new JLabel("• BaridiMob RIP Actif");
        lblBadge.setFont(UIUtils.FONT_BOLD);
        lblBadge.setForeground(UIUtils.COLOR_SUCCESS);

        JButton btnRefresh = UIUtils.creerBouton("Actualiser", UIUtils.COLOR_BG_LIGHT, UIUtils.COLOR_TEXT_DARK);
        btnRefresh.setFont(UIUtils.FONT_SMALL);
        btnRefresh.addActionListener(e -> rafraichirToutesLesVues());

        pnlTopRight.add(lblBadge);
        pnlTopRight.add(btnRefresh);

        topBar.add(lblPageTitle, BorderLayout.WEST);
        topBar.add(pnlTopRight, BorderLayout.EAST);
        mainContent.add(topBar, BorderLayout.NORTH);

        // CardLayout central
        cardLayout = new CardLayout();
        centerPanel = new JPanel(cardLayout);
        centerPanel.setBackground(UIUtils.COLOR_BG_LIGHT);

        // Instanciation de toutes les pages réelles
        pnlDashboard = new DashboardPanel(this);
        pnlAccount = new AccountPanel();
        pnlDepot = new DepotPanel();
        pnlRetrait = new RetraitPanel();
        pnlVirement = new VirementPanel();
        pnlReception = new ReceptionVirementsPanel();
        pnlHistorique = new HistoriqueTransactionsPanel();
        pnlExchange = new ExchangeRatesPanel();
        pnlCredit = new CreditPanel();

        centerPanel.add(pnlDashboard, "DASHBOARD");
        centerPanel.add(pnlAccount, "ACCOUNT");
        centerPanel.add(pnlDepot, "DEPOT");
        centerPanel.add(pnlRetrait, "RETRAIT");
        centerPanel.add(pnlVirement, "VIREMENT");
        centerPanel.add(pnlReception, "RECEPTION");
        centerPanel.add(pnlHistorique, "HISTORIQUE");
        centerPanel.add(pnlExchange, "EXCHANGE");
        centerPanel.add(pnlCredit, "CREDIT");

        mainContent.add(centerPanel, BorderLayout.CENTER);
        add(mainContent, BorderLayout.CENTER);

        // Activer la première vue par défaut
        if (!navButtons.isEmpty()) {
            activerNavBouton(navButtons.get(0));
        }
    }

    private JPanel creerSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UIUtils.COLOR_NAVY_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(255, 0));
        sidebar.setBorder(new EmptyBorder(18, 12, 16, 12));

        // En-tête TrustPay
        JLabel lblLogo = new JLabel("TRUSTPAY");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblLogo.setForeground(UIUtils.COLOR_WHITE);
        lblLogo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTag = new JLabel("Système Financier & BaridiMob");
        lblTag.setFont(UIUtils.FONT_SMALL);
        lblTag.setForeground(UIUtils.COLOR_CYAN_ACCENT);
        lblTag.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Capsule utilisateur
        JPanel pnlUser = new JPanel();
        pnlUser.setLayout(new BoxLayout(pnlUser, BoxLayout.Y_AXIS));
        pnlUser.setBackground(UIUtils.COLOR_NAVY_DARK);
        pnlUser.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 3, 0, 0, UIUtils.COLOR_CYAN_ACCENT),
                new EmptyBorder(8, 10, 8, 10)
        ));
        pnlUser.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlUser.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

        JLabel lblUserName = new JLabel(client.getNomComplet() + " (" + client.getAge() + " ans)");
        lblUserName.setFont(UIUtils.FONT_BOLD);
        lblUserName.setForeground(UIUtils.COLOR_WHITE);

        lblUserRip = new JLabel("RIP: " + UIUtils.formaterRip(compte.getNumeroCompte()));
        lblUserRip.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblUserRip.setForeground(new Color(148, 163, 184));

        pnlUser.add(lblUserName);
        pnlUser.add(Box.createVerticalStrut(2));
        pnlUser.add(lblUserRip);

        sidebar.add(lblLogo);
        sidebar.add(lblTag);
        sidebar.add(Box.createVerticalStrut(14));
        sidebar.add(pnlUser);
        sidebar.add(Box.createVerticalStrut(14));

        // Panneau menu des boutons
        JPanel pnlMenu = new JPanel();
        pnlMenu.setLayout(new BoxLayout(pnlMenu, BoxLayout.Y_AXIS));
        pnlMenu.setBackground(UIUtils.COLOR_NAVY_SIDEBAR);

        // LES 9 PAGES FONCTIONNELLES OBLIGATOIRES
        ajouterBoutonMenu(pnlMenu, "1. Dashboard", "DASHBOARD", "Tableau de Bord Principal");
        ajouterBoutonMenu(pnlMenu, "2. Mon compte", "ACCOUNT", "Consultation de Mon Compte & RIP");
        ajouterBoutonMenu(pnlMenu, "3. Dépôt", "DEPOT", "Dépôt d'argent (Versement)");
        ajouterBoutonMenu(pnlMenu, "4. Retrait", "RETRAIT", "Retrait d'argent");
        ajouterBoutonMenu(pnlMenu, "5. Virement", "VIREMENT", "Virement bancaire (Par RIP BaridiMob)");
        ajouterBoutonMenu(pnlMenu, "6. Réception des virements", "RECEPTION", "Virements reçus sur mon compte");
        ajouterBoutonMenu(pnlMenu, "7. Historique des transactions", "HISTORIQUE", "Historique complet des mouvements");
        ajouterBoutonMenu(pnlMenu, "8. Taux de change", "EXCHANGE", "Grille des Taux de Change & Convertisseur");
        ajouterBoutonMenu(pnlMenu, "9. Crédit bancaire", "CREDIT", "Demande de Crédit & Amortissement");

        JScrollPane scrollMenu = new JScrollPane(pnlMenu);
        scrollMenu.setBorder(BorderFactory.createEmptyBorder());
        scrollMenu.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollMenu.setBackground(UIUtils.COLOR_NAVY_SIDEBAR);
        scrollMenu.getViewport().setBackground(UIUtils.COLOR_NAVY_SIDEBAR);
        sidebar.add(scrollMenu);

        sidebar.add(Box.createVerticalStrut(10));

        // 10. DÉCONNEXION
        JButton btnLogout = UIUtils.creerBouton("10. Déconnexion", new Color(220, 38, 38), UIUtils.COLOR_WHITE);
        btnLogout.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnLogout.setHorizontalAlignment(SwingConstants.LEFT);
        btnLogout.addActionListener(e -> {
            int choix = JOptionPane.showConfirmDialog(this,
                    "Voulez-vous vraiment vous déconnecter de TrustPay ?",
                    "Déconnexion",
                    JOptionPane.YES_NO_OPTION);
            if (choix == JOptionPane.YES_OPTION) {
                BanqueClientApp.afficherVueConnexion();
            }
        });
        sidebar.add(btnLogout);

        return sidebar;
    }

    private void ajouterBoutonMenu(JPanel conteneur, String label, String cardKey, String titrePage) {
        JButton btn = new JButton(label);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(new Color(203, 213, 225));
        btn.setBackground(UIUtils.COLOR_NAVY_SIDEBAR);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(8, 12, 8, 12));

        btn.addActionListener(e -> {
            activerNavBouton(btn);
            afficherCard(cardKey, titrePage);
        });

        navButtons.add(btn);
        conteneur.add(btn);
        conteneur.add(Box.createVerticalStrut(3));
    }

    private void activerNavBouton(JButton actif) {
        for (JButton b : navButtons) {
            if (b == actif) {
                b.setBackground(UIUtils.COLOR_PRIMARY);
                b.setForeground(UIUtils.COLOR_WHITE);
            } else {
                b.setBackground(UIUtils.COLOR_NAVY_SIDEBAR);
                b.setForeground(new Color(203, 213, 225));
            }
        }
    }

    public void afficherCard(String cardKey, String pageTitle) {
        lblPageTitle.setText(pageTitle);
        cardLayout.show(centerPanel, cardKey);

        switch (cardKey) {
            case "DASHBOARD": pnlDashboard.rafraichir(); break;
            case "ACCOUNT": pnlAccount.rafraichir(); break;
            case "DEPOT": pnlDepot.rafraichir(); break;
            case "RETRAIT": pnlRetrait.rafraichir(); break;
            case "VIREMENT": pnlVirement.rafraichir(); break;
            case "RECEPTION": pnlReception.rafraichir(); break;
            case "HISTORIQUE": pnlHistorique.rafraichir(); break;
            case "EXCHANGE": pnlExchange.rafraichir(); break;
            case "CREDIT": pnlCredit.rafraichir(); break;
        }
    }

    public void naviguerVers(int index) {
        if (index >= 0 && index < navButtons.size()) {
            navButtons.get(index).doClick();
        }
    }

    public void rafraichirToutesLesVues() {
        BanqueClientApp.rafraichirSession();
        Compte c = BanqueClientApp.getCompteClient();
        if (c != null && lblUserRip != null) {
            lblUserRip.setText("RIP: " + UIUtils.formaterRip(c.getNumeroCompte()));
        }
        pnlDashboard.rafraichir();
        pnlAccount.rafraichir();
        pnlDepot.rafraichir();
        pnlRetrait.rafraichir();
        pnlVirement.rafraichir();
        pnlReception.rafraichir();
        pnlHistorique.rafraichir();
        pnlExchange.rafraichir();
        pnlCredit.rafraichir();
    }
}

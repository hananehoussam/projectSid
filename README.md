# TrustPay – Plateforme Bancaire & Paiements BaridiMob (RIP)

Application bancaire distribuée universitaire complète développée en **Java SE**, **Java Swing (UI Moderne)**, **Java RMI**, **Threads** et **SQLite (JDBC)**.

---

## 1. Nouveautés & Identité Visuelle

- **Nom officiel** : **TrustPay** (Système Financier & Virements BaridiMob).
- **Titulaire Principal** : **Bensalm Hanane**
- **Âge** : **22 ans**
- **Format des Comptes** : **RIP BaridiMob Algérie (20 chiffres)** :
  - **Bensalm Hanane (Client A)** : `007 99999 0020240001 85` (`00799999002024000185`)
  - **Kaddour Sarah (Client B)** : `007 99999 0020240002 92` (`00799999002024000292`)
- **Design UI Haute Définition** :
  - Carte VIP BaridiMob avec affichage formaté et bouton direct "Copier le RIP".
  - Palette moderne Midnight Navy (`#0B132B`), Electric Royal Blue (`#2563EB`) et Cyan Baridi (`#0EA5E9`).
  - Champs de saisie avec bordure réactive au focus.
  - Sidebar latérale à 10 onglets sans coupure ni ascenseur disgracieux.

---

## 2. Arborescence du Projet

```text
project banque/
├── banque.db                        # Base de données locale SQLite (auto-créée au lancement)
├── bin/                             # Fichiers .class compilés
├── lib/
│   └── sqlite-jdbc.jar              # Driver JDBC SQLite officiel
├── sql/
│   └── database.sql                 # Script SQL de référence avec RIP BaridiMob
├── src/
│   ├── client/                      # Interface Graphique Java Swing TrustPay
│   │   ├── BanqueClientApp.java     # Point d'entrée avec lissage des polices (Antialiasing)
│   │   ├── LoginView.java           # Connexion TrustPay (Bensalm Hanane pré-remplie)
│   │   ├── RegisterView.java        # Inscription & génération automatique de RIP BaridiMob
│   │   ├── MainDashboardView.java   # Conteneur principal avec les 10 pages du menu latéral
│   │   ├── DashboardPanel.java      # Dashboard avec carte VIP BaridiMob et accès rapides
│   │   ├── AccountPanel.java        # Mon compte (Bensalm Hanane, 22 ans, RIP & devises)
│   │   ├── DepotPanel.java          # Page 3 : Dépôt d'argent
│   │   ├── RetraitPanel.java        # Page 4 : Retrait d'argent (bloqué si solde insuffisant)
│   │   ├── VirementPanel.java       # Page 5 : Virement par RIP BaridiMob (20 chiffres)
│   │   ├── ReceptionVirementsPanel.java # Page 6 : Consultation des virements reçus
│   │   ├── HistoriqueTransactionsPanel.java # Page 7 : Historique filtrable par type
│   │   ├── ExchangeRatesPanel.java  # Page 8 : Taux de change (EUR, USD, DZD) & convertisseur
│   │   ├── CreditPanel.java         # Page 9 : Crédit (limite 30% salaire) & tableau d'amortissement
│   │   └── UIUtils.java             # Design System Fintech (arrondis, cartes VIP, antialiasing)
│   ├── server/                      # Côté Serveur & Concurrence
│   │   ├── BanqueServer.java        # Lanceur du registre RMI TrustPay (port 1099)
│   │   └── BanqueRemoteImpl.java    # Implémentation du service bancaire & atomicité ACID
│   ├── rmi/                         # Interfaces et DTO
│   │   ├── BanqueRemote.java        # Interface distante RMI
│   │   └── ResultatCredit.java      # DTO résultat de crédit avec liste d'amortissement
│   ├── model/                       # Modèles métiers sérialisables
│   │   ├── Client.java              # Client (Bensalm Hanane, 22 ans)
│   │   ├── Compte.java              # Compte bancaire avec RIP 20 chiffres
│   │   ├── Transaction.java         # Dépôt, retrait, virement émis/reçu
│   │   ├── Virement.java            # Virement de compte à compte avec RIP
│   │   ├── Credit.java              # Dossiers de crédits
│   │   ├── EcheanceAmortissement.java # Lignes du tableau d'amortissement
│   │   └── TauxChange.java          # Devises EUR/DZD, USD/DZD, etc.
│   ├── dao/                         # Couche d'accès aux données (PreparedStatement)
│   │   ├── ClientDAO.java, CompteDAO.java, TransactionDAO.java, VirementDAO.java, CreditDAO.java, TauxChangeDAO.java
│   └── database/                    # Connexion SQLite et sécurité
│       ├── DatabaseConnection.java  # Auto-initialisation de la base SQLite et des comptes de test
│       └── PasswordUtil.java        # Hachage SHA-256 standard
├── compile.bat                      # 1. Compilation du projet TrustPay
├── run-server.bat                   # 2. Lancement du serveur RMI
└── run-client.bat                   # 3. Lancement de l'application Swing
```

---

## 3. Identifiants de Démonstration (Bensalm Hanane)

- **Titulaire** : **Bensalm Hanane**
- **Âge** : **22 ans**
- **Salaire** : **75 000,00 DZD**
- **Email** : `hanane.bensalm@email.com`
- **Mot de passe** : `password123`
- **Numéro RIP BaridiMob (20 chiffres)** : `007 99999 0020240001 85`
- **Solde disponible** : `150 000,00 DZD`

### Compte Destinataire pour tester les virements :
- **Bénéficiaire** : **Kaddour Sarah**
- **Numéro RIP BaridiMob** : `007 99999 0020240002 92`
- **Email** : `sarah.kaddour@email.com`
- **Mot de passe** : `password123`

---

## 4. Comment Tester le Virement par RIP BaridiMob

1. Connectez-vous avec le compte de **Bensalm Hanane**.
2. Dans le menu latéral, cliquez sur **`5. Virement`**.
3. Le formulaire de virement s'affiche :
   - Le champ **RIP Destinataire** est pré-rempli avec le RIP de Sarah : `00799999002024000292` (les espaces sont acceptés).
   - Montant : entrez par exemple `3000 DZD`.
   - Cliquez sur **« Confirmer et Envoyer les Fonds »**.
4. Le transfert est exécuté de manière atomique :
   - Hanane est débitée de 3 000 DZD.
   - Sarah est immédiatement créditée de 3 000 DZD.
5. Cliquez sur **`7. Historique des transactions`** pour voir la ligne du virement émis.
6. Cliquez sur **`10. Déconnexion`**, puis connectez-vous avec `sarah.kaddour@email.com` (`password123`).
7. Allez dans **`6. Réception des virements`** : Sarah voit le paiement reçu de Hanane avec son nom et son RIP !

---

## 5. Comment Créer un Nouveau Compte (Enregistrement en Base SQLite)

Conforme au barème de l'enseignante (**Section C - 1 point**) :

1. Depuis la page de connexion, cliquez sur **`+ Créer un Nouveau Compte TrustPay`** (ou depuis le Dashboard via le bouton **`+ Nouveau Compte`**).
2. Le formulaire d'ouverture s'affiche :
   - **Nom et Prénom**
   - **Âge** (vérification de la majorité légale >= 18 ans)
   - **Salaire mensuel**
   - **Email unique**
   - **Mot de passe** (sécurisé avec SHA-256)
3. *Astuce de soutenance* : Cliquez sur **`Exemple Automatique`** pour pré-remplir instantanément les champs.
4. Cliquez sur **`Créer et Enregistrer`** :
   - Le serveur RMI génère automatiquement un **numéro RIP BaridiMob unique de 20 chiffres** (`00799999...`).
   - Le client et le compte sont sauvegardés de manière atomique et persistante dans SQLite (`banque.db`).
   - Un message de félicitations s'affiche avec le RIP attribué et propose de **se connecter directement au compte créé** !

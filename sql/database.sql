-- =====================================================================
-- PROJET UNIVERSITAIRE : TRUSTPAY - Système Informatique Bancaire
-- Script de référence de la base de données SQLite (banque.db)
-- =====================================================================

-- 1. Table des clients
CREATE TABLE IF NOT EXISTS clients (
    id_client INTEGER PRIMARY KEY AUTOINCREMENT,
    nom TEXT NOT NULL,
    prenom TEXT NOT NULL,
    age INTEGER NOT NULL,
    salaire REAL NOT NULL,
    email TEXT NOT NULL UNIQUE,
    mot_de_passe TEXT NOT NULL,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Table des comptes bancaires (avec numéro RIP BaridiMob 20 chiffres)
CREATE TABLE IF NOT EXISTS comptes (
    id_compte INTEGER PRIMARY KEY AUTOINCREMENT,
    numero_compte TEXT NOT NULL UNIQUE,
    solde REAL NOT NULL DEFAULT 0.0,
    type_compte TEXT DEFAULT 'COURANT',
    id_client INTEGER NOT NULL,
    date_ouverture TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_client) REFERENCES clients(id_client) ON DELETE CASCADE
);

-- 3. Table des transactions (Dépôts, Retraits, Virements reçus/émis)
CREATE TABLE IF NOT EXISTS transactions (
    id_transaction INTEGER PRIMARY KEY AUTOINCREMENT,
    id_compte INTEGER NOT NULL,
    type_operation TEXT NOT NULL, -- "DEPOT", "RETRAIT", "VIREMENT_ENVOYE", "VIREMENT_RECU"
    montant REAL NOT NULL,
    solde_apres REAL NOT NULL,
    description TEXT,
    date_transaction TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_compte) REFERENCES comptes(id_compte) ON DELETE CASCADE
);

-- 4. Table des virements (Transferts de compte à compte)
CREATE TABLE IF NOT EXISTS virements (
    id_virement INTEGER PRIMARY KEY AUTOINCREMENT,
    id_compte_expediteur INTEGER NOT NULL,
    id_compte_destinataire INTEGER NOT NULL,
    montant REAL NOT NULL,
    statut TEXT NOT NULL, -- "VALIDE", "REFUSE"
    motif TEXT,
    date_virement TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_compte_expediteur) REFERENCES comptes(id_compte),
    FOREIGN KEY (id_compte_destinataire) REFERENCES comptes(id_compte)
);

-- 5. Table des demandes de crédits
CREATE TABLE IF NOT EXISTS credits (
    id_credit INTEGER PRIMARY KEY AUTOINCREMENT,
    id_client INTEGER NOT NULL,
    montant_demande REAL NOT NULL,
    duree_mois INTEGER NOT NULL,
    mensualite REAL NOT NULL,
    taux_interet REAL NOT NULL,
    statut TEXT NOT NULL, -- "ACCORDE", "REFUSE"
    motif TEXT,
    date_demande TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_client) REFERENCES clients(id_client) ON DELETE CASCADE
);

-- 6. Table des taux de change
CREATE TABLE IF NOT EXISTS taux_change (
    id_taux INTEGER PRIMARY KEY AUTOINCREMENT,
    devise_source TEXT NOT NULL,
    devise_cible TEXT NOT NULL,
    taux REAL NOT NULL,
    date_mise_a_jour TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (devise_source, devise_cible)
);

-- =====================================================================
-- JEU D'ESSAI : DEUX CLIENTS AVEC RIP BARIDIMOB
-- Mot de passe pour les deux comptes : "password123"
-- SHA-256 : ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f
-- =====================================================================

-- Client A : BENSALM HANANE (Compte principal de test, Âge 22 ans)
INSERT OR IGNORE INTO clients (id_client, nom, prenom, age, salaire, email, mot_de_passe) VALUES
(1, 'Bensalm', 'Hanane', 22, 75000.0, 'hanane.bensalm@email.com', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f');

-- Client B : KADDOUR SARAH (Destinataire pour tester les virements)
INSERT OR IGNORE INTO clients (id_client, nom, prenom, age, salaire, email, mot_de_passe) VALUES
(2, 'Kaddour', 'Sarah', 30, 95000.0, 'sarah.kaddour@email.com', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f');

-- Comptes associés (Format RIP BaridiMob Algérie : 20 chiffres)
INSERT OR IGNORE INTO comptes (id_compte, numero_compte, solde, type_compte, id_client) VALUES
(1, '00799999002024000185', 150000.0, 'COURANT', 1),
(2, '00799999002024000292', 50000.0, 'COURANT', 2);

-- Transactions initiales
INSERT OR IGNORE INTO transactions (id_compte, type_operation, montant, solde_apres, description) VALUES
(1, 'DEPOT', 100000.0, 100000.0, 'Versement initial ouverture compte'),
(1, 'DEPOT', 60000.0, 160000.0, 'Virement de salaire mensuel'),
(1, 'RETRAIT', 10000.0, 150000.0, 'Retrait distributeur GAB'),
(2, 'DEPOT', 50000.0, 50000.0, 'Dépôt initial');

-- Taux de change configurables
INSERT OR IGNORE INTO taux_change (devise_source, devise_cible, taux) VALUES
('EUR', 'DZD', 146.50),
('USD', 'DZD', 134.80),
('DZD', 'EUR', 0.00682),
('DZD', 'USD', 0.00741),
('EUR', 'USD', 1.0868),
('USD', 'EUR', 0.9201);

-- Exemple de crédit accordé
INSERT OR IGNORE INTO credits (id_client, montant_demande, duree_mois, mensualite, taux_interet, statut, motif) VALUES
(1, 200000.0, 24, 9166.67, 5.0, 'ACCORDE', 'Dossier approuvé : Mensualité inférieure à 30% du salaire');

-- ===============================================
-- SCRIPT DE CRÉATION DES TABLES
-- ===============================================

-- Table: livres
CREATE TABLE IF NOT EXISTS livres (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    isbn VARCHAR(20) NOT NULL UNIQUE,
    titre VARCHAR(200) NOT NULL,
    auteur VARCHAR(100) NOT NULL,
    editeur VARCHAR(100) NOT NULL,
    annee_publication INT NOT NULL,
    categorie VARCHAR(50) NOT NULL,
    description CLOB,
    nombre_exemplaires INT DEFAULT 1,
    disponible BOOLEAN DEFAULT TRUE,
    image_couverture VARCHAR(255),
    version INT,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    date_modification TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes for livres
CREATE INDEX IF NOT EXISTS idx_titre ON livres (titre);
CREATE INDEX IF NOT EXISTS idx_auteur ON livres (auteur);
CREATE INDEX IF NOT EXISTS idx_categorie ON livres (categorie);
CREATE INDEX IF NOT EXISTS idx_isbn ON livres (isbn);
CREATE INDEX IF NOT EXISTS idx_disponible ON livres (disponible);

-- Table: membres
CREATE TABLE IF NOT EXISTS membres (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    numero VARCHAR(20) NOT NULL UNIQUE,
    nom VARCHAR(50) NOT NULL,
    prenom VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    telephone VARCHAR(20),
    adresse VARCHAR(200),
    ville VARCHAR(100),
    code_postal VARCHAR(10),
    date_inscription DATE NOT NULL,
    actif BOOLEAN DEFAULT TRUE,
    penalites_total DECIMAL(10,2) DEFAULT 0,
    version INTEGER,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    date_modification TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes for membres
CREATE INDEX IF NOT EXISTS idx_nom ON membres (nom);
CREATE INDEX IF NOT EXISTS idx_email ON membres (email);
CREATE INDEX IF NOT EXISTS idx_numero ON membres (numero);
CREATE INDEX IF NOT EXISTS idx_actif ON membres (actif);

-- Table: emprunts
CREATE TABLE IF NOT EXISTS emprunts (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    livre_id BIGINT NOT NULL,
    membre_id BIGINT NOT NULL,
    date_emprunt DATE NOT NULL,
    date_retour_prevue DATE NOT NULL,
    date_retour_effective DATE,
    statut VARCHAR(20) NOT NULL DEFAULT 'EN_COURS',
    prolonge BOOLEAN DEFAULT FALSE,
    penalite DECIMAL(10,2) DEFAULT 0,
    version INTEGER,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    date_modification TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (livre_id) REFERENCES livres(id),
    FOREIGN KEY (membre_id) REFERENCES membres(id)
);

-- Indexes for emprunts
CREATE INDEX IF NOT EXISTS idx_livre ON emprunts (livre_id);
CREATE INDEX IF NOT EXISTS idx_membre ON emprunts (membre_id);
CREATE INDEX IF NOT EXISTS idx_statut ON emprunts (statut);
CREATE INDEX IF NOT EXISTS idx_date_retour ON emprunts (date_retour_prevue);

-- Table: reservations
CREATE TABLE IF NOT EXISTS reservations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    livre_id BIGINT NOT NULL,
    membre_id BIGINT NOT NULL,
    date_reservation DATE NOT NULL,
    date_expiration DATE NOT NULL,
    statut VARCHAR(20) NOT NULL DEFAULT 'EN_ATTENTE',
    position INT,
    date_notification DATE,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    date_modification TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (livre_id) REFERENCES livres(id),
    FOREIGN KEY (membre_id) REFERENCES membres(id),
    UNIQUE (livre_id, membre_id, statut)
);

-- Indexes for reservations
CREATE INDEX IF NOT EXISTS idx_livre_res ON reservations (livre_id);
CREATE INDEX IF NOT EXISTS idx_membre_res ON reservations (membre_id);
CREATE INDEX IF NOT EXISTS idx_statut_res ON reservations (statut);

-- Table: penalites
CREATE TABLE IF NOT EXISTS penalites (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    emprunt_id BIGINT NOT NULL,
    membre_id BIGINT NOT NULL,
    montant DECIMAL(10,2) NOT NULL,
    date_penalite DATE NOT NULL,
    payee BOOLEAN DEFAULT FALSE,
    date_paiement DATE,
    version INTEGER,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (emprunt_id) REFERENCES emprunts(id) ON DELETE CASCADE,
    FOREIGN KEY (membre_id) REFERENCES membres(id)
);

-- Indexes for penalites
CREATE INDEX IF NOT EXISTS idx_membre_pen ON penalites (membre_id);
CREATE INDEX IF NOT EXISTS idx_payee ON penalites (payee);

-- Table: users
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    actif BOOLEAN DEFAULT TRUE,
    locked BOOLEAN DEFAULT FALSE,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    date_modification TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    derniere_connexion TIMESTAMP NULL,
    failed_attempts INT DEFAULT 0,
    lock_time TIMESTAMP NULL,
    membre_id BIGINT,
    FOREIGN KEY (membre_id) REFERENCES membres(id) ON DELETE SET NULL
);

-- Indexes for users
CREATE INDEX IF NOT EXISTS idx_email_users ON users (email);
CREATE INDEX IF NOT EXISTS idx_role_users ON users (role);

-- Table: refresh_tokens
CREATE TABLE IF NOT EXISTS refresh_tokens (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    token VARCHAR(255) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    expiry_date TIMESTAMP NOT NULL,
    revoked BOOLEAN DEFAULT FALSE,
    device_info VARCHAR(255),
    ip_address VARCHAR(45),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Indexes for refresh_tokens
CREATE INDEX IF NOT EXISTS idx_token_refresh ON refresh_tokens (token);
CREATE INDEX IF NOT EXISTS idx_user_refresh ON refresh_tokens (user_id);

-- Table: password_reset_tokens
CREATE TABLE IF NOT EXISTS password_reset_tokens (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    token VARCHAR(255) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    expiry_date TIMESTAMP NOT NULL,
    used BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Indexes for password_reset_tokens
CREATE INDEX IF NOT EXISTS idx_token_password ON password_reset_tokens (token);
CREATE INDEX IF NOT EXISTS idx_user_password ON password_reset_tokens (user_id);

-- Table: login_attempts
CREATE TABLE IF NOT EXISTS login_attempts (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(100) NOT NULL,
    ip_address VARCHAR(45),
    success BOOLEAN DEFAULT FALSE,
    attempt_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    user_agent TEXT
);

-- Indexes for login_attempts
CREATE INDEX IF NOT EXISTS idx_email_login ON login_attempts (email);
CREATE INDEX IF NOT EXISTS idx_time_login ON login_attempts (attempt_time);

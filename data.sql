DROP TABLE IF EXISTS reservation;
DROP TABLE IF EXISTS creneau;
DROP TABLE IF EXISTS utilisateur;
DROP TABLE IF EXISTS parametre;
DROP TABLE IF EXISTS compteur_clics;

CREATE TABLE utilisateur (
    id_utilisateur SERIAL PRIMARY KEY,
    nom VARCHAR(100) NOT NULL, 
    prenom VARCHAR(100) NOT NULL, 
    email VARCHAR(255) UNIQUE NOT NULL, 
    mot_de_passe_hash VARCHAR(255) NOT NULL,
    telephone VARCHAR(20), 
    role VARCHAR(10) CHECK (role IN ('USER', 'ADMIN')) NOT NULL,
    date_inscription DATE NOT NULL 
);




CREATE TABLE reservation (
    id_reservation SERIAL PRIMARY KEY,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    date_creneau DATE NOT NULL,
    heure_creneau TIME NOT NULL,
    nb_personnes INT DEFAULT 1 NOT NULL CHECK (nb_personnes >= 1),
    statut VARCHAR(20) CHECK (statut IN ('CONFIRME', 'ANNULE')) NOT NULL,
    commentaire TEXT,
    id_utilisateur INT,
    CONSTRAINT fk_reservation_utilisateur FOREIGN KEY (id_utilisateur) REFERENCES utilisateur(id_utilisateur)
);

CREATE TABLE parametre (
    id_parametre SERIAL PRIMARY KEY,
    cle VARCHAR(100) UNIQUE NOT NULL,
    valeur VARCHAR(255) NOT NULL,
    type_valeur VARCHAR(10) CHECK (type_valeur IN ('INT','STRING','TIME','BOOLEAN')) NOT NULL,
    description TEXT
);


INSERT INTO utilisateur (nom, prenom, email, mot_de_passe_hash, telephone, role, date_inscription) VALUES
('Dupont', 'Jean', 'jean.dupont@email.com', 'hash_mdp_123', '0601020304', 'USER', '2023-10-01'),
('Martin', 'Sophie', 'sophie.martin@email.com', 'hash_mdp_456', NULL, 'ADMIN', '2023-10-02'),
('Bernard', 'Luc', 'luc.bernard@email.com', 'hash_mdp_789', '0708091011', 'USER', '2023-10-03');



INSERT INTO reservation (date_creneau, heure_creneau, nb_personnes, statut, commentaire, id_utilisateur) VALUES
(DATEADD('DAY', 1, CURRENT_DATE), TIME '09:00', 1, 'CONFIRME', NULL, NULL),
(DATEADD('DAY', 1, CURRENT_DATE), TIME '10:30', 1, 'CONFIRME', 'Besoin d''un accès PMR', 1),
(DATEADD('DAY', 1, CURRENT_DATE), TIME '11:00', 1, 'ANNULE', 'Annulation de dernière minute', 3);

INSERT INTO parametre (cle, valeur, type_valeur, description) VALUES
('titre', 'Cabinet du Dr Martin', 'STRING', 'Titre affiché en haut du site'),
('logo', '/images/images.png', 'STRING', 'Chemin du logo depuis la racine du site'),
('jours_ouvert', '1,2,3,4,5', 'STRING', 'Numéros des jours ouverts (1 = lundi)'),
('capacite_max_par_creneau', '1', 'INT', 'Capacité d''un créneau'),
('nb_max_par_creneau', '1', 'INT', 'Nombre max de places par réservation'),
('duree_creneau_minutes', '15', 'INT', 'Durée d''un créneau'),
('heure_ouverture', '09:00', 'TIME', 'Heure d''ouverture'),
('heure_fermeture', '18:00', 'TIME', 'Heure de fermeture'),
('delai_annulation_heures', '24', 'INT', 'Délai minimum pour annuler');




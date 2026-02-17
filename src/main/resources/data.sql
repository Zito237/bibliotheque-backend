-- ===============================================
-- INSERTION DES DONNÉES DE TEST
-- ===============================================

-- Insertion des livres
INSERT INTO livres (isbn, titre, auteur, editeur, annee_publication, categorie, description, nombre_exemplaires, disponible, image_couverture) VALUES
('978-2-07-036002-8', 'Le Petit Prince', 'Antoine de Saint-Exupery', 'Gallimard', 1943, 'Roman', 'Le recit des aventures poetiques et symboliques d''un petit garcon venu d''une autre planete.', 3, TRUE, 'le-petit-prince.jpg'),
('978-2-253-06721-0', 'Les Miserables', 'Victor Hugo', 'Le Livre de Poche', 1862, 'Roman', 'L''histoire de Jean Valjean, ancien forcat devenu honnete homme.', 2, TRUE, 'les-miserables.jpg'),
('978-2-07-040923-9', 'L''Etranger', 'Albert Camus', 'Gallimard', 1942, 'Roman', 'Le roman de l''absurde, l''histoire de Meursault.', 2, FALSE, 'letranger.jpg'),
('978-2-08-070043-2', 'Madame Bovary', 'Gustave Flaubert', 'Flammarion', 1857, 'Roman', 'Le portrait d''une femme insatisfaite et romanesque.', 1, TRUE, 'madame-bovary.jpg'),
('978-2-266-25017-5', 'Le Rouge et le Noir', 'Stendhal', 'Pocket', 1830, 'Roman', 'L''ascension sociale de Julien Sorel dans la France de la Restauration.', 1, TRUE, 'rouge-noir.jpg'),
('978-2-07-036017-2', 'La Peste', 'Albert Camus', 'Gallimard', 1947, 'Roman', 'Le recit de la lutte contre la peste dans la ville d''Oran.', 2, TRUE, 'la-peste.jpg'),
('978-2-253-09934-1', 'Le Comte de Monte-Cristo', 'Alexandre Dumas', 'Le Livre de Poche', 1844, 'Roman', 'L''histoire d''Edmond Dantes, injustement emprisonne au chateau d''If.', 2, TRUE, 'monte-cristo.jpg'),
('978-2-07-037624-1', 'Voyage au bout de la nuit', 'Louis-Ferdinand Celine', 'Gallimard', 1932, 'Roman', 'Le parcours de Ferdinand Bardamu a travers la guerre, l''Afrique et l''Amerique.', 1, FALSE, 'voyage.jpg'),
('978-2-08-070012-8', 'Germinal', 'Emile Zola', 'Flammarion', 1885, 'Roman', 'La vie des mineurs dans le nord de la France.', 2, TRUE, 'germinal.jpg'),
('978-2-07-038264-8', 'L''Assommoir', 'Emile Zola', 'Gallimard', 1877, 'Roman', 'Le destin tragique de Gervaise Macquart dans le Paris ouvrier.', 1, TRUE, 'assommoir.jpg'),
('978-2-02-028661-5', 'Les Fleurs du mal', 'Charles Baudelaire', 'Points', 1857, 'Poesie', 'Recueil de poemes majeurs de la litterature francaise.', 2, TRUE, 'fleurs-mal.jpg'),
('978-2-08-070071-5', 'Le Pere Goriot', 'Honore de Balzac', 'Flammarion', 1835, 'Roman', 'L''histoire du pere Goriot et de ses filles ingrates.', 1, TRUE, 'pere-goriot.jpg'),
('978-2-07-041653-4', 'La Condition humaine', 'Andre Malraux', 'Gallimard', 1933, 'Roman', 'Le roman de la revolution chinoise a Shanghai en 1927.', 1, FALSE, 'condition-humaine.jpg'),
('978-2-07-040927-7', 'Candide', 'Voltaire', 'Gallimard', 1759, 'Conte philosophique', 'Le voyage initiatique de Candide a la recherche du meilleur des mondes possibles.', 2, TRUE, 'candide.jpg'),
('978-2-08-070050-0', 'Manon Lescaut', 'Abbe Prevost', 'Flammarion', 1731, 'Roman', 'L''histoire passionnelle du chevalier Des Grieux et de Manon Lescaut.', 1, TRUE, 'manon.jpg');

-- Insertion des membres
INSERT INTO membres (numero, nom, prenom, email, telephone, adresse, ville, code_postal, date_inscription, actif, penalites_total) VALUES
('MEM001', 'Dupont', 'Jean', 'jean.dupont@email.com', '06 12 34 56 78', '123 Rue de la République', 'Paris', '75001', '2023-01-15', TRUE, 0),
('MEM002', 'Martin', 'Marie', 'marie.martin@email.com', '06 23 45 67 89', '45 Avenue Victor Hugo', 'Lyon', '69002', '2023-02-20', TRUE, 2.50),
('MEM003', 'Bernard', 'Pierre', 'pierre.bernard@email.com', '06 34 56 78 90', '8 Boulevard Saint-Michel', 'Marseille', '13001', '2023-03-10', TRUE, 0),
('MEM004', 'Petit', 'Sophie', 'sophie.petit@email.com', '06 45 67 89 01', '15 Rue des Lilas', 'Bordeaux', '33000', '2023-04-05', TRUE, 0),
('MEM005', 'Robert', 'Lucas', 'lucas.robert@email.com', '06 56 78 90 12', '27 Place de la Mairie', 'Lille', '59000', '2023-05-12', FALSE, 5.00),
('MEM006', 'Richard', 'Emma', 'emma.richard@email.com', '06 67 89 01 23', '3 Rue Victor Hugo', 'Toulouse', '31000', '2023-06-18', TRUE, 0),
('MEM007', 'Durand', 'Thomas', 'thomas.durand@email.com', '06 78 90 12 34', '92 Avenue des Champs-Élysées', 'Paris', '75008', '2023-07-22', TRUE, 0),
('MEM008', 'Moreau', 'Julie', 'julie.moreau@email.com', '06 89 01 23 45', '56 Rue de la Paix', 'Nantes', '44000', '2023-08-30', TRUE, 1.50),
('MEM009', 'Simon', 'Nicolas', 'nicolas.simon@email.com', '06 90 12 34 56', '14 Boulevard Gambetta', 'Strasbourg', '67000', '2023-09-14', TRUE, 0),
('MEM010', 'Laurent', 'Claire', 'claire.laurent@email.com', '06 01 23 45 67', '33 Rue Nationale', 'Rennes', '35000', '2023-10-01', TRUE, 0);

-- Insertion des emprunts
-- Insertion d'emprunts supplémentaires pour les tests
INSERT INTO emprunts (livre_id, membre_id, date_emprunt, date_retour_prevue, date_retour_effective, statut, prolonge, penalite) VALUES
(6, 1, '2024-02-01', '2024-02-15', NULL, 'EN_COURS', FALSE, 0),
(9, 3, '2024-01-28', '2024-02-11', NULL, 'EN_COURS', FALSE, 0),
(11, 7, '2024-01-25', '2024-02-08', '2024-02-07', 'RETOURNE', FALSE, 0),
(14, 9, '2024-01-20', '2024-02-03', '2024-02-05', 'RETOURNE', FALSE, 1.00),
(15, 2, '2024-01-15', '2024-01-29', '2024-01-28', 'RETOURNE', FALSE, 0),
(2, 4, '2024-01-30', '2024-02-13', NULL, 'EN_COURS', TRUE, 0),
(7, 8, '2024-01-22', '2024-02-05', NULL, 'EN_RETARD', FALSE, 6.50),
(4, 10, '2024-02-02', '2024-02-16', NULL, 'EN_COURS', FALSE, 0),
(1, 6, '2024-01-18', '2024-02-01', '2024-01-31', 'RETOURNE', FALSE, 0),
(12, 5, '2024-01-10', '2024-01-24', '2024-01-26', 'RETOURNE', FALSE, 1.00);
-- Insertion des réservations
-- Insertion de réservations supplémentaires pour les tests
INSERT INTO reservations (livre_id, membre_id, date_reservation, date_expiration, statut, position, date_notification) VALUES
(3, 7, '2024-02-05', '2024-02-12', 'EN_ATTENTE', 1, NULL),
(8, 9, '2024-02-04', '2024-02-11', 'EN_ATTENTE', 1, NULL),
(13, 2, '2024-02-03', '2024-02-10', 'ACTIVE', 1, '2024-02-09'),
(3, 4, '2024-02-06', '2024-02-13', 'EN_ATTENTE', 2, NULL),
(3, 6, '2024-02-07', '2024-02-14', 'EN_ATTENTE', 3, NULL),
(1, 5, '2024-02-01', '2024-02-08', 'TERMINEE', 1, '2024-02-07'),
(5, 8, '2024-01-28', '2024-02-04', 'EXPIREE', NULL, NULL),
(10, 1, '2024-02-02', '2024-02-09', 'ANNULEE', NULL, NULL);
-- Insertion des pénalités
INSERT INTO penalites (emprunt_id, membre_id, montant, date_penalite, payee, date_paiement) VALUES
(2, 2, 7.00, '2024-01-25', FALSE, NULL),
(5, 5, 5.50, '2024-01-27', FALSE, NULL);
-- Créer un admin
INSERT INTO users (email, password, role, actif, locked, failed_attempts) VALUES 
('admin@bibliotheque.com', '$2b$10$gPIgv7dJhCTJJ32EEIUr3OEyyLtsZhHoedAbqtrZmcizb3bdbJoRW', 'ADMIN', TRUE, FALSE, 0);

-- Créer un bibliothécaire
INSERT INTO users (email, password, role, actif, locked, failed_attempts) VALUES 
('biblio@bibliotheque.com', '$2b$10$gPIgv7dJhCTJJ32EEIUr3OEyyLtsZhHoedAbqtrZmcizb3bdbJoRW', 'BIBLIOTHECAIRE', TRUE, FALSE, 0);

-- Associer des membres existants à des utilisateurs
UPDATE users SET membre_id = 1 WHERE email = 'admin@bibliotheque.com';
UPDATE users SET membre_id = 2 WHERE email = 'biblio@bibliotheque.com';

-- Créer des utilisateurs pour les membres
INSERT INTO users (email, password, role, actif, membre_id, failed_attempts) 
SELECT email, '$2b$10$gPIgv7dJhCTJJ32EEIUr3OEyyLtsZhHoedAbqtrZmcizb3bdbJoRW', 'MEMBRE', TRUE, id, 0 
FROM membres WHERE id NOT IN (SELECT membre_id FROM users WHERE membre_id IS NOT NULL);

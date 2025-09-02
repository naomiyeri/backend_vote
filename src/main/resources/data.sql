-- Initialisation des filières
INSERT INTO filiere (nom, description, code, status) VALUES 
('Génie Logiciel', 'Formation en développement logiciel et applications', 'GLE', true),
('Génie Réseaux et Télécommunications', 'Formation en réseaux et télécommunications', 'GRT', true),
('Génie Industriel', 'Formation en génie industriel et logistique', 'GIN', true),
('Génie Civil', 'Formation en génie civil et construction', 'GCV', true),
('Génie Mécanique', 'Formation en génie mécanique et conception', 'GMC', true),
('Génie Électrique', 'Formation en génie électrique et automatismes', 'GEL', true),
('Génie Chimique', 'Formation en génie chimique et procédés', 'GCH', true),
('Génie des Matériaux', 'Formation en science des matériaux', 'GMA', true);

-- Création d'un administrateur par défaut (mot de passe: admin123)
-- Note: Le mot de passe doit être hashé avec BCrypt
-- INSERT INTO utilisateur (nom, prenom, email, mot_de_passe, role, actif, date_creation) VALUES 
-- ('Admin', 'Système', 'admin@vote.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'ADMIN', true, NOW());

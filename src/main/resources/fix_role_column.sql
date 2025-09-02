-- Script pour corriger la colonne role dans la table utilisateur
-- Exécutez ce script dans votre base de données MySQL

-- Modifier la colonne role pour accepter des valeurs plus longues
ALTER TABLE utilisateur MODIFY COLUMN role VARCHAR(50) NOT NULL;

-- Vérifier que la modification a été appliquée
DESCRIBE utilisateur;








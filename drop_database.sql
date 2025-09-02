-- Script pour supprimer complètement la base de données
-- Exécutez ce script dans MySQL Workbench ou en ligne de commande MySQL

-- Supprimer la base de données si elle existe
DROP DATABASE IF EXISTS gestion_vote_db;

-- Créer une nouvelle base de données vide
CREATE DATABASE gestion_vote_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Utiliser la nouvelle base de données
USE gestion_vote_db;

-- Vérifier que la base de données est vide
SHOW TABLES;








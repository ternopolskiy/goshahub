-- Database initialization script for PostgreSQL
-- Run this script once to create the database
-- Usage: psql -U postgres -f init-db.sql

-- Check if database exists, if not create it
SELECT 'CREATE DATABASE goshahub'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'goshahub')\gexec

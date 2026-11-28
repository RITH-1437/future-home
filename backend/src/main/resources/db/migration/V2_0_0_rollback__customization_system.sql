-- Rollback Migration for Future Home Customization System
-- Version: 2.0.0
-- Date: April 2026
-- Use this script to rollback the customization system changes if needed

-- 1. Drop stored procedures
DROP PROCEDURE IF EXISTS CleanupExpiredShareLinks;
DROP PROCEDURE IF EXISTS UpdatePresetStats;
DROP PROCEDURE IF EXISTS GetPopularPresets;

-- 2. Drop triggers
DROP TRIGGER IF EXISTS customizations_updated_at;
DROP TRIGGER IF EXISTS presets_updated_at;

-- 3. Drop tables in reverse order (due to foreign key constraints)
DROP TABLE IF EXISTS share_links;
DROP TABLE IF EXISTS presets;
DROP TABLE IF EXISTS customizations;

-- 4. Remove added columns from existing tables
ALTER TABLE houses 
DROP COLUMN IF EXISTS supports_customization,
DROP COLUMN IF EXISTS has_3d_model,
DROP COLUMN IF EXISTS floor_plan_url,
DROP COLUMN IF EXISTS model_url;

-- Drop indexes that were created
DROP INDEX IF EXISTS idx_houses_supports_customization ON houses;
DROP INDEX IF EXISTS idx_houses_has_3d_model ON houses;

-- Rollback completed
SELECT 'Future Home Customization System rollback completed successfully' as status;
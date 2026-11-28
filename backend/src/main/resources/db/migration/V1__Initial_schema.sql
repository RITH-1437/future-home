-- Initial database schema for Future Home platform
-- Version: V1__Initial_schema.sql
-- Database: PostgreSQL

-- Create users table
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    uuid CHAR(36) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    role VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    email_verified BOOLEAN DEFAULT FALSE,
    email_verification_token VARCHAR(255),
    password_reset_token VARCHAR(255),
    password_reset_expires TIMESTAMP NULL,
    avatar_url VARCHAR(500),
    date_of_birth DATE,
    preferred_language VARCHAR(10) DEFAULT 'en',
    timezone VARCHAR(50) DEFAULT 'UTC',
    marketing_consent BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login_at TIMESTAMP NULL,
    deleted_at TIMESTAMP NULL
);

-- Create houses table
CREATE TABLE IF NOT EXISTS houses (
    id BIGSERIAL PRIMARY KEY,
    uuid CHAR(36) UNIQUE NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    property_type VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    base_price DECIMAL(15, 2) NOT NULL,
    currency VARCHAR(3) DEFAULT 'USD',
    bedrooms INTEGER NOT NULL,
    bathrooms DECIMAL(3, 1) NOT NULL,
    square_feet INTEGER,
    lot_size_acres DECIMAL(8, 4),
    year_built INTEGER,
    garage_spaces INTEGER DEFAULT 0,
    
    -- Location
    address_line1 VARCHAR(255) NOT NULL,
    address_line2 VARCHAR(255),
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    country VARCHAR(100) NOT NULL,
    postal_code VARCHAR(20) NOT NULL,
    latitude DECIMAL(10, 8),
    longitude DECIMAL(11, 8),
    
    -- SEO & Marketing
    slug VARCHAR(255) UNIQUE,
    meta_title VARCHAR(255),
    meta_description TEXT,
    featured BOOLEAN DEFAULT FALSE,
    featured_until TIMESTAMP NULL,
    
    -- 3D & Media
    has_3d_model BOOLEAN DEFAULT FALSE,
    model_url VARCHAR(500),
    virtual_tour_url VARCHAR(500),
    video_tour_url VARCHAR(500),
    
    -- Analytics
    view_count INTEGER DEFAULT 0,
    favorite_count INTEGER DEFAULT 0,
    inquiry_count INTEGER DEFAULT 0,
    
    -- Management
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    published_at TIMESTAMP NULL,
    deleted_at TIMESTAMP NULL,
    
    CONSTRAINT fk_houses_created_by FOREIGN KEY (created_by) REFERENCES users(id)
);

-- Create house_images table
CREATE TABLE IF NOT EXISTS house_images (
    id BIGSERIAL PRIMARY KEY,
    house_id BIGINT NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    thumbnail_url VARCHAR(500),
    alt_text VARCHAR(255),
    caption TEXT,
    image_type VARCHAR(20) DEFAULT 'GENERAL',
    room_type VARCHAR(50),
    sort_order INTEGER DEFAULT 0,
    is_primary BOOLEAN DEFAULT FALSE,
    width INTEGER,
    height INTEGER,
    file_size INTEGER,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_house_images_house FOREIGN KEY (house_id) REFERENCES houses(id) ON DELETE CASCADE
);

-- Create indexes for users
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_users_role ON users(role);
CREATE INDEX IF NOT EXISTS idx_users_status ON users(status);
CREATE INDEX IF NOT EXISTS idx_users_created_at ON users(created_at);

-- Create indexes for houses
CREATE INDEX IF NOT EXISTS idx_houses_status ON houses(status);
CREATE INDEX IF NOT EXISTS idx_houses_property_type ON houses(property_type);
CREATE INDEX IF NOT EXISTS idx_houses_price ON houses(base_price);
CREATE INDEX IF NOT EXISTS idx_houses_location ON houses(city, state);
CREATE INDEX IF NOT EXISTS idx_houses_bedrooms ON houses(bedrooms);
CREATE INDEX IF NOT EXISTS idx_houses_created_at ON houses(created_at);
CREATE INDEX IF NOT EXISTS idx_houses_featured ON houses(featured, featured_until);

-- Indexes for house_images
CREATE INDEX IF NOT EXISTS idx_house_images_house_id ON house_images(house_id);
CREATE INDEX IF NOT EXISTS idx_house_images_primary ON house_images(house_id, is_primary);
CREATE INDEX IF NOT EXISTS idx_house_images_sort ON house_images(house_id, sort_order);

-- Insert sample admin user (password: admin123)
INSERT INTO users (uuid, email, password_hash, first_name, last_name, role, status, email_verified) VALUES
(gen_random_uuid()::text, 'admin@futurehome.com', '$2a$12$LjTuQbzmL.XYyV9mhFfS5OG9gM4L4cNVVJqXAJ9HWXpwKjKQEbD2K', 'Admin', 'User', 'ADMIN', 'ACTIVE', TRUE);

-- Insert sample customer user (password: customer123)
INSERT INTO users (uuid, email, password_hash, first_name, last_name, role, status, email_verified) VALUES
(gen_random_uuid()::text, 'customer@futurehome.com', '$2a$12$LjTuQbzmL.XYyV9mhFfS5OG9gM4L4cNVVJqXAJ9HWXpwKjKQEbD2K', 'John', 'Smith', 'CUSTOMER', 'ACTIVE', TRUE);

-- Insert sample houses
INSERT INTO houses (uuid, title, description, property_type, base_price, bedrooms, bathrooms, square_feet,
                   address_line1, city, state, country, postal_code, latitude, longitude, slug, featured) VALUES
(gen_random_uuid()::text, 'Modern Prairie Villa', 'Beautiful modern villa with smart home features and stunning views. This property combines contemporary design with sustainable living.',
 'VILLA', 250000.00, 3, 2.5, 1500, '123 Oak Street', 'Austin', 'Texas', 'USA', '73301', 30.2672, -97.7431, 'modern-prairie-villa-austin', TRUE),

(gen_random_uuid()::text, 'Downtown Luxury Condo', 'Luxury condo in the heart of downtown with premium amenities including rooftop pool and fitness center.',
 'CONDO', 180000.00, 2, 2.0, 1200, '456 Main Avenue', 'Dallas', 'Texas', 'USA', '75201', 32.7767, -96.7970, 'downtown-luxury-condo-dallas', FALSE),

(gen_random_uuid()::text, 'Family Townhouse', 'Spacious townhouse perfect for growing families with private garden and garage.',
 'TOWNHOUSE', 320000.00, 4, 3.0, 2000, '789 Family Lane', 'Houston', 'Texas', 'USA', '77001', 29.7604, -95.3698, 'family-townhouse-houston', FALSE),

(gen_random_uuid()::text, 'Cozy Apartment', 'Charming apartment in quiet neighborhood with modern amenities and great location.',
 'APARTMENT', 120000.00, 1, 1.0, 800, '321 Quiet Street', 'San Antonio', 'Texas', 'USA', '78201', 29.4241, -98.4936, 'cozy-apartment-san-antonio', FALSE);

# 🗄️ Future Home - Database Schema Design

## 🎯 Database Architecture Overview

This document outlines the complete database schema for the Future Home platform, designed to support all features including user management, house listings, customization, payments, messaging, and 3D model data.

**Database**: PostgreSQL (recommended) or MySQL  
**ORM**: Spring Data JPA with Hibernate  
**Architecture**: Multi-tenant ready, optimized for real estate operations

---

## 📋 Table of Contents

1. [Core Entities](#core-entities)
2. [User Management](#user-management)
3. [Property Management](#property-management)
4. [Customization System](#customization-system)
5. [Payment & Finance](#payment-finance)
6. [Communication](#communication)
7. [System Management](#system-management)
8. [Indexes & Performance](#indexes-performance)
9. [Sample Data](#sample-data)

---

## 🏗️ Core Entities

### Entity Relationship Overview
```
Users ←→ Houses (Many-to-Many via Purchases)
Users ←→ Messages (One-to-Many)
Houses ←→ HouseImages (One-to-Many)
Houses ←→ HouseFeatures (Many-to-Many)
Houses ←→ CustomizationOptions (One-to-Many)
Purchases ←→ PurchaseCustomizations (One-to-Many)
Purchases ←→ InstallmentPlans (One-to-One)
InstallmentPlans ←→ InstallmentPayments (One-to-Many)
```

---

## 👥 User Management

### 1. users
Primary user account table supporting customers and admins.

```sql
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    uuid UUID UNIQUE NOT NULL DEFAULT gen_random_uuid(),
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    role VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER', -- CUSTOMER, ADMIN, SUPER_ADMIN
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE', -- ACTIVE, INACTIVE, SUSPENDED
    email_verified BOOLEAN DEFAULT FALSE,
    email_verification_token VARCHAR(255),
    password_reset_token VARCHAR(255),
    password_reset_expires TIMESTAMP,
    avatar_url VARCHAR(500),
    date_of_birth DATE,
    preferred_language VARCHAR(10) DEFAULT 'en',
    timezone VARCHAR(50) DEFAULT 'UTC',
    marketing_consent BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login_at TIMESTAMP,
    deleted_at TIMESTAMP -- Soft delete
);

-- Indexes
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_users_status ON users(status);
CREATE INDEX idx_users_created_at ON users(created_at);
```

### 2. user_profiles
Extended user profile information.

```sql
CREATE TABLE user_profiles (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    bio TEXT,
    address_line1 VARCHAR(255),
    address_line2 VARCHAR(255),
    city VARCHAR(100),
    state VARCHAR(100),
    country VARCHAR(100),
    postal_code VARCHAR(20),
    occupation VARCHAR(100),
    annual_income DECIMAL(15, 2),
    budget_min DECIMAL(15, 2),
    budget_max DECIMAL(15, 2),
    preferred_bedrooms INTEGER,
    preferred_bathrooms INTEGER,
    preferred_property_types TEXT[], -- Array of property types
    interested_locations TEXT[], -- Array of locations
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes
CREATE UNIQUE INDEX idx_user_profiles_user_id ON user_profiles(user_id);
```

### 3. user_sessions
JWT token management and session tracking.

```sql
CREATE TABLE user_sessions (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    session_token VARCHAR(500) NOT NULL,
    refresh_token VARCHAR(500),
    device_info VARCHAR(255),
    ip_address INET,
    user_agent TEXT,
    expires_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_activity TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE
);

-- Indexes
CREATE INDEX idx_user_sessions_user_id ON user_sessions(user_id);
CREATE INDEX idx_user_sessions_token ON user_sessions(session_token);
CREATE INDEX idx_user_sessions_expires ON user_sessions(expires_at);
```

---

## 🏠 Property Management

### 4. houses
Main property listings table.

```sql
CREATE TABLE houses (
    id BIGSERIAL PRIMARY KEY,
    uuid UUID UNIQUE NOT NULL DEFAULT gen_random_uuid(),
    title VARCHAR(255) NOT NULL,
    description TEXT,
    property_type VARCHAR(50) NOT NULL, -- VILLA, CONDO, TOWNHOUSE, APARTMENT
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE', -- AVAILABLE, PENDING, SOLD, DRAFT
    base_price DECIMAL(15, 2) NOT NULL,
    currency VARCHAR(3) DEFAULT 'USD',
    bedrooms INTEGER NOT NULL,
    bathrooms DECIMAL(3, 1) NOT NULL, -- Allow half bathrooms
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
    featured_until TIMESTAMP,
    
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
    created_by BIGINT REFERENCES users(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    published_at TIMESTAMP,
    deleted_at TIMESTAMP
);

-- Indexes
CREATE INDEX idx_houses_status ON houses(status);
CREATE INDEX idx_houses_property_type ON houses(property_type);
CREATE INDEX idx_houses_price ON houses(base_price);
CREATE INDEX idx_houses_location ON houses(city, state);
CREATE INDEX idx_houses_bedrooms ON houses(bedrooms);
CREATE INDEX idx_houses_created_at ON houses(created_at);
CREATE INDEX idx_houses_featured ON houses(featured, featured_until);
CREATE INDEX idx_houses_location_geo ON houses USING GIST(ll_to_earth(latitude, longitude));
```

### 5. house_images
Property image gallery.

```sql
CREATE TABLE house_images (
    id BIGSERIAL PRIMARY KEY,
    house_id BIGINT NOT NULL REFERENCES houses(id) ON DELETE CASCADE,
    image_url VARCHAR(500) NOT NULL,
    thumbnail_url VARCHAR(500),
    alt_text VARCHAR(255),
    caption TEXT,
    image_type VARCHAR(20) DEFAULT 'GENERAL', -- GENERAL, EXTERIOR, INTERIOR, FLOOR_PLAN
    room_type VARCHAR(50), -- LIVING_ROOM, BEDROOM, KITCHEN, etc.
    sort_order INTEGER DEFAULT 0,
    is_primary BOOLEAN DEFAULT FALSE,
    width INTEGER,
    height INTEGER,
    file_size INTEGER, -- in bytes
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes
CREATE INDEX idx_house_images_house_id ON house_images(house_id);
CREATE INDEX idx_house_images_primary ON house_images(house_id, is_primary);
CREATE INDEX idx_house_images_sort ON house_images(house_id, sort_order);
```

### 6. house_features
Available features/amenities for properties.

```sql
CREATE TABLE house_features (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL, -- INTERIOR, EXTERIOR, APPLIANCES, UTILITIES
    description TEXT,
    icon VARCHAR(50), -- Font icon class or emoji
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Sample features
INSERT INTO house_features (name, category, icon) VALUES
('Swimming Pool', 'EXTERIOR', '🏊'),
('Garage', 'EXTERIOR', '🚗'),
('Garden', 'EXTERIOR', '🌿'),
('Fireplace', 'INTERIOR', '🔥'),
('Hardwood Floors', 'INTERIOR', '🪵'),
('Smart Home System', 'UTILITIES', '🤖'),
('Solar Panels', 'UTILITIES', '☀️'),
('Security System', 'UTILITIES', '🔒');
```

### 7. house_feature_mapping
Many-to-many relationship between houses and features.

```sql
CREATE TABLE house_feature_mapping (
    house_id BIGINT NOT NULL REFERENCES houses(id) ON DELETE CASCADE,
    feature_id BIGINT NOT NULL REFERENCES house_features(id) ON DELETE CASCADE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (house_id, feature_id)
);

-- Indexes
CREATE INDEX idx_house_features_house ON house_feature_mapping(house_id);
CREATE INDEX idx_house_features_feature ON house_feature_mapping(feature_id);
```

---

## 🎨 Customization System

### 8. customization_categories
Categories for customization options.

```sql
CREATE TABLE customization_categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    icon VARCHAR(50),
    sort_order INTEGER DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Sample categories
INSERT INTO customization_categories (name, description, icon, sort_order) VALUES
('Rooms', 'Add additional rooms to your home', '🏠', 1),
('Bathrooms', 'Upgrade and add bathroom facilities', '🚿', 2),
('Outdoor', 'Enhance your outdoor living space', '🌿', 3),
('Smart Features', 'Add smart home technology', '🤖', 4),
('Interior', 'Interior design and finishes', '🎨', 5);
```

### 9. customization_options
Available customization options for houses.

```sql
CREATE TABLE customization_options (
    id BIGSERIAL PRIMARY KEY,
    house_id BIGINT NOT NULL REFERENCES houses(id) ON DELETE CASCADE,
    category_id BIGINT NOT NULL REFERENCES customization_categories(id),
    name VARCHAR(100) NOT NULL,
    description TEXT,
    base_price DECIMAL(15, 2) NOT NULL,
    currency VARCHAR(3) DEFAULT 'USD',
    max_quantity INTEGER DEFAULT 1,
    estimated_build_time INTEGER, -- in days
    
    -- 3D Model integration
    model_component_id VARCHAR(100), -- Reference to 3D model component
    preview_image_url VARCHAR(500),
    
    -- Requirements & Dependencies
    requires_options INTEGER[], -- Array of option IDs that must be selected first
    conflicts_with INTEGER[], -- Array of option IDs that cannot be selected together
    
    is_active BOOLEAN DEFAULT TRUE,
    sort_order INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes
CREATE INDEX idx_customization_house ON customization_options(house_id);
CREATE INDEX idx_customization_category ON customization_options(category_id);
CREATE INDEX idx_customization_active ON customization_options(is_active);
```

---

## 💰 Payment & Finance

### 10. purchases
Main purchase/transaction records.

```sql
CREATE TABLE purchases (
    id BIGSERIAL PRIMARY KEY,
    uuid UUID UNIQUE NOT NULL DEFAULT gen_random_uuid(),
    customer_id BIGINT NOT NULL REFERENCES users(id),
    house_id BIGINT NOT NULL REFERENCES houses(id),
    
    -- Pricing
    base_price DECIMAL(15, 2) NOT NULL,
    customization_total DECIMAL(15, 2) DEFAULT 0,
    subtotal DECIMAL(15, 2) NOT NULL,
    tax_amount DECIMAL(15, 2) DEFAULT 0,
    fees_amount DECIMAL(15, 2) DEFAULT 0,
    total_amount DECIMAL(15, 2) NOT NULL,
    currency VARCHAR(3) DEFAULT 'USD',
    
    -- Payment Method
    payment_type VARCHAR(20) NOT NULL, -- FULL, INSTALLMENT
    payment_status VARCHAR(20) NOT NULL DEFAULT 'PENDING', -- PENDING, PAID, PARTIAL, FAILED, REFUNDED
    
    -- Contract & Legal
    contract_signed BOOLEAN DEFAULT FALSE,
    contract_signed_at TIMESTAMP,
    contract_document_url VARCHAR(500),
    
    -- Timeline
    expected_completion DATE,
    actual_completion DATE,
    
    -- Status
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING', -- PENDING, APPROVED, IN_PROGRESS, COMPLETED, CANCELLED
    status_notes TEXT,
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT check_payment_type CHECK (payment_type IN ('FULL', 'INSTALLMENT')),
    CONSTRAINT check_payment_status CHECK (payment_status IN ('PENDING', 'PAID', 'PARTIAL', 'FAILED', 'REFUNDED')),
    CONSTRAINT check_status CHECK (status IN ('PENDING', 'APPROVED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED'))
);

-- Indexes
CREATE INDEX idx_purchases_customer ON purchases(customer_id);
CREATE INDEX idx_purchases_house ON purchases(house_id);
CREATE INDEX idx_purchases_status ON purchases(status);
CREATE INDEX idx_purchases_payment_status ON purchases(payment_status);
CREATE INDEX idx_purchases_created_at ON purchases(created_at);
```

### 11. purchase_customizations
Tracks which customizations were selected for each purchase.

```sql
CREATE TABLE purchase_customizations (
    id BIGSERIAL PRIMARY KEY,
    purchase_id BIGINT NOT NULL REFERENCES purchases(id) ON DELETE CASCADE,
    customization_option_id BIGINT NOT NULL REFERENCES customization_options(id),
    quantity INTEGER NOT NULL DEFAULT 1,
    unit_price DECIMAL(15, 2) NOT NULL,
    total_price DECIMAL(15, 2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes
CREATE INDEX idx_purchase_customizations_purchase ON purchase_customizations(purchase_id);
```

### 12. installment_plans
Manages installment payment plans (50% down + 2% monthly).

```sql
CREATE TABLE installment_plans (
    id BIGSERIAL PRIMARY KEY,
    purchase_id BIGINT NOT NULL REFERENCES purchases(id) ON DELETE CASCADE,
    
    -- Plan Details
    down_payment_amount DECIMAL(15, 2) NOT NULL,
    remaining_balance DECIMAL(15, 2) NOT NULL,
    monthly_payment_amount DECIMAL(15, 2) NOT NULL,
    monthly_payment_percentage DECIMAL(5, 3) DEFAULT 2.000, -- 2%
    
    -- Schedule
    total_months INTEGER NOT NULL,
    payments_made INTEGER DEFAULT 0,
    next_payment_due DATE,
    
    -- Status
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE', -- ACTIVE, COMPLETED, CANCELLED, DEFAULTED
    auto_pay BOOLEAN DEFAULT FALSE,
    
    -- Expiration (customers can't edit after expiration)
    plan_expires_at TIMESTAMP,
    customization_locked BOOLEAN DEFAULT FALSE,
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    UNIQUE(purchase_id)
);

-- Indexes
CREATE INDEX idx_installment_plans_status ON installment_plans(status);
CREATE INDEX idx_installment_plans_due_date ON installment_plans(next_payment_due);
```

### 13. installment_payments
Individual installment payments within a plan.

```sql
CREATE TABLE installment_payments (
    id BIGSERIAL PRIMARY KEY,
    installment_plan_id BIGINT NOT NULL REFERENCES installment_plans(id) ON DELETE CASCADE,
    
    -- Payment Details
    payment_number INTEGER NOT NULL, -- 1, 2, 3, etc.
    amount DECIMAL(15, 2) NOT NULL,
    due_date DATE NOT NULL,
    paid_date TIMESTAMP,
    
    -- Payment Method
    payment_method VARCHAR(50), -- CREDIT_CARD, BANK_TRANSFER, CHECK
    payment_reference VARCHAR(100), -- Transaction ID from payment processor
    
    -- Status
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING', -- PENDING, PAID, LATE, FAILED
    late_fee DECIMAL(10, 2) DEFAULT 0,
    
    -- Notes
    payment_notes TEXT,
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes
CREATE INDEX idx_installment_payments_plan ON installment_payments(installment_plan_id);
CREATE INDEX idx_installment_payments_status ON installment_payments(status);
CREATE INDEX idx_installment_payments_due_date ON installment_payments(due_date);
```

### 14. payment_transactions
All payment transactions (full payments, down payments, installments).

```sql
CREATE TABLE payment_transactions (
    id BIGSERIAL PRIMARY KEY,
    uuid UUID UNIQUE NOT NULL DEFAULT gen_random_uuid(),
    
    -- Related entities
    purchase_id BIGINT REFERENCES purchases(id),
    installment_payment_id BIGINT REFERENCES installment_payments(id),
    user_id BIGINT NOT NULL REFERENCES users(id),
    
    -- Transaction Details
    amount DECIMAL(15, 2) NOT NULL,
    currency VARCHAR(3) DEFAULT 'USD',
    transaction_type VARCHAR(20) NOT NULL, -- PURCHASE, INSTALLMENT, REFUND
    
    -- Payment Processing
    payment_method VARCHAR(50) NOT NULL, -- CREDIT_CARD, DEBIT_CARD, BANK_TRANSFER
    payment_processor VARCHAR(50), -- STRIPE, PAYPAL, etc.
    processor_transaction_id VARCHAR(255),
    processor_fee DECIMAL(10, 2) DEFAULT 0,
    
    -- Status
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING', -- PENDING, COMPLETED, FAILED, CANCELLED, REFUNDED
    failure_reason TEXT,
    
    -- Metadata
    billing_address_line1 VARCHAR(255),
    billing_address_line2 VARCHAR(255),
    billing_city VARCHAR(100),
    billing_state VARCHAR(100),
    billing_postal_code VARCHAR(20),
    billing_country VARCHAR(100),
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes
CREATE INDEX idx_payment_transactions_purchase ON payment_transactions(purchase_id);
CREATE INDEX idx_payment_transactions_user ON payment_transactions(user_id);
CREATE INDEX idx_payment_transactions_status ON payment_transactions(status);
CREATE INDEX idx_payment_transactions_created_at ON payment_transactions(created_at);
```

---

## 💬 Communication

### 15. messages
Customer inquiries and admin responses.

```sql
CREATE TABLE messages (
    id BIGSERIAL PRIMARY KEY,
    uuid UUID UNIQUE NOT NULL DEFAULT gen_random_uuid(),
    
    -- Participants
    sender_id BIGINT NOT NULL REFERENCES users(id),
    recipient_id BIGINT REFERENCES users(id), -- NULL for general inquiries
    house_id BIGINT REFERENCES houses(id), -- Property-specific inquiries
    
    -- Message Details
    subject VARCHAR(255),
    message TEXT NOT NULL,
    message_type VARCHAR(20) DEFAULT 'INQUIRY', -- INQUIRY, RESPONSE, NOTIFICATION
    priority VARCHAR(10) DEFAULT 'NORMAL', -- LOW, NORMAL, HIGH, URGENT
    
    -- Status
    status VARCHAR(20) DEFAULT 'UNREAD', -- UNREAD, READ, REPLIED, CLOSED
    is_internal BOOLEAN DEFAULT FALSE, -- Internal admin notes
    
    -- Threading
    parent_message_id BIGINT REFERENCES messages(id),
    thread_id BIGINT, -- Groups related messages
    
    -- Metadata
    attachments TEXT[], -- Array of file URLs
    tags TEXT[], -- Array of tags for categorization
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    read_at TIMESTAMP,
    replied_at TIMESTAMP
);

-- Indexes
CREATE INDEX idx_messages_sender ON messages(sender_id);
CREATE INDEX idx_messages_recipient ON messages(recipient_id);
CREATE INDEX idx_messages_house ON messages(house_id);
CREATE INDEX idx_messages_status ON messages(status);
CREATE INDEX idx_messages_created_at ON messages(created_at);
CREATE INDEX idx_messages_thread ON messages(thread_id);
```

### 16. notifications
System notifications for users.

```sql
CREATE TABLE notifications (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    
    -- Notification Details
    title VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    notification_type VARCHAR(50) NOT NULL, -- PAYMENT_DUE, PAYMENT_RECEIVED, MESSAGE_RECEIVED, etc.
    
    -- Related Entity
    related_entity_type VARCHAR(50), -- HOUSE, PURCHASE, MESSAGE, etc.
    related_entity_id BIGINT,
    
    -- Status
    is_read BOOLEAN DEFAULT FALSE,
    is_emailed BOOLEAN DEFAULT FALSE,
    is_push_sent BOOLEAN DEFAULT FALSE,
    
    -- Actions
    action_url VARCHAR(500), -- URL to navigate when clicked
    action_text VARCHAR(100), -- Button text
    
    -- Scheduling
    scheduled_for TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP,
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    read_at TIMESTAMP
);

-- Indexes
CREATE INDEX idx_notifications_user ON notifications(user_id);
CREATE INDEX idx_notifications_type ON notifications(notification_type);
CREATE INDEX idx_notifications_unread ON notifications(user_id, is_read);
CREATE INDEX idx_notifications_scheduled ON notifications(scheduled_for);
```

---

## ⚙️ System Management

### 17. system_settings
Application-wide configuration settings.

```sql
CREATE TABLE system_settings (
    id BIGSERIAL PRIMARY KEY,
    setting_key VARCHAR(100) UNIQUE NOT NULL,
    setting_value TEXT,
    setting_type VARCHAR(20) DEFAULT 'STRING', -- STRING, NUMBER, BOOLEAN, JSON
    category VARCHAR(50) DEFAULT 'GENERAL',
    description TEXT,
    is_public BOOLEAN DEFAULT FALSE, -- Can be accessed by frontend
    updated_by BIGINT REFERENCES users(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Sample settings
INSERT INTO system_settings (setting_key, setting_value, setting_type, category, description, is_public) VALUES
('monthly_payment_percentage', '2.0', 'NUMBER', 'PAYMENT', 'Default monthly payment percentage for installment plans', TRUE),
('down_payment_percentage', '50.0', 'NUMBER', 'PAYMENT', 'Required down payment percentage', TRUE),
('max_installment_months', '24', 'NUMBER', 'PAYMENT', 'Maximum number of months for installment plans', FALSE),
('featured_house_duration_days', '30', 'NUMBER', 'MARKETING', 'Default duration for featured house listings', FALSE),
('site_maintenance_mode', 'false', 'BOOLEAN', 'SYSTEM', 'Enable maintenance mode', TRUE),
('contact_email', 'support@futurehome.com', 'STRING', 'CONTACT', 'Main contact email', TRUE);
```

### 18. activity_logs
Audit trail for important system events.

```sql
CREATE TABLE activity_logs (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id),
    
    -- Activity Details
    activity_type VARCHAR(50) NOT NULL, -- LOGIN, LOGOUT, PURCHASE, PAYMENT, etc.
    activity_description TEXT,
    
    -- Related Entity
    entity_type VARCHAR(50), -- USER, HOUSE, PURCHASE, etc.
    entity_id BIGINT,
    
    -- Request Details
    ip_address INET,
    user_agent TEXT,
    request_method VARCHAR(10),
    request_url VARCHAR(500),
    
    -- Response
    response_status INTEGER,
    
    -- Metadata
    metadata JSONB, -- Additional contextual data
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes
CREATE INDEX idx_activity_logs_user ON activity_logs(user_id);
CREATE INDEX idx_activity_logs_type ON activity_logs(activity_type);
CREATE INDEX idx_activity_logs_created_at ON activity_logs(created_at);
CREATE INDEX idx_activity_logs_entity ON activity_logs(entity_type, entity_id);
```

### 19. file_uploads
Tracks all file uploads (images, documents, 3D models).

```sql
CREATE TABLE file_uploads (
    id BIGSERIAL PRIMARY KEY,
    uuid UUID UNIQUE NOT NULL DEFAULT gen_random_uuid(),
    
    -- File Details
    original_filename VARCHAR(255) NOT NULL,
    stored_filename VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_url VARCHAR(500) NOT NULL,
    file_type VARCHAR(100) NOT NULL, -- image/jpeg, application/pdf, etc.
    file_size BIGINT NOT NULL, -- in bytes
    
    -- Processing
    is_processed BOOLEAN DEFAULT FALSE,
    processing_status VARCHAR(20) DEFAULT 'PENDING', -- PENDING, PROCESSING, COMPLETED, FAILED
    
    -- Metadata
    width INTEGER, -- for images
    height INTEGER, -- for images
    duration INTEGER, -- for videos
    
    -- Relationships
    uploaded_by BIGINT NOT NULL REFERENCES users(id),
    entity_type VARCHAR(50), -- HOUSE, USER, MESSAGE
    entity_id BIGINT,
    
    -- Lifecycle
    is_temporary BOOLEAN DEFAULT FALSE,
    expires_at TIMESTAMP,
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes
CREATE INDEX idx_file_uploads_uuid ON file_uploads(uuid);
CREATE INDEX idx_file_uploads_entity ON file_uploads(entity_type, entity_id);
CREATE INDEX idx_file_uploads_user ON file_uploads(uploaded_by);
CREATE INDEX idx_file_uploads_temporary ON file_uploads(is_temporary, expires_at);
```

---

## 📊 Indexes & Performance

### Additional Performance Indexes

```sql
-- Composite indexes for common queries
CREATE INDEX idx_houses_search ON houses(status, property_type, bedrooms, base_price);
CREATE INDEX idx_houses_location_price ON houses(city, state, base_price);
CREATE INDEX idx_purchases_customer_status ON purchases(customer_id, status);
CREATE INDEX idx_installment_payments_due_status ON installment_payments(due_date, status);

-- Full-text search indexes
CREATE INDEX idx_houses_search_text ON houses USING GIN(to_tsvector('english', title || ' ' || description));
CREATE INDEX idx_houses_address_search ON houses USING GIN(to_tsvector('english', address_line1 || ' ' || city || ' ' || state));

-- Partial indexes for common filters
CREATE INDEX idx_houses_available ON houses(id) WHERE status = 'AVAILABLE';
CREATE INDEX idx_houses_featured_active ON houses(id) WHERE featured = TRUE AND featured_until > NOW();
CREATE INDEX idx_messages_unread ON messages(recipient_id, created_at) WHERE status = 'UNREAD';
```

### Database Functions

```sql
-- Function to calculate remaining installment balance
CREATE OR REPLACE FUNCTION calculate_remaining_balance(plan_id BIGINT)
RETURNS DECIMAL(15, 2) AS $$
DECLARE
    remaining_balance DECIMAL(15, 2);
BEGIN
    SELECT 
        ip.remaining_balance - COALESCE(SUM(ipt.amount), 0)
    INTO remaining_balance
    FROM installment_plans ip
    LEFT JOIN installment_payments ipt ON ip.id = ipt.installment_plan_id 
        AND ipt.status = 'PAID'
    WHERE ip.id = plan_id
    GROUP BY ip.id, ip.remaining_balance;
    
    RETURN COALESCE(remaining_balance, 0);
END;
$$ LANGUAGE plpgsql;

-- Function to generate next payment due date
CREATE OR REPLACE FUNCTION calculate_next_payment_due(plan_id BIGINT)
RETURNS DATE AS $$
DECLARE
    next_due DATE;
    payments_made INTEGER;
BEGIN
    SELECT p.payments_made INTO payments_made
    FROM installment_plans p 
    WHERE p.id = plan_id;
    
    SELECT DATE(p.created_at + INTERVAL '1 month' * (payments_made + 1))
    INTO next_due
    FROM installment_plans p
    WHERE p.id = plan_id;
    
    RETURN next_due;
END;
$$ LANGUAGE plpgsql;
```

---

## 🎯 Sample Data & Seeds

### Sample Users
```sql
-- Admin user
INSERT INTO users (email, password_hash, first_name, last_name, role, status, email_verified) VALUES
('admin@futurehome.com', '$2a$10$...', 'Admin', 'User', 'ADMIN', 'ACTIVE', TRUE);

-- Customer users
INSERT INTO users (email, password_hash, first_name, last_name, role, status, email_verified) VALUES
('john.smith@email.com', '$2a$10$...', 'John', 'Smith', 'CUSTOMER', 'ACTIVE', TRUE),
('sarah.johnson@email.com', '$2a$10$...', 'Sarah', 'Johnson', 'CUSTOMER', 'ACTIVE', TRUE);
```

### Sample Houses
```sql
INSERT INTO houses (title, description, property_type, base_price, bedrooms, bathrooms, square_feet, address_line1, city, state, country, postal_code, latitude, longitude, slug) VALUES
('Modern Prairie Villa', 'Beautiful modern villa with smart home features and stunning views.', 'VILLA', 250000.00, 3, 2.5, 1500, '123 Oak Street', 'Austin', 'Texas', 'USA', '73301', 30.2672, -97.7431, 'modern-prairie-villa-austin'),
('Downtown Luxury Condo', 'Luxury condo in the heart of downtown with premium amenities.', 'CONDO', 180000.00, 2, 2.0, 1200, '456 Main Avenue', 'Dallas', 'Texas', 'USA', '75201', 32.7767, -96.7970, 'downtown-luxury-condo-dallas');
```

### Sample Customization Options
```sql
INSERT INTO customization_options (house_id, category_id, name, description, base_price) VALUES
(1, 1, 'Home Office', 'Professional home office with built-in desk and storage', 15000.00),
(1, 1, 'Guest Bedroom', 'Additional bedroom with private bathroom access', 25000.00),
(1, 2, 'Luxury Master Bath', 'Spa-quality master bathroom with jacuzzi and dual vanities', 18000.00),
(1, 3, 'Swimming Pool', 'In-ground swimming pool with patio area', 35000.00),
(1, 4, 'Smart Security System', 'Complete home security with cameras and smart locks', 8000.00);
```

---

## 🔧 Database Maintenance

### Automated Tasks
1. **Daily**: Clean up temporary files older than 24 hours
2. **Weekly**: Archive old activity logs (older than 6 months)
3. **Monthly**: Generate payment due notifications
4. **Quarterly**: Update search indexes and analyze query performance

### Backup Strategy
1. **Full Backup**: Daily at 2 AM
2. **Incremental Backup**: Every 4 hours
3. **Point-in-Time Recovery**: Enabled with 30-day retention
4. **Cross-Region Replication**: For disaster recovery

### Monitoring Queries
```sql
-- Monitor payment due notifications
SELECT 
    COUNT(*) as payments_due_soon,
    AVG(amount) as avg_amount
FROM installment_payments 
WHERE status = 'PENDING' 
  AND due_date BETWEEN CURRENT_DATE AND CURRENT_DATE + INTERVAL '7 days';

-- Monitor system health
SELECT 
    'houses' as table_name, COUNT(*) as total_records,
    COUNT(*) FILTER (WHERE status = 'AVAILABLE') as available_count
FROM houses
UNION ALL
SELECT 
    'users' as table_name, COUNT(*) as total_records,
    COUNT(*) FILTER (WHERE status = 'ACTIVE') as active_count
FROM users;
```

This comprehensive database schema supports all the Future Home platform features while maintaining scalability, performance, and data integrity. The design follows best practices for real estate applications and can handle the complex relationships between users, properties, customizations, and payment plans.
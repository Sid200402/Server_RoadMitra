-- Enable PostGIS for geospatial queries (ST_DWithin, ST_Distance, GIST indexes)
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS postgis;

-- 1. Authentication & Users
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    mobile_number VARCHAR(20) NOT NULL UNIQUE,
    full_name VARCHAR(150),
    email VARCHAR(150),
    password_hash VARCHAR(255),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    is_suspended BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE user_roles (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role VARCHAR(30) NOT NULL, -- SHIPPER, TRANSPORTER, DRIVER, SUPER_ADMIN
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    activated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (user_id, role)
);

CREATE TABLE otp_verifications (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    mobile_number VARCHAR(20) NOT NULL,
    otp_code VARCHAR(10) NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    verified_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE refresh_tokens (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token VARCHAR(500) NOT NULL UNIQUE,
    expires_at TIMESTAMPTZ NOT NULL,
    revoked BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 2. Business & Transporter Profiles
CREATE TABLE business_profiles (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    business_name VARCHAR(200) NOT NULL,
    gst_number VARCHAR(30),
    pan_number VARCHAR(20),
    address TEXT,
    state VARCHAR(100),
    district VARCHAR(100),
    city VARCHAR(100),
    verification_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    verification_remarks TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE transporter_profiles (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    company_name VARCHAR(200) NOT NULL,
    operating_state VARCHAR(100) NOT NULL,
    operating_district VARCHAR(100),
    operating_city VARCHAR(100) NOT NULL,
    operating_locality VARCHAR(150),
    operating_address TEXT,
    operating_lat DOUBLE PRECISION NOT NULL,
    operating_lng DOUBLE PRECISION NOT NULL,
    operating_point GEOGRAPHY(Point, 4326) NOT NULL,
    default_radius_km INTEGER NOT NULL DEFAULT 50,
    verification_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_transporter_operating_point ON transporter_profiles USING GIST (operating_point);

CREATE TABLE business_members (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    business_profile_id UUID NOT NULL REFERENCES business_profiles(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    member_role VARCHAR(50) NOT NULL DEFAULT 'STAFF',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (business_profile_id, user_id)
);

-- 3. Locations
CREATE TABLE states (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(100) NOT NULL UNIQUE,
    code VARCHAR(10)
);

CREATE TABLE districts (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    state_id UUID NOT NULL REFERENCES states(id) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL,
    UNIQUE (state_id, name)
);

CREATE TABLE cities (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    district_id UUID NOT NULL REFERENCES districts(id) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL,
    lat DOUBLE PRECISION,
    lng DOUBLE PRECISION,
    UNIQUE (district_id, name)
);

CREATE TABLE localities (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    city_id UUID NOT NULL REFERENCES cities(id) ON DELETE CASCADE,
    name VARCHAR(150) NOT NULL,
    lat DOUBLE PRECISION,
    lng DOUBLE PRECISION
);

-- 4. Loads / Consignments
CREATE TABLE loads (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    load_code VARCHAR(40) NOT NULL UNIQUE,
    shipper_id UUID NOT NULL REFERENCES users(id),
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN', -- OPEN, BOOKED, CANCELLED, EXPIRED

    -- Pickup
    pickup_state VARCHAR(100) NOT NULL,
    pickup_district VARCHAR(100) NOT NULL,
    pickup_city VARCHAR(100) NOT NULL,
    pickup_locality VARCHAR(150),
    pickup_address TEXT NOT NULL,
    pickup_lat DOUBLE PRECISION NOT NULL,
    pickup_lng DOUBLE PRECISION NOT NULL,
    pickup_point GEOGRAPHY(Point, 4326) NOT NULL,

    -- Drop
    drop_state VARCHAR(100) NOT NULL,
    drop_district VARCHAR(100) NOT NULL,
    drop_city VARCHAR(100) NOT NULL,
    drop_locality VARCHAR(150),
    drop_address TEXT NOT NULL,
    drop_lat DOUBLE PRECISION NOT NULL,
    drop_lng DOUBLE PRECISION NOT NULL,
    drop_point GEOGRAPHY(Point, 4326) NOT NULL,

    -- Consignment details
    goods_category VARCHAR(100) NOT NULL,
    goods_description TEXT NOT NULL,
    goods_weight NUMERIC(12, 2) NOT NULL,
    weight_unit VARCHAR(20) NOT NULL, -- KG, TON, QUINTAL
    vehicle_type VARCHAR(80) NOT NULL,
    number_of_vehicles INTEGER NOT NULL DEFAULT 1,
    pickup_date DATE NOT NULL,
    expected_freight NUMERIC(12, 2),
    loading_type VARCHAR(50),
    unloading_type VARCHAR(50),
    special_instructions TEXT,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_loads_pickup_point ON loads USING GIST (pickup_point);
CREATE INDEX idx_loads_status_pickup_date ON loads (status, pickup_date);
CREATE INDEX idx_loads_shipper_id ON loads (shipper_id);

-- 5. Contacts & Negotiations
CREATE TABLE load_contacts (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    load_id UUID NOT NULL REFERENCES loads(id) ON DELETE CASCADE,
    transporter_id UUID NOT NULL REFERENCES users(id),
    contacted_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE negotiations (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    load_id UUID NOT NULL REFERENCES loads(id) ON DELETE CASCADE,
    shipper_id UUID NOT NULL REFERENCES users(id),
    transporter_id UUID NOT NULL REFERENCES users(id),
    status VARCHAR(30) NOT NULL DEFAULT 'CONTACTED',
    shipper_confirmed BOOLEAN NOT NULL DEFAULT FALSE,
    transporter_confirmed BOOLEAN NOT NULL DEFAULT FALSE,
    active_proposal_id UUID,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (load_id, transporter_id)
);

CREATE TABLE negotiation_proposals (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    negotiation_id UUID NOT NULL REFERENCES negotiations(id) ON DELETE CASCADE,
    proposed_by UUID NOT NULL REFERENCES users(id),
    proposal_type VARCHAR(20) NOT NULL, -- PROPOSAL, COUNTER_PROPOSAL
    freight_amount NUMERIC(12, 2) NOT NULL,
    proposed_vehicle VARCHAR(100),
    pickup_date DATE NOT NULL,
    payment_terms VARCHAR(150),
    remarks TEXT,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING', -- PENDING, ACCEPTED, REJECTED, WITHDRAWN, EXPIRED
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 6. Bookings
CREATE TABLE bookings (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    booking_code VARCHAR(40) NOT NULL UNIQUE,
    load_id UUID NOT NULL UNIQUE REFERENCES loads(id), -- Guarantees 1 active booking per load
    shipper_id UUID NOT NULL REFERENCES users(id),
    transporter_id UUID NOT NULL REFERENCES users(id),
    negotiation_id UUID NOT NULL REFERENCES negotiations(id),
    agreed_freight NUMERIC(12, 2) NOT NULL,
    vehicle_id UUID,
    driver_id UUID,
    pickup_date DATE NOT NULL,
    payment_terms VARCHAR(150),
    status VARCHAR(30) NOT NULL DEFAULT 'BOOKED',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE booking_history (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    booking_id UUID NOT NULL REFERENCES bookings(id) ON DELETE CASCADE,
    previous_status VARCHAR(30),
    new_status VARCHAR(30) NOT NULL,
    changed_by UUID NOT NULL REFERENCES users(id),
    remarks TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 7. Fleet: Vehicles & Drivers
CREATE TABLE vehicle_types (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(80) NOT NULL UNIQUE,
    min_capacity_tons NUMERIC(8, 2),
    max_capacity_tons NUMERIC(8, 2)
);

CREATE TABLE vehicles (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    transporter_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    registration_number VARCHAR(30) NOT NULL UNIQUE,
    vehicle_type VARCHAR(80) NOT NULL,
    payload_capacity_tons NUMERIC(8, 2) NOT NULL,
    number_of_tyres INTEGER,
    vehicle_model VARCHAR(100),
    fuel_type VARCHAR(30),
    gps_device_id VARCHAR(100),
    status VARCHAR(30) NOT NULL DEFAULT 'AVAILABLE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE drivers (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    transporter_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    user_id UUID REFERENCES users(id),
    full_name VARCHAR(150) NOT NULL,
    mobile_number VARCHAR(20) NOT NULL,
    driving_licence_number VARCHAR(50) NOT NULL,
    licence_expiry DATE,
    address TEXT,
    verification_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    assigned_vehicle_id UUID REFERENCES vehicles(id),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 8. Trips & Proofs
CREATE TABLE trips (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    trip_code VARCHAR(40) NOT NULL UNIQUE,
    booking_id UUID NOT NULL UNIQUE REFERENCES bookings(id),
    vehicle_id UUID REFERENCES vehicles(id),
    driver_id UUID REFERENCES drivers(id),
    status VARCHAR(40) NOT NULL DEFAULT 'ASSIGNED',
    pickup_time TIMESTAMPTZ,
    journey_start_time TIMESTAMPTZ,
    arrival_time TIMESTAMPTZ,
    delivery_time TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE trip_events (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    trip_id UUID NOT NULL REFERENCES trips(id) ON DELETE CASCADE,
    status VARCHAR(40) NOT NULL,
    performed_by UUID NOT NULL REFERENCES users(id),
    performed_by_role VARCHAR(30) NOT NULL,
    lat DOUBLE PRECISION,
    lng DOUBLE PRECISION,
    remarks TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE trip_proofs (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    trip_id UUID NOT NULL REFERENCES trips(id) ON DELETE CASCADE,
    proof_stage VARCHAR(20) NOT NULL, -- PICKUP, DELIVERY
    document_type VARCHAR(50) NOT NULL, -- GOODS_PHOTO, LOADING_RECEIPT, SIGNED_POD
    file_url TEXT NOT NULL,
    uploaded_by UUID NOT NULL REFERENCES users(id),
    lat DOUBLE PRECISION,
    lng DOUBLE PRECISION,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 9. Notifications
CREATE TABLE notifications (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title VARCHAR(200) NOT NULL,
    message TEXT NOT NULL,
    event_type VARCHAR(50) NOT NULL,
    reference_id UUID,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 10. Subscriptions (Future Phase Ready - Not Hardcoded)
CREATE TABLE subscription_plans (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    price NUMERIC(12, 2) NOT NULL DEFAULT 0.00,
    duration_days INTEGER NOT NULL DEFAULT 30,
    features_json JSONB NOT NULL DEFAULT '{}'::jsonb,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE subscriptions (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    plan_id UUID NOT NULL REFERENCES subscription_plans(id),
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    starts_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    ends_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 11. Audit Logs & Settings
CREATE TABLE audit_logs (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    actor_id UUID REFERENCES users(id),
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(60) NOT NULL,
    entity_id UUID,
    details JSONB,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE system_settings (
    setting_key VARCHAR(100) PRIMARY KEY,
    setting_value TEXT NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

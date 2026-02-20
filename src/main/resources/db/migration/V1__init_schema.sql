-- V1: Complete initial schema for Hall Meal Management System

-- ==================== USERS & AUTH ====================

CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255),
    provider VARCHAR(50) NOT NULL,
    provider_id VARCHAR(255),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    is_email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    last_login_at TIMESTAMP WITH TIME ZONE,
    failed_login_attempts INT NOT NULL DEFAULT 0,
    account_locked_until TIMESTAMP WITH TIME ZONE,
    hall_id VARCHAR(50),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE IF NOT EXISTS user_roles (
    user_id UUID REFERENCES users(id) ON DELETE CASCADE,
    role VARCHAR(50) NOT NULL,
    PRIMARY KEY (user_id, role)
);

CREATE TABLE IF NOT EXISTS refresh_tokens (
    id UUID PRIMARY KEY,
    token VARCHAR(255) UNIQUE NOT NULL,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    expiry_date TIMESTAMP WITH TIME ZONE NOT NULL,
    revoked BOOLEAN NOT NULL DEFAULT FALSE
);

-- ==================== PROFILES ====================

CREATE TABLE IF NOT EXISTS student_profiles (
    user_id UUID PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    bio TEXT,
    birth_date DATE,
    gender VARCHAR(10),
    phone_number VARCHAR(20),
    roll_number VARCHAR(50),
    department VARCHAR(100),
    session VARCHAR(50),
    room_number VARCHAR(20),
    balance DECIMAL(19,2) NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS staff_profiles (
    user_id UUID PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    gender VARCHAR(10),
    phone_number VARCHAR(20),
    employee_id VARCHAR(50) UNIQUE,
    designation VARCHAR(100),
    duty_shift VARCHAR(20),
    joining_date DATE,
    remarks TEXT
);

-- ==================== HALLS ====================

CREATE TABLE IF NOT EXISTS halls (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    unique_username VARCHAR(255) NOT NULL UNIQUE,
    campus_name VARCHAR(255),
    description TEXT,
    authority_id UUID NOT NULL REFERENCES users(id),
    address VARCHAR(500),
    contact_email VARCHAR(255),
    contact_phone VARCHAR(50),
    max_capacity INT NOT NULL DEFAULT 100,
    current_students INT NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

-- ==================== HALL MEMBERSHIPS ====================

CREATE TABLE IF NOT EXISTS hall_memberships (
    id UUID PRIMARY KEY,
    hall_id UUID NOT NULL REFERENCES halls(id) ON DELETE CASCADE,
    student_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    joined_at TIMESTAMP WITH TIME ZONE,
    is_manager BOOLEAN NOT NULL DEFAULT FALSE,
    manager_from TIMESTAMP WITH TIME ZONE,
    manager_until TIMESTAMP WITH TIME ZONE
);

-- ==================== MEAL PREFERENCES ====================

CREATE TABLE IF NOT EXISTS meal_preferences (
    id UUID PRIMARY KEY,
    student_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    date DATE NOT NULL,
    meal_status VARCHAR(20) NOT NULL DEFAULT 'OFF',
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    guest_count INT NOT NULL DEFAULT 0
);

-- ==================== BAZAR EXPENSES ====================

CREATE TABLE IF NOT EXISTS bazar_expenses (
    id UUID PRIMARY KEY,
    hall_id UUID NOT NULL REFERENCES halls(id) ON DELETE CASCADE,
    date DATE NOT NULL,
    item_name VARCHAR(255) NOT NULL,
    cost DECIMAL(19,2) NOT NULL,
    details TEXT,
    quantity DECIMAL(19,4),
    unit VARCHAR(50),
    added_by UUID REFERENCES users(id)
);

-- ==================== DINING LOCKS ====================

CREATE TABLE IF NOT EXISTS dining_locks (
    id UUID PRIMARY KEY,
    hall_id UUID NOT NULL REFERENCES halls(id) ON DELETE CASCADE,
    lock_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL,
    locked_by UUID REFERENCES users(id),
    reason VARCHAR(500),
    locked_at TIMESTAMP WITH TIME ZONE NOT NULL,
    unlocked_at TIMESTAMP WITH TIME ZONE
);

-- ==================== MEAL ATTENDANCES (QR) ====================

CREATE TABLE IF NOT EXISTS meal_attendances (
    id UUID PRIMARY KEY,
    student_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    attendance_date DATE NOT NULL,
    marked_at TIMESTAMP WITH TIME ZONE NOT NULL,
    marked_by UUID REFERENCES users(id),
    UNIQUE(student_id, attendance_date)
);

-- ==================== PAYMENT REQUESTS ====================

CREATE TABLE IF NOT EXISTS payment_requests (
    id UUID PRIMARY KEY,
    from_student_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    to_manager_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    hall_id UUID NOT NULL REFERENCES halls(id) ON DELETE CASCADE,
    amount DECIMAL(19,2) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    request_date TIMESTAMP WITH TIME ZONE NOT NULL,
    response_date TIMESTAMP WITH TIME ZONE,
    note TEXT
);

-- ==================== NOTICES ====================

CREATE TABLE IF NOT EXISTS notices (
    id UUID PRIMARY KEY,
    hall_id UUID NOT NULL REFERENCES halls(id) ON DELETE CASCADE,
    title VARCHAR(500) NOT NULL,
    body TEXT,
    author_id UUID NOT NULL REFERENCES users(id),
    is_pinned BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

-- ==================== SERVICE REQUESTS (Electrician/Plumber) ====================

CREATE TABLE IF NOT EXISTS service_requests (
    id UUID PRIMARY KEY,
    student_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    hall_id UUID NOT NULL REFERENCES halls(id) ON DELETE CASCADE,
    type VARCHAR(50) NOT NULL,
    description TEXT NOT NULL,
    room_number VARCHAR(20),
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    requested_at TIMESTAMP WITH TIME ZONE NOT NULL,
    responded_at TIMESTAMP WITH TIME ZONE,
    assigned_to UUID REFERENCES users(id),
    resolution_note TEXT
);

-- ==================== MEAL MANAGER ASSIGNMENTS ====================

CREATE TABLE IF NOT EXISTS meal_manager_assignments (
    id UUID PRIMARY KEY,
    student_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    hall_id UUID NOT NULL REFERENCES halls(id) ON DELETE CASCADE,
    assigned_at TIMESTAMP WITH TIME ZONE NOT NULL,
    assigned_by UUID NOT NULL REFERENCES users(id)
);

-- ==================== MEAL MANAGER TERMS ====================

CREATE TABLE IF NOT EXISTS meal_manager_terms (
    id UUID PRIMARY KEY,
    student_id UUID REFERENCES users(id),
    start_date TIMESTAMP WITH TIME ZONE NOT NULL,
    end_date TIMESTAMP WITH TIME ZONE NOT NULL,
    appointed_by UUID REFERENCES users(id),
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

-- ==================== COMPLAINTS ====================

CREATE TABLE IF NOT EXISTS complaints (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    hall_id UUID NOT NULL REFERENCES halls(id) ON DELETE CASCADE,
    category VARCHAR(50) NOT NULL,
    subject VARCHAR(500) NOT NULL,
    description TEXT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    response TEXT,
    responded_by UUID REFERENCES users(id),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    resolved_at TIMESTAMP WITH TIME ZONE
);

-- ==================== INVENTORY ====================

CREATE TABLE IF NOT EXISTS inventory_items (
    id UUID PRIMARY KEY,
    hall_id UUID NOT NULL REFERENCES halls(id) ON DELETE CASCADE,
    item_name VARCHAR(255) NOT NULL,
    quantity DECIMAL(19,4) NOT NULL DEFAULT 0,
    unit VARCHAR(50) NOT NULL DEFAULT 'piece',
    minimum_threshold DECIMAL(19,4) NOT NULL DEFAULT 0,
    last_updated TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_inventory_hall_item ON inventory_items(hall_id, item_name);

-- ==================== FINE TRANSACTIONS ====================

CREATE TABLE IF NOT EXISTS fine_transactions (
    id UUID PRIMARY KEY,
    student_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    fine_type VARCHAR(50) NOT NULL,
    amount DECIMAL(19,2) NOT NULL,
    reason TEXT,
    is_refund BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    applied_by UUID REFERENCES users(id)
);

-- ==================== VOTING ====================

CREATE TABLE IF NOT EXISTS polls (
    id UUID PRIMARY KEY,
    hall_id UUID NOT NULL REFERENCES halls(id) ON DELETE CASCADE,
    title VARCHAR(500) NOT NULL,
    description TEXT,
    created_by UUID NOT NULL REFERENCES users(id),
    deadline TIMESTAMP WITH TIME ZONE NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE IF NOT EXISTS poll_options (
    id UUID PRIMARY KEY,
    poll_id UUID NOT NULL REFERENCES polls(id) ON DELETE CASCADE,
    option_text VARCHAR(500) NOT NULL,
    vote_count INT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS votes (
    id UUID PRIMARY KEY,
    poll_id UUID NOT NULL REFERENCES polls(id) ON DELETE CASCADE,
    voter_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    option_id UUID NOT NULL REFERENCES poll_options(id) ON DELETE CASCADE,
    voted_at TIMESTAMP WITH TIME ZONE NOT NULL,
    UNIQUE(poll_id, voter_id)
);
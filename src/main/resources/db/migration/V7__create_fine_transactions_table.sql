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

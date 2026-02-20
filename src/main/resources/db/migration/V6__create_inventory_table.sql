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

-- Optional quantity/unit on bazar_expenses for inventory update
ALTER TABLE bazar_expenses ADD COLUMN IF NOT EXISTS quantity DECIMAL(19,4);
ALTER TABLE bazar_expenses ADD COLUMN IF NOT EXISTS unit VARCHAR(50);

CREATE TABLE suppliers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    supplier_code VARCHAR(50) NOT NULL UNIQUE,
    company_name VARCHAR(150) NOT NULL,
    contact_person VARCHAR(100),
    email VARCHAR(150),
    phone VARCHAR(30),
    address TEXT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_suppliers_company_name ON suppliers (company_name);
CREATE INDEX idx_suppliers_active ON suppliers (active);

CREATE TABLE products (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    sku VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    category VARCHAR(100) NOT NULL,
    unit VARCHAR(30) NOT NULL,
    current_stock NUMERIC(15,3) NOT NULL DEFAULT 0 CHECK (current_stock >= 0),
    reorder_point NUMERIC(15,3) NOT NULL DEFAULT 0 CHECK (reorder_point >= 0),
    unit_price NUMERIC(15,2) NOT NULL CHECK (unit_price > 0),
    supplier_id UUID NOT NULL REFERENCES suppliers(id) ON DELETE RESTRICT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_products_category ON products (category);
CREATE INDEX idx_products_supplier_id ON products (supplier_id);
CREATE INDEX idx_products_active ON products (active);
CREATE INDEX idx_products_stock_reorder ON products (current_stock, reorder_point);

CREATE TABLE stock_movements (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    product_id UUID NOT NULL REFERENCES products(id) ON DELETE RESTRICT,
    movement_type VARCHAR(30) NOT NULL CHECK (movement_type IN ('STOCK_IN', 'STOCK_OUT', 'ADJUSTMENT_IN', 'ADJUSTMENT_OUT')),
    quantity NUMERIC(15,3) NOT NULL CHECK (quantity > 0),
    stock_before NUMERIC(15,3) NOT NULL CHECK (stock_before >= 0),
    stock_after NUMERIC(15,3) NOT NULL CHECK (stock_after >= 0),
    reference_number VARCHAR(100),
    notes TEXT,
    performed_by VARCHAR(100),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_stock_movements_product_created ON stock_movements (product_id, created_at DESC);
CREATE INDEX idx_stock_movements_type ON stock_movements (movement_type);
CREATE INDEX idx_stock_movements_ref ON stock_movements (reference_number);
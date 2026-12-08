CREATE TABLE suppliers (
    id  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(200) NOT NULL,
    email VARCHAR(255),
    phone  VARCHAR(30),
    address VARCHAR(500),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE SEQUENCE po_number_seq;

CREATE TABLE purchase_orders(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    po_number  VARCHAR(20) NOT NULL UNIQUE DEFAULT ('PO-' || lpad(nextval('po_number_seq')::text,6,'0')),
    supplier_id UUID NOT NULL REFERENCES suppliers(id),
    warehouse_id UUID NOT NULL REFERENCES warehouses(id),
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT' CHECK ( status IN ('DRAFT','ORDERED','RECEIVED','CANCELLED')),
    expected_date DATE,
    notes VARCHAR(500),
    ordered_at TIMESTAMPTZ,
    received_at  TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_po_supplier ON purchase_orders(supplier_id);
CREATE INDEX idx_po_status ON purchase_orders(status);

CREATE TABLE purchase_order_lines(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    purchase_order_id UUID NOT NULL REFERENCES purchase_orders(id) ON DELETE CASCADE ,
    product_id UUID NOT NULL REFERENCES products(id),
    quantity INTEGER NOT NULL CHECK ( quantity > 0 ),
    unit_cost NUMERIC(12,2) NOT NULL CHECK ( unit_cost >= 0 ),
    CONSTRAINT uq_po_line_product UNIQUE (purchase_order_id,product_id)
);

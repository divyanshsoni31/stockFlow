CREATE TABLE warehouses (
                            id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                            code        VARCHAR(50)  NOT NULL UNIQUE,
                            name        VARCHAR(150) NOT NULL,
                            address     VARCHAR(500),
                            active      BOOLEAN      NOT NULL DEFAULT TRUE,
                            created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
                            updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE products (
                          id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                          sku            VARCHAR(64)   NOT NULL UNIQUE,
                          name           VARCHAR(200)  NOT NULL,
                          description    TEXT,
                          unit_price     NUMERIC(12,2) NOT NULL CHECK (unit_price >= 0),
                          reorder_level  INTEGER       NOT NULL DEFAULT 0 CHECK (reorder_level >= 0),
                          active         BOOLEAN       NOT NULL DEFAULT TRUE,
                          created_at     TIMESTAMPTZ   NOT NULL DEFAULT now(),
                          updated_at     TIMESTAMPTZ   NOT NULL DEFAULT now()
);

CREATE TABLE inventory (
                           id                 UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                           warehouse_id       UUID    NOT NULL REFERENCES warehouses(id),
                           product_id         UUID    NOT NULL REFERENCES products(id),
                           quantity_on_hand   INTEGER NOT NULL DEFAULT 0 CHECK (quantity_on_hand >= 0),
                           quantity_reserved  INTEGER NOT NULL DEFAULT 0 CHECK (quantity_reserved >= 0),
                           version            BIGINT  NOT NULL DEFAULT 0,
                           created_at         TIMESTAMPTZ NOT NULL DEFAULT now(),
                           updated_at         TIMESTAMPTZ NOT NULL DEFAULT now(),
                           CONSTRAINT uq_inventory_warehouse_product UNIQUE (warehouse_id, product_id),
                           CONSTRAINT chk_reserved_le_on_hand CHECK (quantity_reserved <= quantity_on_hand)
);
CREATE INDEX idx_inventory_product ON inventory(product_id);

CREATE TABLE stock_movements (
                                 id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                 warehouse_id    UUID        NOT NULL REFERENCES warehouses(id),
                                 product_id      UUID        NOT NULL REFERENCES products(id),
                                 movement_type   VARCHAR(20) NOT NULL CHECK (movement_type IN
                                                                             ('OPENING','PURCHASE','SALE','ADJUSTMENT','TRANSFER_IN','TRANSFER_OUT','RETURN')),
                                 quantity_delta  INTEGER     NOT NULL CHECK (quantity_delta <> 0),
                                 reference_type  VARCHAR(50),
                                 reference_id    UUID,
                                 notes           VARCHAR(500),
                                 created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_movements_wh_product_time ON stock_movements(warehouse_id, product_id, created_at);
CREATE INDEX idx_movements_reference ON stock_movements(reference_type, reference_id);

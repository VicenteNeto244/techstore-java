-- Formas de pagamento básicas. Migrations já aplicadas (V1) nunca são editadas:
-- toda mudança no banco vira uma nova versão (V2, V3, ...).
INSERT INTO formas_pagamento (nome) VALUES
    ('Pix'),
    ('Cartão de crédito'),
    ('Cartão de débito'),
    ('Boleto');

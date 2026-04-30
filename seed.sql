-- =============================================================
--  EcoCLean — Seed Data  (fully idempotent, safe to re-run)
-- =============================================================

-- Junk catalogue
INSERT INTO junk (junk_id, junk_type, junk_category, unit_price)
SELECT gen_random_uuid(), 'PAPER',       'recyclable',     2.50  WHERE NOT EXISTS (SELECT 1 FROM junk WHERE junk_type = 'PAPER');
INSERT INTO junk (junk_id, junk_type, junk_category, unit_price)
SELECT gen_random_uuid(), 'CARDBOARD',   'recyclable',     3.00  WHERE NOT EXISTS (SELECT 1 FROM junk WHERE junk_type = 'CARDBOARD');
INSERT INTO junk (junk_id, junk_type, junk_category, unit_price)
SELECT gen_random_uuid(), 'METAL',       'recyclable',     5.00  WHERE NOT EXISTS (SELECT 1 FROM junk WHERE junk_type = 'METAL');
INSERT INTO junk (junk_id, junk_type, junk_category, unit_price)
SELECT gen_random_uuid(), 'GLASS',       'recyclable',     1.50  WHERE NOT EXISTS (SELECT 1 FROM junk WHERE junk_type = 'GLASS');
INSERT INTO junk (junk_id, junk_type, junk_category, unit_price)
SELECT gen_random_uuid(), 'CLOTHES',     'recyclable',     3.00  WHERE NOT EXISTS (SELECT 1 FROM junk WHERE junk_type = 'CLOTHES');
INSERT INTO junk (junk_id, junk_type, junk_category, unit_price)
SELECT gen_random_uuid(), 'WOOD',        'recyclable',     2.00  WHERE NOT EXISTS (SELECT 1 FROM junk WHERE junk_type = 'WOOD');
INSERT INTO junk (junk_id, junk_type, junk_category, unit_price)
SELECT gen_random_uuid(), 'COPPER',      'recyclable',    45.00  WHERE NOT EXISTS (SELECT 1 FROM junk WHERE junk_type = 'COPPER');
INSERT INTO junk (junk_id, junk_type, junk_category, unit_price)
SELECT gen_random_uuid(), 'PLASTIC',     'non-recyclable', 2.00  WHERE NOT EXISTS (SELECT 1 FROM junk WHERE junk_type = 'PLASTIC');
INSERT INTO junk (junk_id, junk_type, junk_category, unit_price)
SELECT gen_random_uuid(), 'ELECTRONICS', 'non-recyclable',10.00  WHERE NOT EXISTS (SELECT 1 FROM junk WHERE junk_type = 'ELECTRONICS');
INSERT INTO junk (junk_id, junk_type, junk_category, unit_price)
SELECT gen_random_uuid(), 'RUBBER',      'non-recyclable', 1.50  WHERE NOT EXISTS (SELECT 1 FROM junk WHERE junk_type = 'RUBBER');

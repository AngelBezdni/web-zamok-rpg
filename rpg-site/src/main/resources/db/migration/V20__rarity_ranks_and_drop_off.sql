UPDATE card_catalog SET drop_enabled = FALSE;
UPDATE spell_catalog SET drop_enabled = FALSE;

ALTER TABLE card_catalog ALTER COLUMN drop_enabled SET DEFAULT FALSE;
ALTER TABLE spell_catalog ALTER COLUMN drop_enabled SET DEFAULT FALSE;

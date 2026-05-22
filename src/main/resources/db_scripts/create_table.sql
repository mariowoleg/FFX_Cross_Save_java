CREATE TABLE IF NOT EXISTS save_sync_metadata (
                                                  user_id UUID NOT NULL,
                                                  last_platform VARCHAR(32) NOT NULL,
    slot_name VARCHAR(255) NOT NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ruta_online TEXT NOT NULL,
    PRIMARY KEY (user_id, slot_name)
    );
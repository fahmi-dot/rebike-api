ALTER TABLE mst_user
    ADD COLUMN IF NOT EXISTS expo_push_token TEXT;

CREATE TABLE IF NOT EXISTS chat_message (
                                            id VARCHAR PRIMARY KEY,
                                            sender_id VARCHAR NOT NULL,
                                            recipient_id VARCHAR NOT NULL,
                                            content TEXT,
                                            timestamp TIMESTAMP,
                                            type VARCHAR,

                                            CONSTRAINT fk_sender FOREIGN KEY (sender_id) REFERENCES mst_user(id),
                                            CONSTRAINT fk_recipient FOREIGN KEY (recipient_id) REFERENCES mst_user(id)
    );

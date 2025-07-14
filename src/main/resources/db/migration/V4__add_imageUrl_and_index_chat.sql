ALTER TABLE chat_message
    ADD COLUMN IF NOT EXISTS image_url TEXT;

CREATE INDEX IF NOT EXISTS idx_chat_timestamp ON chat_message (timestamp DESC);

CREATE INDEX IF NOT EXISTS idx_chat_sender_recipient ON chat_message (sender_id, recipient_id);
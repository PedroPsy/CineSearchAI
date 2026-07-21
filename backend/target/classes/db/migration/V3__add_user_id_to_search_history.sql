ALTER TABLE IF EXISTS search_history
    ADD COLUMN IF NOT EXISTS user_id BIGINT;

DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'search_history') THEN
        BEGIN
            ALTER TABLE search_history
                ADD CONSTRAINT fk_search_history_user_id
                FOREIGN KEY (user_id) REFERENCES users (id);
        EXCEPTION
            WHEN duplicate_object THEN NULL;
        END;
    END IF;
END $$;

DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'search_history') THEN
        EXECUTE 'CREATE INDEX IF NOT EXISTS idx_search_history_user_id ON search_history (user_id)';
        EXECUTE 'CREATE INDEX IF NOT EXISTS idx_search_history_user_searched_at ON search_history (user_id, searched_at)';
    END IF;
END $$;
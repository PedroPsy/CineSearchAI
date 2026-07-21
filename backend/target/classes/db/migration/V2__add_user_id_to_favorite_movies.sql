ALTER TABLE IF EXISTS favorite_movies
    ADD COLUMN IF NOT EXISTS user_id BIGINT;

DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'favorite_movies') THEN
        BEGIN
            ALTER TABLE favorite_movies
                ADD CONSTRAINT fk_favorite_movies_user_id
                FOREIGN KEY (user_id) REFERENCES users (id);
        EXCEPTION
            WHEN duplicate_object THEN NULL;
        END;
    END IF;
END $$;

DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'favorite_movies') THEN
        EXECUTE 'CREATE INDEX IF NOT EXISTS idx_favorite_movies_user_id ON favorite_movies (user_id)';
        EXECUTE 'CREATE INDEX IF NOT EXISTS idx_favorite_movies_user_movie_id ON favorite_movies (user_id, movie_id)';
    END IF;
END $$;
-- Run once against an existing ShopSphere Oracle schema before enabling
-- SPRING_PROFILES_ACTIVE=prod. Existing users start at session version 0.
ALTER TABLE users
    ADD (session_version NUMBER(10, 0) DEFAULT 0 NOT NULL);

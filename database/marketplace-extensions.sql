USE bazaar;
-- Additive extension tables for workflows beyond the core JPA entities.
-- IDs intentionally remain application-managed references to the existing users/listings tables.
CREATE TABLE IF NOT EXISTS module_records (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, module_name VARCHAR(50) NOT NULL, owner_email VARCHAR(190) NOT NULL,
 status VARCHAR(32) NOT NULL DEFAULT 'OPEN', payload_json LONGTEXT NOT NULL,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
 INDEX idx_module_owner(module_name,owner_email,created_at), INDEX idx_module_status(module_name,status,created_at)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS payment_orders (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, order_reference VARCHAR(80) NOT NULL UNIQUE, owner_email VARCHAR(190) NOT NULL,
 provider_order_id VARCHAR(100) NOT NULL, provider_payment_id VARCHAR(100), amount_paise BIGINT NOT NULL,
 currency CHAR(3) NOT NULL DEFAULT 'INR', status VARCHAR(24) NOT NULL DEFAULT 'CREATED',
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
 INDEX idx_payment_owner(owner_email,created_at), INDEX idx_payment_provider(provider_order_id)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS payment_webhook_events (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, provider_event_id VARCHAR(150) NOT NULL UNIQUE, event_type VARCHAR(80) NOT NULL,
 payload_json JSON NOT NULL, signature_verified BOOLEAN NOT NULL, processed_at TIMESTAMP NULL,
 received_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS listing_history (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, listing_id BIGINT NOT NULL, actor_user_id BIGINT NULL,
 old_status VARCHAR(32), new_status VARCHAR(32), change_reason VARCHAR(500), snapshot_json JSON,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, INDEX idx_listing_history(listing_id,created_at)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS search_event_log (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NULL, query_text VARCHAR(500), filters_json JSON,
 result_count INT NOT NULL DEFAULT 0, session_hash CHAR(64), created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 INDEX idx_search_created(created_at), INDEX idx_search_user(user_id,created_at)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS price_alert_events (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, alert_record_id BIGINT NOT NULL, listing_id BIGINT NOT NULL,
 old_price DECIMAL(14,2), new_price DECIMAL(14,2), delivered_at TIMESTAMP NULL,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, UNIQUE KEY uq_alert_listing_price(alert_record_id,listing_id,new_price)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS listing_reviews (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, listing_id BIGINT NOT NULL, reviewer_user_id BIGINT NOT NULL,
 seller_user_id BIGINT NOT NULL, rating TINYINT NOT NULL, review_text VARCHAR(2000), status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
 transaction_reference VARCHAR(100), created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 CHECK(rating BETWEEN 1 AND 5), UNIQUE KEY uq_review_transaction(transaction_reference,reviewer_user_id),
 INDEX idx_review_seller(seller_user_id,status,created_at)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS notification_outbox (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL, channel VARCHAR(20) NOT NULL,
 event_type VARCHAR(80) NOT NULL, payload_json JSON NOT NULL, status VARCHAR(20) NOT NULL DEFAULT 'QUEUED',
 attempts INT NOT NULL DEFAULT 0, next_attempt_at TIMESTAMP NULL, sent_at TIMESTAMP NULL,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, INDEX idx_outbox_worker(status,next_attempt_at)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS user_refresh_sessions (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL, token_hash CHAR(64) NOT NULL UNIQUE,
 device_label VARCHAR(160), expires_at TIMESTAMP NOT NULL, revoked_at TIMESTAMP NULL,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, INDEX idx_refresh_user(user_id,revoked_at)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS user_role_permissions (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, role_code VARCHAR(50) NOT NULL, permission_code VARCHAR(100) NOT NULL,
 UNIQUE KEY uq_role_permission(role_code,permission_code)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS business_inventory_items (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, business_id BIGINT NOT NULL, listing_id BIGINT NULL,
 sku VARCHAR(100), quantity INT NOT NULL DEFAULT 1, availability VARCHAR(24) NOT NULL DEFAULT 'AVAILABLE',
 updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
 INDEX idx_inventory_business(business_id,availability), UNIQUE KEY uq_business_sku(business_id,sku)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS rental_disputes (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, booking_id BIGINT NOT NULL, opened_by BIGINT NOT NULL,
 reason VARCHAR(100) NOT NULL, description TEXT, status VARCHAR(24) NOT NULL DEFAULT 'OPEN',
 resolution TEXT, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, resolved_at TIMESTAMP NULL,
 INDEX idx_rental_dispute(status,created_at)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS rental_availability_blocks (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, listing_id BIGINT NOT NULL, starts_at DATETIME NOT NULL, ends_at DATETIME NOT NULL,
 reason VARCHAR(80), created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 INDEX idx_rental_block(listing_id,starts_at,ends_at), CHECK(ends_at>starts_at)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS video_inspection_participants (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, session_id BIGINT NOT NULL, user_id BIGINT NOT NULL,
 consented_at TIMESTAMP NULL, joined_at TIMESTAMP NULL, left_at TIMESTAMP NULL,
 UNIQUE KEY uq_inspection_participant(session_id,user_id)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS moderation_appeal_history (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, appeal_record_id BIGINT NOT NULL, actor_email VARCHAR(190) NOT NULL,
 action VARCHAR(40) NOT NULL, notes TEXT, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 INDEX idx_appeal_history(appeal_record_id,created_at)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS media_processing_jobs (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, media_record_id BIGINT NOT NULL, job_type VARCHAR(40) NOT NULL,
 status VARCHAR(24) NOT NULL DEFAULT 'QUEUED', attempts INT NOT NULL DEFAULT 0, error_message VARCHAR(1000),
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
 INDEX idx_media_jobs(status,created_at)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS cms_content_versions (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, content_record_id BIGINT NOT NULL, version_no INT NOT NULL,
 body MEDIUMTEXT, editor_email VARCHAR(190) NOT NULL, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 UNIQUE KEY uq_cms_version(content_record_id,version_no)
) ENGINE=InnoDB;

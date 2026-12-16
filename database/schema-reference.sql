-- Bazaar comprehensive relational schema reference (MySQL 8.0+)
-- This file is a design/reference schema for domains not yet mapped by the current JPA baseline.
-- Do not run alongside Hibernate ddl-auto=update on a populated database without reviewing migrations.
CREATE DATABASE IF NOT EXISTS bazaar CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE bazaar;

CREATE TABLE IF NOT EXISTS user_profiles (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL UNIQUE,
  display_name VARCHAR(120), avatar_url VARCHAR(1000), bio VARCHAR(1000),
  phone_e164 VARCHAR(20), city VARCHAR(100), state VARCHAR(100),
  public_location_lat DECIMAL(10,7), public_location_lng DECIMAL(10,7),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_profile_city(city)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS user_verifications (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL, verification_type VARCHAR(40) NOT NULL,
  provider VARCHAR(80), provider_reference VARCHAR(255), status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
  verified_at TIMESTAMP NULL, expires_at TIMESTAMP NULL, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_verification_user(user_id,status)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS user_devices (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL, device_token VARCHAR(512) NOT NULL,
  platform VARCHAR(20) NOT NULL, active BOOLEAN NOT NULL DEFAULT TRUE, last_seen_at TIMESTAMP NULL,
  UNIQUE KEY uq_device_token(device_token), INDEX idx_device_user(user_id,active)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS categories (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, parent_id BIGINT NULL, name VARCHAR(120) NOT NULL,
  slug VARCHAR(140) NOT NULL UNIQUE, icon VARCHAR(80), active BOOLEAN NOT NULL DEFAULT TRUE,
  sort_order INT NOT NULL DEFAULT 0, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_category_parent(parent_id,active)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS category_attributes (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, category_id BIGINT NOT NULL, attribute_key VARCHAR(100) NOT NULL,
  label VARCHAR(120) NOT NULL, input_type VARCHAR(30) NOT NULL, required BOOLEAN NOT NULL DEFAULT FALSE,
  filterable BOOLEAN NOT NULL DEFAULT FALSE, options_json JSON NULL, sort_order INT DEFAULT 0,
  UNIQUE KEY uq_category_attribute(category_id,attribute_key), INDEX idx_attribute_category(category_id)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS listing_attributes (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, listing_id BIGINT NOT NULL, attribute_id BIGINT NOT NULL,
  value_text TEXT, value_number DECIMAL(18,4), value_json JSON,
  UNIQUE KEY uq_listing_attribute(listing_id,attribute_id), INDEX idx_listing_attr_lookup(attribute_id,value_text(100))
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS listing_media (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, listing_id BIGINT NOT NULL, media_type VARCHAR(20) NOT NULL,
  storage_key VARCHAR(1000) NOT NULL, public_url VARCHAR(1500), mime_type VARCHAR(100), size_bytes BIGINT,
  sort_order INT NOT NULL DEFAULT 0, status VARCHAR(20) NOT NULL DEFAULT 'READY', created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_listing_media(listing_id,sort_order)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS listing_locations (
  listing_id BIGINT PRIMARY KEY, latitude DECIMAL(10,7), longitude DECIMAL(10,7),
  approximate_latitude DECIMAL(10,7), approximate_longitude DECIMAL(10,7), geohash VARCHAR(16),
  INDEX idx_location_geo(approximate_latitude,approximate_longitude)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS listing_views (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, listing_id BIGINT NOT NULL, viewer_user_id BIGINT NULL,
  anonymous_hash CHAR(64), viewed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_listing_view_time(listing_id,viewed_at), INDEX idx_viewer(viewer_user_id,viewed_at)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS saved_searches (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL, name VARCHAR(120), query_text VARCHAR(255),
  filters_json JSON NOT NULL, alerts_enabled BOOLEAN DEFAULT TRUE, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_saved_search_user(user_id,alerts_enabled)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS conversations (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, listing_id BIGINT NOT NULL, buyer_id BIGINT NOT NULL, seller_id BIGINT NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'OPEN', last_message_at TIMESTAMP NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, UNIQUE KEY uq_listing_buyer(listing_id,buyer_id),
  INDEX idx_conversation_buyer(buyer_id,last_message_at), INDEX idx_conversation_seller(seller_id,last_message_at)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS messages (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, conversation_id BIGINT NOT NULL, sender_id BIGINT NOT NULL,
  body TEXT, message_type VARCHAR(20) NOT NULL DEFAULT 'TEXT', client_message_id VARCHAR(100),
  sent_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, edited_at TIMESTAMP NULL, deleted_at TIMESTAMP NULL,
  UNIQUE KEY uq_message_client(conversation_id,sender_id,client_message_id), INDEX idx_message_history(conversation_id,sent_at)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS message_attachments (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, message_id BIGINT NOT NULL, storage_key VARCHAR(1000) NOT NULL,
  mime_type VARCHAR(100), size_bytes BIGINT, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_message_attachment(message_id)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS message_status (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, message_id BIGINT NOT NULL, user_id BIGINT NOT NULL,
  delivered_at TIMESTAMP NULL, read_at TIMESTAMP NULL, UNIQUE KEY uq_message_user(message_id,user_id)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS offers (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, listing_id BIGINT NOT NULL, buyer_id BIGINT NOT NULL, seller_id BIGINT NOT NULL,
  amount DECIMAL(14,2) NOT NULL, counter_amount DECIMAL(14,2), status VARCHAR(24) NOT NULL DEFAULT 'PENDING',
  expires_at TIMESTAMP NULL, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_offer_listing(listing_id,status), INDEX idx_offer_parties(buyer_id,seller_id,created_at)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS offer_history (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, offer_id BIGINT NOT NULL, actor_user_id BIGINT NOT NULL,
  action VARCHAR(24) NOT NULL, amount DECIMAL(14,2), note VARCHAR(500), created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_offer_history(offer_id,created_at)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS notifications (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL, event_type VARCHAR(60) NOT NULL,
  title VARCHAR(180) NOT NULL, body VARCHAR(1000), payload_json JSON, read_at TIMESTAMP NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, INDEX idx_notification_inbox(user_id,read_at,created_at)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS notification_preferences (
  user_id BIGINT PRIMARY KEY, in_app BOOLEAN DEFAULT TRUE, email BOOLEAN DEFAULT TRUE,
  sms BOOLEAN DEFAULT FALSE, push BOOLEAN DEFAULT TRUE, preferences_json JSON NULL
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS reports (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, reporter_id BIGINT NOT NULL, target_type VARCHAR(20) NOT NULL,
  target_id BIGINT NOT NULL, reason VARCHAR(80) NOT NULL, details TEXT, status VARCHAR(24) NOT NULL DEFAULT 'OPEN',
  assigned_to BIGINT NULL, resolution TEXT, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_report_queue(status,created_at), INDEX idx_report_target(target_type,target_id)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS moderation_cases (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, listing_id BIGINT NULL, user_id BIGINT NULL, report_id BIGINT NULL,
  risk_score DECIMAL(5,2), risk_level VARCHAR(16), status VARCHAR(24) NOT NULL DEFAULT 'OPEN',
  assigned_to BIGINT NULL, decision VARCHAR(30), decision_reason TEXT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, resolved_at TIMESTAMP NULL,
  INDEX idx_moderation_queue(status,risk_level,created_at)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS moderation_logs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, case_id BIGINT NOT NULL, moderator_id BIGINT NOT NULL,
  action VARCHAR(40) NOT NULL, notes TEXT, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_moderation_log(case_id,created_at)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS fraud_events (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, subject_type VARCHAR(20) NOT NULL, subject_id BIGINT NOT NULL,
  signal_type VARCHAR(60) NOT NULL, score DECIMAL(5,2), evidence_json JSON, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_fraud_subject(subject_type,subject_id,created_at)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS promotion_packages (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, name VARCHAR(120) NOT NULL, promotion_type VARCHAR(40) NOT NULL,
  price DECIMAL(14,2) NOT NULL, duration_hours INT NOT NULL, rules_json JSON, active BOOLEAN DEFAULT TRUE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS promotion_orders (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL, listing_id BIGINT NOT NULL,
  package_id BIGINT NOT NULL, amount DECIMAL(14,2) NOT NULL, status VARCHAR(24) NOT NULL DEFAULT 'CREATED',
  starts_at TIMESTAMP NULL, ends_at TIMESTAMP NULL, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_promotion_listing(listing_id,status,ends_at)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS payments (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL, order_reference VARCHAR(100) NOT NULL UNIQUE,
  provider VARCHAR(30) NOT NULL, provider_order_id VARCHAR(150), provider_payment_id VARCHAR(150),
  amount DECIMAL(14,2) NOT NULL, currency CHAR(3) NOT NULL DEFAULT 'INR', status VARCHAR(24) NOT NULL,
  signature_verified BOOLEAN NOT NULL DEFAULT FALSE, raw_event_json JSON, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_payment_user(user_id,created_at), INDEX idx_payment_provider(provider,provider_payment_id)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS refunds (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, payment_id BIGINT NOT NULL, amount DECIMAL(14,2) NOT NULL,
  provider_refund_id VARCHAR(150), status VARCHAR(24) NOT NULL, reason VARCHAR(500), created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS invoices (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, payment_id BIGINT NOT NULL, invoice_number VARCHAR(80) NOT NULL UNIQUE,
  document_url VARCHAR(1000), issued_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS business_accounts (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, owner_user_id BIGINT NOT NULL, legal_name VARCHAR(180) NOT NULL,
  display_name VARCHAR(180), gstin VARCHAR(20), verification_status VARCHAR(24) DEFAULT 'PENDING',
  subscription_status VARCHAR(24) DEFAULT 'FREE', created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_business_owner(owner_user_id)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS business_employees (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, business_id BIGINT NOT NULL, user_id BIGINT NOT NULL,
  role VARCHAR(30) NOT NULL, active BOOLEAN DEFAULT TRUE, UNIQUE KEY uq_business_employee(business_id,user_id)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS rental_bookings (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, listing_id BIGINT NOT NULL, renter_id BIGINT NOT NULL, owner_id BIGINT NOT NULL,
  starts_at DATETIME NOT NULL, ends_at DATETIME NOT NULL, total_amount DECIMAL(14,2) NOT NULL,
  deposit_amount DECIMAL(14,2) DEFAULT 0, status VARCHAR(24) NOT NULL DEFAULT 'REQUESTED',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, INDEX idx_rental_availability(listing_id,status,starts_at,ends_at)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS exchange_requests (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, listing_id BIGINT NOT NULL, requester_id BIGINT NOT NULL,
  offered_listing_id BIGINT NULL, cash_adjustment DECIMAL(14,2) DEFAULT 0, description TEXT,
  status VARCHAR(24) NOT NULL DEFAULT 'PENDING', created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_exchange_listing(listing_id,status)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS video_inspection_sessions (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, listing_id BIGINT NOT NULL, buyer_id BIGINT NOT NULL, seller_id BIGINT NOT NULL,
  scheduled_at DATETIME, status VARCHAR(24) NOT NULL DEFAULT 'REQUESTED', signalling_room VARCHAR(120),
  consent_at TIMESTAMP NULL, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS subscriptions (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, business_id BIGINT NOT NULL, plan_code VARCHAR(60) NOT NULL,
  status VARCHAR(24) NOT NULL, starts_at TIMESTAMP NULL, ends_at TIMESTAMP NULL,
  provider_subscription_id VARCHAR(150), created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_subscription_business(business_id,status)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS seller_analytics (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, seller_id BIGINT NOT NULL, listing_id BIGINT NULL,
  metric_date DATE NOT NULL, impressions BIGINT DEFAULT 0, views BIGINT DEFAULT 0, favorites BIGINT DEFAULT 0,
  inquiries BIGINT DEFAULT 0, offers BIGINT DEFAULT 0, contact_clicks BIGINT DEFAULT 0,
  UNIQUE KEY uq_seller_metric(seller_id,listing_id,metric_date), INDEX idx_analytics_date(seller_id,metric_date)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS audit_logs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, actor_user_id BIGINT NULL, action VARCHAR(100) NOT NULL,
  entity_type VARCHAR(60), entity_id BIGINT, ip_hash CHAR(64), details_json JSON,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, INDEX idx_audit_actor(actor_user_id,created_at),
  INDEX idx_audit_entity(entity_type,entity_id,created_at)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS cms_pages (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, slug VARCHAR(160) NOT NULL UNIQUE, title VARCHAR(200) NOT NULL,
  body MEDIUMTEXT, status VARCHAR(20) DEFAULT 'DRAFT', seo_title VARCHAR(200), seo_description VARCHAR(320),
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

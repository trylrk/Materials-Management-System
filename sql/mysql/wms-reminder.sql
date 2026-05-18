-- WMS reminder table
-- This script supports create/list/update/delete reminder features.

CREATE TABLE IF NOT EXISTS zn_wms_reminder
(
    id            BIGINT AUTO_INCREMENT COMMENT 'Primary key'
        PRIMARY KEY,
    content       VARCHAR(500)                          NOT NULL COMMENT 'Reminder content',
    deadline_time DATETIME                              NOT NULL COMMENT 'Deadline time',
    advance_days  INT         DEFAULT 0                 NOT NULL COMMENT 'Days before deadline to start reminding',
    tenant_id     BIGINT                                NOT NULL COMMENT 'Tenant id',
    remark        VARCHAR(500)                          NULL COMMENT 'Remark',
    creator       VARCHAR(64) DEFAULT ''                NULL COMMENT 'Created by',
    create_time   DATETIME    DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT 'Created time',
    updater       VARCHAR(64) DEFAULT ''                NULL COMMENT 'Updated by',
    update_time   DATETIME    DEFAULT CURRENT_TIMESTAMP NOT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT 'Updated time',
    deleted       BIT         DEFAULT b'0'              NOT NULL COMMENT 'Logical delete flag'
) COMMENT 'WMS reminder table' COLLATE = utf8mb4_unicode_ci;

CREATE INDEX idx_tenant_deleted_deadline
    ON zn_wms_reminder (tenant_id, deleted, deadline_time);

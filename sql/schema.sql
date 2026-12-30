-- ============================================================================
-- PERMATA Club Management System — Database Schema (XAMPP MySQL / MariaDB)
-- Database: permata_db
-- Covers: users & roles, program_groups (with parent_group_id branching),
--         programs, program_workspaces (roles, tasks, updates),
--         program_proposals (advisor approvals/rejections), and registrations
--         (with UNIQUE constraint preventing duplicate registration).
-- ============================================================================

CREATE DATABASE IF NOT EXISTS permata_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE permata_db;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS registrations;
DROP TABLE IF EXISTS program_proposals;
DROP TABLE IF EXISTS program_workspace_updates;
DROP TABLE IF EXISTS program_workspace_tasks;
DROP TABLE IF EXISTS program_workspace_roles;
DROP TABLE IF EXISTS programs;
DROP TABLE IF EXISTS program_groups;
DROP TABLE IF EXISTS role_scopes;
DROP TABLE IF EXISTS users;

SET FOREIGN_KEY_CHECKS = 1;

-- ----------------------------------------------------------------------------
-- 1. USERS (Authentication & Server-Side RBAC Roles)
--    role_code values: HIGH_COMMITTEE, COMMITTEE, CLUB_ADVISOR, MEMBER
-- ----------------------------------------------------------------------------
CREATE TABLE users (
    user_id                 VARCHAR(32)  NOT NULL,
    full_name               VARCHAR(120) NOT NULL,
    email                   VARCHAR(120) NOT NULL,
    password_hash           VARCHAR(255) NOT NULL,
    faculty_program         VARCHAR(160) NOT NULL,
    role_code               VARCHAR(32)  NOT NULL,
    club_position           VARCHAR(120) NOT NULL,
    scope_summary           VARCHAR(200) NOT NULL,
    advisor_approval_status VARCHAR(40)  NOT NULL DEFAULT 'Approved',
    is_preset_demo          TINYINT(1)   NOT NULL DEFAULT 0,
    is_active               TINYINT(1)   NOT NULL DEFAULT 1,
    created_at              DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id),
    UNIQUE KEY uk_users_email (email),
    KEY idx_users_role (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 2. ROLE_SCOPES (Scoped RBAC Metadata per Club Member)
-- ----------------------------------------------------------------------------
CREATE TABLE role_scopes (
    scope_id                VARCHAR(32)  NOT NULL,
    user_id                 VARCHAR(32)  NOT NULL,
    role_code               VARCHAR(32)  NOT NULL,
    position_title          VARCHAR(120) NOT NULL,
    scope_type              VARCHAR(80)  NOT NULL,
    scope_target            VARCHAR(180) NOT NULL,
    academic_session        VARCHAR(20)  NOT NULL,
    advisor_approval_status VARCHAR(40)  NOT NULL DEFAULT 'Approved',
    updated_at              DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (scope_id),
    UNIQUE KEY uk_role_scopes_user (user_id),
    CONSTRAINT fk_role_scopes_user
        FOREIGN KEY (user_id) REFERENCES users (user_id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 3. PROGRAM_GROUPS (Program Workspaces & Year-to-Year Branching via parent_group_id)
-- ----------------------------------------------------------------------------
CREATE TABLE program_groups (
    group_id         VARCHAR(32)  NOT NULL,
    group_name       VARCHAR(160) NOT NULL,
    edition_year     INT          NOT NULL,
    parent_group_id  VARCHAR(32)  NULL,
    lead_director    VARCHAR(120) NOT NULL,
    progress_percent INT          NOT NULL DEFAULT 0,
    workspace_status VARCHAR(60)  NOT NULL DEFAULT 'Awaiting Advisor Approval',
    created_by       VARCHAR(32)  NULL,
    created_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (group_id),
    KEY idx_pg_edition_year (edition_year),
    KEY idx_pg_parent (parent_group_id),
    CONSTRAINT fk_pg_parent_group
        FOREIGN KEY (parent_group_id) REFERENCES program_groups (group_id)
        ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT fk_pg_created_by
        FOREIGN KEY (created_by) REFERENCES users (user_id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 4. PROGRAMS (Club Events, Capacity/Slot Tracking & Approval Status)
-- ----------------------------------------------------------------------------
CREATE TABLE programs (
    program_id             VARCHAR(32)    NOT NULL,
    program_group_id       VARCHAR(32)    NOT NULL,
    prior_program_group_id VARCHAR(32)    NULL,
    title                  VARCHAR(160)   NOT NULL,
    edition_year           INT            NOT NULL,
    event_date             DATE           NOT NULL,
    event_time             VARCHAR(60)    NOT NULL DEFAULT '09:00 AM - 05:00 PM',
    venue                  VARCHAR(160)   NOT NULL,
    objectives             TEXT           NOT NULL,
    budget_rm              DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    capacity               INT            NOT NULL,
    registered_count       INT            NOT NULL DEFAULT 0,
    repeating_annual       TINYINT(1)     NOT NULL DEFAULT 0,
    approval_status        VARCHAR(40)    NOT NULL DEFAULT 'Pending Advisor Approval',
    advisor_feedback       TEXT           NULL,
    registration_open      TINYINT(1)     NOT NULL DEFAULT 0,
    created_by_id          VARCHAR(32)    NULL,
    created_by_name        VARCHAR(120)   NOT NULL,
    reviewed_by_id         VARCHAR(32)    NULL,
    reviewed_at            DATETIME       NULL,
    created_at             DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at             DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (program_id),
    UNIQUE KEY uk_programs_group (program_group_id),
    KEY idx_programs_approval (approval_status, registration_open),
    KEY idx_programs_date (event_date),
    CONSTRAINT fk_programs_group
        FOREIGN KEY (program_group_id) REFERENCES program_groups (group_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_programs_prior_group
        FOREIGN KEY (prior_program_group_id) REFERENCES program_groups (group_id)
        ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT fk_programs_creator
        FOREIGN KEY (created_by_id) REFERENCES users (user_id)
        ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT fk_programs_reviewer
        FOREIGN KEY (reviewed_by_id) REFERENCES users (user_id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 5. PROGRAM_WORKSPACE_ROLES (Program-Scoped Committee Role Assignments)
-- ----------------------------------------------------------------------------
CREATE TABLE program_workspace_roles (
    assignment_id    INT          NOT NULL AUTO_INCREMENT,
    group_id         VARCHAR(32)  NOT NULL,
    user_id          VARCHAR(32)  NOT NULL,
    program_role     VARCHAR(100) NOT NULL,
    permission_scope VARCHAR(180) NOT NULL,
    assigned_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (assignment_id),
    UNIQUE KEY uk_workspace_member_role (group_id, user_id, program_role),
    CONSTRAINT fk_ws_roles_group
        FOREIGN KEY (group_id) REFERENCES program_groups (group_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_ws_roles_user
        FOREIGN KEY (user_id) REFERENCES users (user_id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 6. PROGRAM_WORKSPACE_TASKS (Workspace Deliverables & Progress Tracking)
-- ----------------------------------------------------------------------------
CREATE TABLE program_workspace_tasks (
    task_id       VARCHAR(32)  NOT NULL,
    group_id      VARCHAR(32)  NOT NULL,
    task_title    VARCHAR(200) NOT NULL,
    assigned_role VARCHAR(100) NOT NULL,
    due_date      DATE         NOT NULL,
    status        VARCHAR(30)  NOT NULL DEFAULT 'Pending',
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (task_id),
    KEY idx_ws_tasks_group (group_id),
    CONSTRAINT fk_ws_tasks_group
        FOREIGN KEY (group_id) REFERENCES program_groups (group_id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 7. PROGRAM_WORKSPACE_UPDATES (Activity Feed & Reference Attachment Log)
-- ----------------------------------------------------------------------------
CREATE TABLE program_workspace_updates (
    update_id       INT          NOT NULL AUTO_INCREMENT,
    group_id        VARCHAR(32)  NOT NULL,
    author_id       VARCHAR(32)  NULL,
    author_name     VARCHAR(120) NOT NULL,
    message         TEXT         NOT NULL,
    attachment_name VARCHAR(160) NOT NULL DEFAULT 'None',
    posted_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (update_id),
    KEY idx_ws_updates_group (group_id, posted_at),
    CONSTRAINT fk_ws_updates_group
        FOREIGN KEY (group_id) REFERENCES program_groups (group_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_ws_updates_author
        FOREIGN KEY (author_id) REFERENCES users (user_id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 8. PROGRAM_PROPOSALS (Proposal Submissions & Club Advisor Review History)
-- ----------------------------------------------------------------------------
CREATE TABLE program_proposals (
    proposal_id       INT          NOT NULL AUTO_INCREMENT,
    program_id        VARCHAR(32)  NOT NULL,
    submitted_by_id   VARCHAR(32)  NULL,
    submitted_by_name VARCHAR(120) NOT NULL,
    submitted_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    decision_status   VARCHAR(40)  NOT NULL DEFAULT 'Pending Advisor Approval',
    reviewed_by_id    VARCHAR(32)  NULL,
    reviewer_name     VARCHAR(120) NULL,
    rejection_reason  TEXT         NULL,
    reviewed_at       DATETIME     NULL,
    PRIMARY KEY (proposal_id),
    KEY idx_proposals_program (program_id),
    KEY idx_proposals_status (decision_status),
    CONSTRAINT fk_proposals_program
        FOREIGN KEY (program_id) REFERENCES programs (program_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_proposals_submitter
        FOREIGN KEY (submitted_by_id) REFERENCES users (user_id)
        ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT fk_proposals_reviewer
        FOREIGN KEY (reviewed_by_id) REFERENCES users (user_id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 9. REGISTRATIONS (UC-03 Member Registrations with Duplicate-Prevention Key)
-- ----------------------------------------------------------------------------
CREATE TABLE registrations (
    registration_id VARCHAR(32) NOT NULL,
    program_id      VARCHAR(32) NOT NULL,
    user_id         VARCHAR(32) NOT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'Confirmed',
    registered_at   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (registration_id),
    UNIQUE KEY uk_program_user_registration (program_id, user_id),
    KEY idx_registrations_user (user_id),
    CONSTRAINT fk_registrations_program
        FOREIGN KEY (program_id) REFERENCES programs (program_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_registrations_user
        FOREIGN KEY (user_id) REFERENCES users (user_id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

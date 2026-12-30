-- ============================================================================
-- PERMATA Club Management System — Seed Script for permata_db (XAMPP MySQL)
-- Default login password for all seeded accounts: permata123
-- (Stored as SHA-256 hex via SHA2('permata123', 256))
-- ============================================================================

USE permata_db;

SET FOREIGN_KEY_CHECKS = 0;
DELETE FROM registrations;
DELETE FROM program_proposals;
DELETE FROM program_workspace_updates;
DELETE FROM program_workspace_tasks;
DELETE FROM program_workspace_roles;
DELETE FROM programs;
DELETE FROM program_groups;
DELETE FROM role_scopes;
DELETE FROM users;
SET FOREIGN_KEY_CHECKS = 1;

-- ----------------------------------------------------------------------------
-- 1. SEED USERS & ROLES
-- ----------------------------------------------------------------------------
INSERT INTO users (
    user_id, full_name, email, password_hash, faculty_program,
    role_code, club_position, scope_summary, advisor_approval_status, is_preset_demo, is_active
) VALUES
    ('S68412', 'Nurul Aina Sofea binti Razak', 'admin.permata@ocean.umt.edu.my', SHA2('permata123', 256),
     'FSKM - B.Comp.Sc. (Software Engineering)', 'HIGH_COMMITTEE',
     'Club President (High Committee)', 'Global Club Scope (All Bureaus & RBAC)', 'Approved', 1, 1),

    ('S68904', 'Muhammad Haziq Danial bin Rosli', 'exco.permata@ocean.umt.edu.my', SHA2('permata123', 256),
     'FSKM - B.Comp.Sc. (Software Engineering)', 'COMMITTEE',
     'Exco Programs & Technical Innovation', 'Bureau of Programs & PG-2026-01 Workspace', 'Approved', 1, 1),

    ('S71230', 'Farah Nabila binti Roslan', 'member.permata@ocean.umt.edu.my', SHA2('permata123', 256),
     'FSKM - B.Comp.Sc. (Software Engineering)', 'MEMBER',
     'Active General Member', 'Member Self-Service & Program Registration', 'Approved', 1, 1),

    ('ADV-04', 'Dr. Ahmad Faizal bin Mahmud', 'advisor.permata@umt.edu.my', SHA2('permata123', 256),
     'FSKM - Senior Lecturer (Software Engineering)', 'CLUB_ADVISOR',
     'Club Advisor (PERMATA)', 'Advisory Endorsement, Proposals & Governance', 'Approved', 1, 1),

    ('S68519', 'Amirul Hakim bin Zulkifli', 's68519@ocean.umt.edu.my', SHA2('permata123', 256),
     'FSKM - B.Comp.Sc. (Maritime Informatics)', 'HIGH_COMMITTEE',
     'Secretary General (High Committee)', 'Global Secretariat & Archive Governance', 'Approved', 0, 1),

    ('S69112', 'Siti Nurhaliza binti Kamal', 's69112@ocean.umt.edu.my', SHA2('permata123', 256),
     'FSKM - B.Comp.Sc. (Mobile Computing)', 'COMMITTEE',
     'Exco Sponsorship & External Relations', 'CRM Sponsorship Directory & PG-2026-01', 'Pending Advisor Approval', 0, 1),

    ('S69408', 'Chong Wei Liang', 's69408@ocean.umt.edu.my', SHA2('permata123', 256),
     'FSKM - B.Comp.Sc. (Software Engineering)', 'COMMITTEE',
     'Exco Multimedia & Publicity', 'Program Scope: PG-2026-02 (CTF Bootcamp)', 'Approved', 0, 1),

    ('S71502', 'Danish Irfan bin Azman', 's71502@ocean.umt.edu.my', SHA2('permata123', 256),
     'FSKM - B.Comp.Sc. (Mobile Computing)', 'MEMBER',
     'Active General Member', 'Member Self-Service & Program Registration', 'Approved', 0, 1);

INSERT INTO role_scopes (
    scope_id, user_id, role_code, position_title, scope_type, scope_target, academic_session, advisor_approval_status
) VALUES
    ('RS-S68412', 'S68412', 'HIGH_COMMITTEE', 'Club President (High Committee)', 'Global Club Scope', 'All PERMATA Modules, Bureaus & RBAC', '2026/2027', 'Approved'),
    ('RS-S68904', 'S68904', 'COMMITTEE', 'Exco Programs & Technical Innovation', 'Bureau & Program Scope', 'Bureau of Programs & PG-2026-01 (TechFest 2026)', '2026/2027', 'Approved'),
    ('RS-S71230', 'S71230', 'MEMBER', 'Active General Member', 'Member Scope', 'Program Directory & Personal Registrations', '2026/2027', 'Approved'),
    ('RS-ADV-04', 'ADV-04', 'CLUB_ADVISOR', 'Club Advisor (PERMATA)', 'Advisory Oversight', 'All Club Proposals, RBAC Endorsements & Reports', '2026/2027', 'Approved'),
    ('RS-S68519', 'S68519', 'HIGH_COMMITTEE', 'Secretary General (High Committee)', 'Global Club Scope', 'Secretariat, Minutes & Documentation', '2026/2027', 'Approved'),
    ('RS-S69112', 'S69112', 'COMMITTEE', 'Exco Sponsorship & External Relations', 'Bureau Scope', 'Sponsorship CRM Directory & Corporate Outreach', '2026/2027', 'Pending Advisor Approval'),
    ('RS-S69408', 'S69408', 'COMMITTEE', 'Exco Multimedia & Publicity', 'Program Group Scope', 'PG-2026-02 (CyberSecurity CTF Bootcamp)', '2026/2027', 'Approved'),
    ('RS-S71502', 'S71502', 'MEMBER', 'Active General Member', 'Member Scope', 'Program Directory & Personal Registrations', '2026/2027', 'Approved');

-- ----------------------------------------------------------------------------
-- 2. SEED PROGRAM_GROUPS (Past 2025 Reference Groups + Active 2026 Workspaces)
-- ----------------------------------------------------------------------------
INSERT INTO program_groups (
    group_id, group_name, edition_year, parent_group_id, lead_director, progress_percent, workspace_status, created_by
) VALUES
    -- Archived 2025 parent groups for annual continuity & branching
    ('PG-2025-01', 'PERMATA TechFest & Innovation Day 2025', 2025, NULL,
     'Izzat Syahmi (Session 24/25)', 100, 'Archived Reference', 'S68412'),

    ('PG-2025-02', 'PERMATA E-Sports & GameDev Cup 2025', 2025, NULL,
     'Aiman Hakim (Session 24/25)', 100, 'Archived Reference', 'S68412'),

    -- Active 2026 workspaces (PG-2026-01 branched from PG-2025-01)
    ('PG-2026-01', 'PERMATA TechFest & AI Hackathon 2026', 2026, 'PG-2025-01',
     'Muhammad Haziq Danial bin Rosli', 75, 'Active Workspace', 'S68904'),

    ('PG-2026-02', 'CyberSecurity Capture-The-Flag (CTF) Bootcamp 2026', 2026, NULL,
     'Chong Wei Liang', 75, 'Active Workspace', 'S69408'),

    ('PG-2026-03', 'PERMATA Industry Career Talk & Resume Clinic 2026', 2026, NULL,
     'Nurul Aina Sofea binti Razak', 50, 'Active Workspace', 'S68412'),

    -- Pending Club Advisor approval workspaces
    ('PG-2026-04', 'PERMATA Kenyir Computing & IoT Camp 2026', 2026, NULL,
     'Muhammad Haziq Danial bin Rosli', 50, 'Awaiting Advisor Approval', 'S68904'),

    ('PG-2026-05', 'PERMATA Open Source & Linux InstallFest 2026', 2026, NULL,
     'Amirul Hakim bin Zulkifli', 25, 'Awaiting Advisor Approval', 'S68519');

-- ----------------------------------------------------------------------------
-- 3. SEED PROGRAMS
-- ----------------------------------------------------------------------------
INSERT INTO programs (
    program_id, program_group_id, prior_program_group_id, title, edition_year,
    event_date, event_time, venue, objectives, budget_rm, capacity, registered_count,
    repeating_annual, approval_status, advisor_feedback, registration_open,
    created_by_id, created_by_name, reviewed_by_id, reviewed_at
) VALUES
    ('PRG-2025-01', 'PG-2025-01', NULL,
     'PERMATA TechFest & Innovation Day 2025 (Archived Edition)', 2025,
     '2025-11-16', '08:30 AM - 05:00 PM', 'Mahyuddin Auditorium, UMT',
     'Annual flagship FSKM computing showcase and final-year innovation exhibition (2025 archived reference).',
     4000.00, 120, 0, 1, 'Approved',
     'Completed and archived for annual committee continuity.', 0,
     'S68412', 'Izzat Syahmi (Session 24/25)', 'ADV-04', '2025-10-05 10:00:00'),

    ('PRG-2025-02', 'PG-2025-02', NULL,
     'PERMATA E-Sports & GameDev Cup 2025 (Archived Edition)', 2025,
     '2025-11-02', '09:00 AM - 06:00 PM', 'Student Center Hall, UMT',
     'Inter-faculty game development showcase and competitive tournament (2025 archived reference).',
     2500.00, 90, 0, 1, 'Approved',
     'Completed and archived as parent template for 2026 edition.', 0,
     'S68412', 'Aiman Hakim (Session 24/25)', 'ADV-04', '2025-09-20 14:30:00'),

    ('PRG-2026-01', 'PG-2026-01', 'PG-2025-01',
     'PERMATA TechFest & AI Hackathon 2026', 2026,
     '2026-11-14', '08:30 AM - 05:30 PM', 'Mahyuddin Auditorium, UMT',
     'Foster applied AI and software engineering problem-solving among FSKM students with industry mentorship.',
     4500.00, 80, 3, 1, 'Approved',
     'Approved by Club Advisor. Proceed with Student Affairs logistics confirmation.', 1,
     'S68904', 'Muhammad Haziq Danial bin Rosli', 'ADV-04', '2026-10-12 09:30:00'),

    ('PRG-2026-02', 'PG-2026-02', NULL,
     'CyberSecurity Capture-The-Flag (CTF) Bootcamp 2026', 2026,
     '2026-11-07', '09:00 AM - 04:30 PM', 'Computer Lab 3, FSKM UMT',
     'Hands-on web security, network forensics, and defensive Linux hardening workshop capped at 3 demo lab team slots.',
     1200.00, 3, 3, 0, 'Approved',
     'Approved by Club Advisor. Lab safety and isolated sandbox verified.', 1,
     'S69408', 'Chong Wei Liang', 'ADV-04', '2026-10-14 11:15:00'),

    ('PRG-2026-03', 'PG-2026-03', NULL,
     'PERMATA Industry Career Talk & Resume Clinic 2026', 2026,
     '2026-11-21', '02:00 PM - 05:00 PM', 'Sultan Mizan Hall, UMT',
     'Prepare final-year and internship-bound computing students with technical interview simulations and portfolio reviews.',
     1800.00, 100, 2, 0, 'Approved',
     'Approved by Club Advisor. Strong collaboration with FSKM industrial training coordinator.', 1,
     'S68412', 'Nurul Aina Sofea binti Razak', 'ADV-04', '2026-10-16 16:00:00'),

    ('PRG-2026-04', 'PG-2026-04', NULL,
     'PERMATA Kenyir Computing & IoT Camp 2026', 2026,
     '2026-12-05', '08:00 AM - 06:00 PM', 'Kenyir Natural Research Station, UMT',
     'Two-day peer mentoring retreat and IoT environmental sensor prototyping camp for Year 1 and Year 2 PERMATA members.',
     3600.00, 60, 0, 0, 'Pending Advisor Approval',
     'Awaiting Club Advisor review of bus charter quotation and outdoor safety assessment.', 0,
     'S68904', 'Muhammad Haziq Danial bin Rosli', NULL, NULL),

    ('PRG-2026-05', 'PG-2026-05', NULL,
     'PERMATA Open Source & Linux InstallFest 2026', 2026,
     '2026-12-12', '09:00 AM - 04:00 PM', 'Computer Lab 1, FSKM UMT',
     'Practical developer environment setup, Git workflow clinic, and Linux fundamentals workshop for undergraduate students.',
     950.00, 45, 0, 0, 'Pending Advisor Approval',
     'Submitted for Club Advisor review.', 0,
     'S68519', 'Amirul Hakim bin Zulkifli', NULL, NULL);

-- ----------------------------------------------------------------------------
-- 4. SEED WORKSPACE ROLES, TASKS & UPDATES
-- ----------------------------------------------------------------------------
INSERT INTO program_workspace_roles (group_id, user_id, program_role, permission_scope) VALUES
    ('PG-2025-01', 'S68412', 'Archive Custodian', 'Archived Reference Record'),
    ('PG-2025-02', 'S68412', 'Archive Custodian', 'Archived Reference Record'),
    ('PG-2026-01', 'S68904', 'Program Director', 'Full Workspace, Tasks & Proposal Scope'),
    ('PG-2026-01', 'S68519', 'Program Secretary', 'Proposal, Official Letters & Minutes Scope'),
    ('PG-2026-01', 'S69112', 'Sponsorship Lead', 'Sponsor Pitch Deck & Budget Scope'),
    ('PG-2026-01', 'S69408', 'Multimedia & Technical Lead', 'Banner Assets, AV & Registration QR Scope'),
    ('PG-2026-02', 'S69408', 'Program Director', 'Full Workspace & Lab Infrastructure Scope'),
    ('PG-2026-02', 'S68904', 'Challenge Architect', 'CTF Docker Images & Scoring Server Scope'),
    ('PG-2026-03', 'S68412', 'Program Director', 'Full Workspace & Speaker Liaison Scope'),
    ('PG-2026-04', 'S68904', 'Protem Director', 'Draft Proposal & Safety Plan Scope'),
    ('PG-2026-05', 'S68519', 'Program Director', 'Draft Proposal & Lab Checklist Scope');

INSERT INTO program_workspace_tasks (task_id, group_id, task_title, assigned_role, due_date, status) VALUES
    ('TSK-2501', 'PG-2025-01', 'Submit Post-Mortem Report & Financial Closure', 'Program Secretary', '2025-12-05', 'Completed'),
    ('TSK-2502', 'PG-2025-02', 'Archive Tournament Rules & Sponsor Deck for 2026 Committee', 'Technical Lead', '2025-11-20', 'Completed'),

    ('TSK-2601', 'PG-2026-01', 'Finalize Program Proposal & Club Advisor Endorsement', 'Program Secretary', '2026-10-10', 'Completed'),
    ('TSK-2602', 'PG-2026-01', 'Confirm Mahyuddin Auditorium Booking & Wi-Fi Upgrade', 'Program Director', '2026-10-25', 'Completed'),
    ('TSK-2603', 'PG-2026-01', 'Confirm Platinum Judge Panel with Petronas Digital', 'Sponsorship Lead', '2026-11-02', 'In Progress'),
    ('TSK-2604', 'PG-2026-01', 'Publish Participant Briefing Pack & Merchandise List', 'Multimedia & Technical Lead', '2026-11-08', 'In Progress'),

    ('TSK-2605', 'PG-2026-02', 'Deploy Local CTFd Sandbox in Computer Lab 3', 'Challenge Architect', '2026-10-28', 'Completed'),
    ('TSK-2606', 'PG-2026-02', 'Prepare Lab Workstations & Attendance Roster', 'Program Director', '2026-11-03', 'In Progress'),

    ('TSK-2607', 'PG-2026-03', 'Confirm RunCloud & MDEC Alumni Panelists', 'Program Director', '2026-11-05', 'Completed'),
    ('TSK-2608', 'PG-2026-03', 'Collect Student Resume Submissions for 1-on-1 Review', 'Protocol Lead', '2026-11-15', 'Pending'),

    ('TSK-2609', 'PG-2026-04', 'Submit Program Proposal & Bus Charter Quotation for Advisor Review', 'Protem Director', '2026-10-30', 'In Progress'),

    ('TSK-2610', 'PG-2026-05', 'Draft Linux USB Media Checklist & Lab Reservation Request', 'Program Director', '2026-11-18', 'In Progress'),
    ('TSK-2611', 'PG-2026-05', 'Obtain Club Advisor Approval on Budget Breakdown', 'Program Director', '2026-11-22', 'Pending');

INSERT INTO program_workspace_updates (group_id, author_id, author_name, message, attachment_name, posted_at) VALUES
    ('PG-2025-01', 'S68412', 'Izzat Syahmi (Session 24/25)',
     '2025 edition closed successfully with 118 participants and RM 4,000 sponsorship.',
     'PostMortem_TechFest_2025.pdf', '2025-12-06 16:40:00'),

    ('PG-2025-02', 'S68412', 'Aiman Hakim (Session 24/25)',
     'Archived tournament brackets and vendor list ready to be branched for the 2026 edition.',
     'GameDevCup_2025_Kit.zip', '2025-11-22 14:15:00'),

    ('PG-2026-01', 'S68904', 'Muhammad Haziq Danial bin Rosli',
     'Branched 2025 judging rubric and venue checklist from PG-2025-01; Mahyuddin Auditorium booking confirmed.',
     'Mahyuddin_Booking_Slip.pdf', '2026-10-20 11:15:00'),

    ('PG-2026-01', 'S69112', 'Siti Nurhaliza binti Kamal',
     'Petronas Digital confirmed RM 3,000 Platinum sponsorship tier plus 3 industry mentors.',
     'Sponsor_Confirmation_Letter.pdf', '2026-10-24 15:40:00'),

    ('PG-2026-02', 'S69408', 'Chong Wei Liang',
     'All lab team slots reached 100% capacity after registration opened.',
     'Lab3_SeatMap.png', '2026-10-26 09:20:00'),

    ('PG-2026-04', 'S68904', 'Muhammad Haziq Danial bin Rosli',
     'Uploaded bus transport quotation and emergency risk plan for Club Advisor inspection.',
     'Kenyir_Camp_Safety_Plan.pdf', '2026-10-27 10:10:00');

-- ----------------------------------------------------------------------------
-- 5. SEED PROGRAM_PROPOSALS (Advisor Review Queue & History)
-- ----------------------------------------------------------------------------
INSERT INTO program_proposals (
    program_id, submitted_by_id, submitted_by_name, submitted_at,
    decision_status, reviewed_by_id, reviewer_name, rejection_reason, reviewed_at
) VALUES
    ('PRG-2026-01', 'S68904', 'Muhammad Haziq Danial bin Rosli', '2026-10-10 14:00:00',
     'Approved', 'ADV-04', 'Dr. Ahmad Faizal bin Mahmud',
     'Approved by Club Advisor. Proceed with Student Affairs logistics confirmation.', '2026-10-12 09:30:00'),

    ('PRG-2026-02', 'S69408', 'Chong Wei Liang', '2026-10-13 10:20:00',
     'Approved', 'ADV-04', 'Dr. Ahmad Faizal bin Mahmud',
     'Approved by Club Advisor. Lab safety and isolated sandbox verified.', '2026-10-14 11:15:00'),

    ('PRG-2026-03', 'S68412', 'Nurul Aina Sofea binti Razak', '2026-10-15 09:45:00',
     'Approved', 'ADV-04', 'Dr. Ahmad Faizal bin Mahmud',
     'Approved by Club Advisor. Strong collaboration with FSKM industrial training coordinator.', '2026-10-16 16:00:00'),

    ('PRG-2026-04', 'S68904', 'Muhammad Haziq Danial bin Rosli', '2026-10-27 10:15:00',
     'Pending Advisor Approval', NULL, NULL, NULL, NULL),

    ('PRG-2026-05', 'S68519', 'Amirul Hakim bin Zulkifli', '2026-10-28 11:30:00',
     'Pending Advisor Approval', NULL, NULL, NULL, NULL);

-- ----------------------------------------------------------------------------
-- 6. SEED REGISTRATIONS (Strictly Consistent with programs.registered_count)
-- ----------------------------------------------------------------------------
INSERT INTO registrations (registration_id, program_id, user_id, status, registered_at) VALUES
    -- PRG-2026-01 (3 confirmed registrations out of 80 capacity)
    ('REG-1001', 'PRG-2026-01', 'S71502', 'Confirmed', '2026-10-22 10:05:00'),
    ('REG-1002', 'PRG-2026-01', 'S69112', 'Confirmed', '2026-10-22 11:20:00'),
    ('REG-1003', 'PRG-2026-01', 'S69408', 'Confirmed', '2026-10-23 09:15:00'),

    -- PRG-2026-02 (3 confirmed registrations out of 3 capacity -> FULL)
    ('REG-1004', 'PRG-2026-02', 'S68904', 'Confirmed', '2026-10-24 08:40:00'),
    ('REG-1005', 'PRG-2026-02', 'S69408', 'Confirmed', '2026-10-24 09:10:00'),
    ('REG-1006', 'PRG-2026-02', 'S71502', 'Confirmed', '2026-10-25 14:50:00'),

    -- PRG-2026-03 (2 confirmed registrations out of 100 capacity, including General Member S71230)
    ('REG-1007', 'PRG-2026-03', 'S71230', 'Confirmed', '2026-10-21 14:20:00'),
    ('REG-1008', 'PRG-2026-03', 'S71502', 'Confirmed', '2026-10-23 16:05:00');

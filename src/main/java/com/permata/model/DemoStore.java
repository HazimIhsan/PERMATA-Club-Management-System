package com.permata.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * In-memory mock repository for the 30% PERMATA Club Management System prototype.
 * Strictly accessed ONLY by Controller Servlets (never mutated or queried directly from JSP views).
 */
public class DemoStore {

    private static final DemoStore INSTANCE = new DemoStore();
    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Map<String, User> users = new LinkedHashMap<>();
    private final Map<String, RoleScope> roleScopes = new LinkedHashMap<>();
    private final Map<String, Program> programs = new LinkedHashMap<>();
    private final Map<String, ProgramGroup> programGroups = new LinkedHashMap<>();
    private final List<Registration> registrations = new ArrayList<>();
    private final List<DocumentRecord> documents = new ArrayList<>();
    private final Map<String, Sponsor> sponsors = new LinkedHashMap<>();

    private int seqCounter = 100;

    private DemoStore() {
        resetToDefaults();
    }

    public static DemoStore getInstance() {
        return INSTANCE;
    }

    public synchronized String nowTimestamp() {
        return LocalDateTime.now().format(TS_FMT);
    }

    public synchronized String todayDate() {
        return LocalDate.now().toString();
    }

    public synchronized void resetToDefaults() {
        users.clear();
        roleScopes.clear();
        programs.clear();
        programGroups.clear();
        registrations.clear();
        documents.clear();
        sponsors.clear();
        seqCounter = 100;

        seedUsersAndRoles();
        seedProgramsAndWorkspaces();
        seedRegistrations();
        seedDocuments();
        seedSponsors();
    }

    private void seedUsersAndRoles() {
        // 4 Official Preset Demo Accounts
        addUserWithScope(new User(
                "S68412", "Nurul Aina Sofea binti Razak", "admin.permata@ocean.umt.edu.my", "permata123",
                "FSKM — B.Comp.Sc. (Software Engineering)", RoleScope.ROLE_ADMIN,
                "Club President (High Committee)", "Global Club Scope (All Bureaus & RBAC)",
                "Approved", true
        ), "Global Club Scope", "All PERMATA Modules, Bureaus & RBAC", "2026/2027");

        addUserWithScope(new User(
                "S68904", "Muhammad Haziq Danial bin Rosli", "exco.permata@ocean.umt.edu.my", "permata123",
                "FSKM — B.Comp.Sc. (Software Engineering)", RoleScope.ROLE_EXCO,
                "Exco Programs & Technical Innovation", "Bureau of Programs + PG-2026-01 Workspace",
                "Approved", true
        ), "Bureau & Program Scope", "Bureau of Programs & PG-2026-01 (TechFest 2026)", "2026/2027");

        addUserWithScope(new User(
                "S71230", "Farah Nabila binti Roslan", "member.permata@ocean.umt.edu.my", "permata123",
                "FSKM — B.Comp.Sc. (Software Engineering)", RoleScope.ROLE_MEMBER,
                "Active General Member", "Member Self-Service & Program Registration",
                "Approved", true
        ), "Member Scope", "Program Directory & Personal Registrations", "2026/2027");

        addUserWithScope(new User(
                "UMT-ADV-04", "Dr. Ahmad Faizal bin Mahmud", "advisor.permata@umt.edu.my", "permata123",
                "FSKM — Senior Lecturer (Software Engineering)", RoleScope.ROLE_ADVISOR,
                "UMT Club Advisor (PERMATA)", "Advisory Endorsement, Proposals & Governance",
                "Approved", true
        ), "Advisory Oversight", "All Club Proposals, RBAC Endorsements & Reports", "2026/2027");

        // Additional Committee & Club Roster Records for realistic UC-01 table
        addUserWithScope(new User(
                "S68519", "Amirul Hakim bin Zulkifli", "s68519@ocean.umt.edu.my", "permata123",
                "FSKM — B.Comp.Sc. (Maritime Informatics)", RoleScope.ROLE_ADMIN,
                "Secretary General (High Committee)", "Global Secretariat & Archive Governance",
                "Approved", false
        ), "Global Club Scope", "Secretariat, Minutes & HEPA Documentation", "2026/2027");

        addUserWithScope(new User(
                "S69112", "Siti Nurhaliza binti Kamal", "s69112@ocean.umt.edu.my", "permata123",
                "FSKM — B.Comp.Sc. (Mobile Computing)", RoleScope.ROLE_EXCO,
                "Exco Sponsorship & External Relations", "CRM Sponsorship Directory & PG-2026-01",
                "Pending Advisor Approval", false
        ), "Bureau Scope", "Sponsorship CRM Directory & Corporate Outreach", "2026/2027");

        addUserWithScope(new User(
                "S69408", "Chong Wei Liang", "s69408@ocean.umt.edu.my", "permata123",
                "FSKM — B.Comp.Sc. (Software Engineering)", RoleScope.ROLE_EXCO,
                "Exco Multimedia & Publicity", "Program Scope: PG-2026-02 (CTF Bootcamp)",
                "Approved", false
        ), "Program Group Scope", "PG-2026-02 (CyberSecurity CTF Bootcamp)", "2026/2027");

        addUserWithScope(new User(
                "S71502", "Danish Irfan bin Azman", "s71502@ocean.umt.edu.my", "permata123",
                "FSKM — B.Comp.Sc. (Mobile Computing)", RoleScope.ROLE_MEMBER,
                "Active General Member", "Member Self-Service & Program Registration",
                "Approved", false
        ), "Member Scope", "Program Directory & Personal Registrations", "2026/2027");
    }

    private void addUserWithScope(User user, String scopeType, String scopeTarget, String session) {
        users.put(user.getUserId(), user);
        String rsId = "RS-" + user.getUserId();
        roleScopes.put(user.getUserId(), new RoleScope(
                rsId, user.getUserId(), user.getRoleCode(), user.getClubPosition(),
                scopeType, scopeTarget, session, user.getAdvisorApprovalStatus(), "2026-10-15 10:00"
        ));
    }

    private void seedProgramsAndWorkspaces() {
        // Past-Year Reference Program Groups (2025) for "Create Branch from Past Edition"
        ProgramGroup pg2025Tech = new ProgramGroup(
                "PG-2025-01", "PERMATA TechFest & Innovation Day 2025", "PRG-2025-01", 2025,
                null, null, "Izzat Syahmi (Session 24/25)", 100, "Archived Reference"
        );
        pg2025Tech.getRoleAssignments().add(new ProgramGroup.WorkspaceRoleAssignment(
                "S65110", "Izzat Syahmi (Alumni)", "Program Director", "Archived Reference Record"));
        pg2025Tech.getTasks().add(new ProgramGroup.WorkspaceTask(
                "TSK-2501", "Submit Post-Mortem Report & Financial Closure to HEPA", "Secretary", "2025-12-05", "Completed"));
        pg2025Tech.getUpdates().add(new ProgramGroup.WorkspaceUpdate(
                "2025-12-06 16:40", "Izzat Syahmi", "2025 edition closed with 118 participants and RM 4,000 sponsorship.", "PostMortem_TechFest_2025.pdf"));
        programGroups.put(pg2025Tech.getGroupId(), pg2025Tech);

        ProgramGroup pg2025Esports = new ProgramGroup(
                "PG-2025-02", "PERMATA E-Sports & GameDev Cup 2025", "PRG-2025-02", 2025,
                null, null, "Aiman Hakim (Session 24/25)", 100, "Archived Reference"
        );
        pg2025Esports.getRoleAssignments().add(new ProgramGroup.WorkspaceRoleAssignment(
                "S65420", "Aiman Hakim (Alumni)", "Tournament Director", "Archived Reference Record"));
        pg2025Esports.getTasks().add(new ProgramGroup.WorkspaceTask(
                "TSK-2502", "Archive Bracket Rules & Sponsor Deck for 2026 Committee", "Technical Lead", "2025-11-20", "Completed"));
        pg2025Esports.getUpdates().add(new ProgramGroup.WorkspaceUpdate(
                "2025-11-22 14:15", "Aiman Hakim", "Ready to be branched for the 2026 annual edition.", "GameDevCup_2025_Kit.zip"));
        programGroups.put(pg2025Esports.getGroupId(), pg2025Esports);

        // Active 2026 Workspace 1 (Branched from PG-2025-01)
        ProgramGroup pg2026Tech = new ProgramGroup(
                "PG-2026-01", "PERMATA TechFest & AI Hackathon 2026", "PRG-2026-01", 2026,
                "PG-2025-01", "PERMATA TechFest & Innovation Day 2025 (PG-2025-01)",
                "Muhammad Haziq Danial", 75, "Active Workspace"
        );
        pg2026Tech.getRoleAssignments().add(new ProgramGroup.WorkspaceRoleAssignment(
                "S68904", "Muhammad Haziq Danial", "Program Director", "Full Workspace, Tasks & Proposal Scope"));
        pg2026Tech.getRoleAssignments().add(new ProgramGroup.WorkspaceRoleAssignment(
                "S68519", "Amirul Hakim", "Program Secretary", "Proposal, HEPA Letters & Minutes Scope"));
        pg2026Tech.getRoleAssignments().add(new ProgramGroup.WorkspaceRoleAssignment(
                "S69112", "Siti Nurhaliza", "Sponsorship Lead", "Sponsor Pitch Deck & Budget Scope"));
        pg2026Tech.getRoleAssignments().add(new ProgramGroup.WorkspaceRoleAssignment(
                "S69408", "Chong Wei Liang", "Multimedia & Technical Lead", "Banner Assets, AV & Registration QR Scope"));

        pg2026Tech.getTasks().add(new ProgramGroup.WorkspaceTask(
                "TSK-2601", "Finalize Kertas Kerja & Advisor Endorsement", "Program Secretary", "2026-10-10", "Completed"));
        pg2026Tech.getTasks().add(new ProgramGroup.WorkspaceTask(
                "TSK-2602", "Confirm Auditorium Mahyuddin Booking & Wi-Fi Upgrade", "Program Director", "2026-10-25", "Completed"));
        pg2026Tech.getTasks().add(new ProgramGroup.WorkspaceTask(
                "TSK-2603", "Lock Platinum Judge Panel with Petronas Digital", "Sponsorship Lead", "2026-11-02", "In Progress"));
        pg2026Tech.getTasks().add(new ProgramGroup.WorkspaceTask(
                "TSK-2604", "Publish Participant Briefing Pack & Merchandise List", "Multimedia & Technical Lead", "2026-11-08", "In Progress"));

        pg2026Tech.getUpdates().add(new ProgramGroup.WorkspaceUpdate(
                "2026-10-20 11:15", "Muhammad Haziq Danial",
                "Branched 2025 rubric & venue checklist; Auditorium Mahyuddin confirmed by UMT PPH.",
                "Mahyuddin_Booking_Slip.pdf"));
        pg2026Tech.getUpdates().add(new ProgramGroup.WorkspaceUpdate(
                "2026-10-24 15:40", "Siti Nurhaliza",
                "Petronas Digital confirmed RM 3,000 Platinum tier + 3 industry mentors.",
                "Sponsor_Confirmation_Letter.pdf"));
        programGroups.put(pg2026Tech.getGroupId(), pg2026Tech);

        // Active 2026 Workspace 2
        ProgramGroup pg2026Ctf = new ProgramGroup(
                "PG-2026-02", "UMT CyberSecurity CTF Bootcamp 2026", "PRG-2026-02", 2026,
                null, null, "Chong Wei Liang", 90, "Active Workspace"
        );
        pg2026Ctf.getRoleAssignments().add(new ProgramGroup.WorkspaceRoleAssignment(
                "S69408", "Chong Wei Liang", "Program Director", "Full Workspace & Lab Infrastructure Scope"));
        pg2026Ctf.getRoleAssignments().add(new ProgramGroup.WorkspaceRoleAssignment(
                "S68904", "Muhammad Haziq Danial", "Challenge Architect", "CTF Docker Images & Scoring Server Scope"));
        pg2026Ctf.getTasks().add(new ProgramGroup.WorkspaceTask(
                "TSK-2605", "Deploy Local CTFd Sandbox in Makmal Komputer 3", "Challenge Architect", "2026-10-28", "Completed"));
        pg2026Ctf.getTasks().add(new ProgramGroup.WorkspaceTask(
                "TSK-2606", "Prepare 40 Lab Workstations & Attendance Roster", "Program Director", "2026-11-03", "In Progress"));
        pg2026Ctf.getUpdates().add(new ProgramGroup.WorkspaceUpdate(
                "2026-10-26 09:20", "Chong Wei Liang", "All 40 lab seats filled within 48 hours of registration launch.", "Lab3_SeatMap.png"));
        programGroups.put(pg2026Ctf.getGroupId(), pg2026Ctf);

        // Active 2026 Workspace 3
        ProgramGroup pg2026Career = new ProgramGroup(
                "PG-2026-03", "PERMATA Industry Career Talk & Resume Clinic 2026", "PRG-2026-03", 2026,
                null, null, "Nurul Aina Sofea", 60, "Active Workspace"
        );
        pg2026Career.getRoleAssignments().add(new ProgramGroup.WorkspaceRoleAssignment(
                "S68412", "Nurul Aina Sofea", "Program Director", "Full Workspace & Speaker Liaison Scope"));
        pg2026Career.getTasks().add(new ProgramGroup.WorkspaceTask(
                "TSK-2607", "Confirm RunCloud & MDEC Alumni Panelists", "Program Director", "2026-11-05", "Completed"));
        pg2026Career.getTasks().add(new ProgramGroup.WorkspaceTask(
                "TSK-2608", "Collect Student CV Submissions for 1-on-1 Review", "Protocol Lead", "2026-11-15", "Pending"));
        programGroups.put(pg2026Career.getGroupId(), pg2026Career);

        // Pending Approval Workspace 4
        ProgramGroup pg2026Camp = new ProgramGroup(
                "PG-2026-04", "PERMATA Coding Camp: Kembara Komputasi Kenyir", "PRG-2026-04", 2026,
                null, null, "Muhammad Haziq Danial", 25, "Awaiting Advisor Approval"
        );
        pg2026Camp.getRoleAssignments().add(new ProgramGroup.WorkspaceRoleAssignment(
                "S68904", "Muhammad Haziq Danial", "Protem Director", "Draft Proposal & Safety Plan Scope"));
        pg2026Camp.getTasks().add(new ProgramGroup.WorkspaceTask(
                "TSK-2609", "Submit Kertas Kerja & UMT Bus Transport Quotation for Advisor Review", "Protem Director", "2026-10-30", "In Progress"));
        programGroups.put(pg2026Camp.getGroupId(), pg2026Camp);

        // Programs
        programs.put("PRG-2026-01", new Program(
                "PRG-2026-01", "PERMATA TechFest & AI Hackathon 2026", 2026,
                "2026-11-14", "08:30 AM - 05:30 PM", "Auditorium Mahyuddin, UMT",
                "Foster applied AI and software engineering problem-solving among FSKM students with industry mentorship.",
                4500.00, 120, 94, true, "PG-2025-01", "PG-2026-01",
                "Approved", "Approved by Dr. Ahmad Faizal. Proceed with HEPA logistics confirmation.",
                true, "Muhammad Haziq Danial"
        ));

        programs.put("PRG-2026-02", new Program(
                "PRG-2026-02", "UMT CyberSecurity Capture-The-Flag (CTF) Bootcamp", 2026,
                "2026-11-07", "09:00 AM - 04:30 PM", "Makmal Komputer 3, FSKM UMT",
                "Hands-on web exploitation, network forensics, and defensive Linux hardening workshop capped at 40 lab seats.",
                1200.00, 40, 40, false, null, "PG-2026-02",
                "Approved", "Approved. Lab safety & isolated sandbox verified.",
                true, "Chong Wei Liang"
        ));

        programs.put("PRG-2026-03", new Program(
                "PRG-2026-03", "PERMATA Industry Career Talk & Resume Clinic 2026", 2026,
                "2026-11-21", "02:00 PM - 05:00 PM", "Dewan Sultan Mizan, UMT",
                "Prepare final-year and internship-bound computing students with technical interview simulations and portfolio reviews.",
                1800.00, 150, 58, false, null, "PG-2026-03",
                "Approved", "Approved. Great collaboration with FSKM industrial training coordinator.",
                true, "Nurul Aina Sofea"
        ));

        programs.put("PRG-2026-04", new Program(
                "PRG-2026-04", "PERMATA Coding Camp: Kembara Komputasi Kenyir", 2026,
                "2026-12-05", "08:00 AM - 06:00 PM", "Stesen Penyelidikan Alami Kenyir, UMT",
                "2-day peer mentoring retreat and IoT environmental sensor prototyping camp for Year 1 & Year 2 PERMATA members.",
                3600.00, 60, 0, false, null, "PG-2026-04",
                "Pending Advisor Approval", "Awaiting Club Advisor review of transport & risk assessment.",
                false, "Muhammad Haziq Danial"
        ));

        programs.put("PRG-2025-01", new Program(
                "PRG-2025-01", "PERMATA TechFest & Innovation Day 2025 (Past Edition)", 2025,
                "2025-11-16", "08:30 AM - 05:00 PM", "Auditorium Mahyuddin, UMT",
                "Annual flagship FSKM computing showcase and student project exhibition (2025 archived reference).",
                4000.00, 120, 118, true, null, "PG-2025-01",
                "Approved", "Completed & archived for annual continuity.",
                false, "Izzat Syahmi (Session 24/25)"
        ));
    }

    private void seedRegistrations() {
        // Default registration for Preset General Member (S71230 - Farah Nabila) on PRG-2026-03
        registrations.add(new Registration(
                "REG-1001", "PRG-2026-03", "PERMATA Industry Career Talk & Resume Clinic 2026",
                "S71230", "Farah Nabila binti Roslan", "2026-10-21 14:20", "Confirmed"
        ));
        registrations.add(new Registration(
                "REG-1002", "PRG-2026-01", "PERMATA TechFest & AI Hackathon 2026",
                "S71502", "Danish Irfan bin Azman", "2026-10-22 10:05", "Confirmed"
        ));
    }

    private void seedDocuments() {
        documents.add(new DocumentRecord(
                "DOC-2026-01", "Kertas Kerja PERMATA TechFest & AI Hackathon 2026",
                "Proposal (Kertas Kerja)", 2026, "PERMATA TechFest & AI Hackathon 2026",
                "Kertas_Kerja_TechFest_2026_Approved.pdf", "2.1 MB",
                "Amirul Hakim (Secretary)", "2026-10-09", "Approved",
                "Endorsed by Dr. Ahmad Faizal & submitted to Pejabat HEPA UMT."
        ));
        documents.add(new DocumentRecord(
                "DOC-2026-02", "Kertas Kerja Kembara Komputasi Kenyir 2026 (Draft v1)",
                "Proposal (Kertas Kerja)", 2026, "PERMATA Coding Camp: Kembara Komputasi Kenyir",
                "Proposal_Kembara_Kenyir_2026_v1.pdf", "1.6 MB",
                "Muhammad Haziq Danial", "2026-10-25", "Pending Advisor Review",
                "Includes itemised RM 3,600 budget, bus charter request, and emergency SOP."
        ));
        documents.add(new DocumentRecord(
                "DOC-2026-03", "PERMATA Executive Committee Meeting Minutes #04 (Session 26/27)",
                "Meeting Minutes", 2026, "General Club Governance",
                "Minit_Mesyuarat_PERMATA_Bil04_2026.pdf", "640 KB",
                "Amirul Hakim (Secretary)", "2026-10-18", "Approved",
                "Recorded committee task delegation for November academic workshops."
        ));
        documents.add(new DocumentRecord(
                "DOC-2026-04", "Corporate Sponsorship Tier Deck & Official Cover Letter 2026",
                "Official Letter", 2026, "PERMATA TechFest & AI Hackathon 2026",
                "PERMATA_Sponsorship_Kit_2026.pdf", "3.4 MB",
                "Siti Nurhaliza", "2026-10-12", "Approved",
                "Standard Platinum/Gold/Silver benefits package signed by Club Advisor."
        ));
        documents.add(new DocumentRecord(
                "DOC-2025-01", "Post-Mortem & Impact Report: PERMATA TechFest 2025",
                "Post-Mortem Report", 2025, "PERMATA TechFest & Innovation Day 2025",
                "Laporan_PostMortem_TechFest_2025.pdf", "4.2 MB",
                "Izzat Syahmi (Session 24/25)", "2025-12-05", "Archived",
                "Reference report linked to PG-2025-01; documents lessons learned and vendor contacts."
        ));
        documents.add(new DocumentRecord(
                "DOC-2024-01", "PERMATA Annual Financial Statement & Audit Summary 2024/2025",
                "Financial Statement", 2024, "General Club Governance",
                "Penyata_Kewangan_PERMATA_2024.xlsx", "510 KB",
                "Treasurer Session 24/25", "2024-12-19", "Archived",
                "Audited club ledger handover archive for multi-year institutional continuity."
        ));
    }

    private void seedSponsors() {
        sponsors.put("SPN-01", new Sponsor(
                "SPN-01", "Petronas Digital Sdn. Bhd.", "Energy & Enterprise Tech", "Platinum",
                "Encik Kamarul Ariffin", "kamarul.ariffin@petronas.mock.my", "+603-2331-8800",
                3000.00, "RM 3,000 cash grant + 3 AI Hackathon industry judges",
                "Confirmed", "PERMATA TechFest & AI Hackathon 2026", "2026-10-24"
        ));
        sponsors.put("SPN-02", new Sponsor(
                "SPN-02", "RunCloud Sdn. Bhd.", "Cloud & DevOps SaaS", "Gold",
                "Puan Nadia Syafiqah", "community@runcloud.mock.io", "+603-8322-4190",
                1500.00, "RM 1,500 sponsorship + Cloud credits & Career Talk speaker",
                "Active Partner", "PERMATA Industry Career Talk & Resume Clinic 2026", "2026-10-20"
        ));
        sponsors.put("SPN-03", new Sponsor(
                "SPN-03", "TM One Terengganu Regional Office", "Telecommunications & Cloud", "Gold",
                "Encik Hafizuddin Omar", "hafiz.omar@tmone.mock.com.my", "+609-622-9100",
                1200.00, "CTF prize pool co-sponsor & cybersecurity career booth",
                "Confirmed", "UMT CyberSecurity CTF Bootcamp", "2026-10-16"
        ));
        sponsors.put("SPN-04", new Sponsor(
                "SPN-04", "MDEC Premier Digital Tech Institution (PDTI)", "Government Tech Agency", "Silver",
                "Cik Liyana Zahirah", "campus.outreach@mdec.mock.my", "+603-8320-1800",
                800.00, "Workshop speaker honorarium & digital certificates",
                "Contacted", "PERMATA Coding Camp: Kembara Komputasi Kenyir", "2026-10-25"
        ));
        sponsors.put("SPN-05", new Sponsor(
                "SPN-05", "Kopi Mesin Kuala Nerus", "Local F&B Partner (Kuala Nerus)", "In-Kind",
                "Encik Syafiqaiman", "events@kopimesinkn.mock.my", "+609-667-2211",
                450.00, "120 refresh voucher coupons & committee beverage pack (In-Kind value RM 450)",
                "Confirmed", "PERMATA TechFest & AI Hackathon 2026", "2026-10-22"
        ));
        sponsors.put("SPN-06", new Sponsor(
                "SPN-06", "CelcomDigi Campus East Coast", "Telecommunications", "Silver",
                "Encik Raymond Tan", "eastcoast.campus@celcomdigi.mock.my", "+609-631-5500",
                1000.00, "2025 TechFest sponsor — due for 2026 Q4 follow-up pitch",
                "Past Sponsor", "PERMATA TechFest & Innovation Day 2025", "2025-10-30"
        ));
    }

    // ==================== AUTH & USER QUERIES ====================

    public synchronized List<User> getAllUsers() {
        return new ArrayList<>(users.values());
    }

    public synchronized List<User> getPresetDemoUsers() {
        List<User> presets = new ArrayList<>();
        for (User u : users.values()) {
            if (u.isPresetDemoAccount()) {
                presets.add(u);
            }
        }
        return presets;
    }

    public synchronized User findUserByIdOrEmail(String identifier) {
        if (identifier == null || identifier.trim().isEmpty()) {
            return null;
        }
        String key = identifier.trim();
        for (User u : users.values()) {
            if (u.getUserId().equalsIgnoreCase(key) || u.getEmail().equalsIgnoreCase(key)) {
                return u;
            }
        }
        return null;
    }

    public synchronized User findPresetUserByRole(String roleCode) {
        for (User u : users.values()) {
            if (u.isPresetDemoAccount() && u.getRoleCode().equalsIgnoreCase(roleCode)) {
                return u;
            }
        }
        return users.values().iterator().next();
    }

    // ==================== UC-01: RBAC OPERATIONS ====================

    public synchronized List<RoleScope> getAllRoleScopes() {
        return new ArrayList<>(roleScopes.values());
    }

    public synchronized RoleScope getRoleScopeForUser(String userId) {
        return roleScopes.get(userId);
    }

    public synchronized boolean updateUserRoleAndScope(String userId, String newRoleCode,
                                                       String positionTitle, String scopeType,
                                                       String scopeTarget, String academicSession) {
        User user = users.get(userId);
        if (user == null) {
            return false;
        }
        user.setRoleCode(newRoleCode);
        if (positionTitle != null && !positionTitle.trim().isEmpty()) {
            user.setClubPosition(positionTitle.trim());
        }
        String cleanScopeType = (scopeType == null || scopeType.trim().isEmpty()) ? "Bureau Scope" : scopeType.trim();
        String cleanScopeTarget = (scopeTarget == null || scopeTarget.trim().isEmpty()) ? "General Club Assignment" : scopeTarget.trim();
        user.setScopeSummary(cleanScopeType + ": " + cleanScopeTarget);
        user.setAdvisorApprovalStatus("Pending Advisor Approval");

        RoleScope rs = roleScopes.get(userId);
        if (rs == null) {
            rs = new RoleScope("RS-" + userId, userId, newRoleCode, user.getClubPosition(),
                    cleanScopeType, cleanScopeTarget, academicSession, "Pending Advisor Approval", nowTimestamp());
            roleScopes.put(userId, rs);
        } else {
            rs.setRoleCode(newRoleCode);
            rs.setPositionTitle(user.getClubPosition());
            rs.setScopeType(cleanScopeType);
            rs.setScopeTarget(cleanScopeTarget);
            if (academicSession != null && !academicSession.trim().isEmpty()) {
                rs.setAcademicSession(academicSession.trim());
            }
            rs.setAdvisorApprovalStatus("Pending Advisor Approval");
            rs.setUpdatedAt(nowTimestamp());
        }
        return true;
    }

    public synchronized boolean updateRbacAdvisorDecision(String userId, String decisionStatus) {
        User user = users.get(userId);
        RoleScope rs = roleScopes.get(userId);
        if (user == null || rs == null) {
            return false;
        }
        user.setAdvisorApprovalStatus(decisionStatus);
        rs.setAdvisorApprovalStatus(decisionStatus);
        rs.setUpdatedAt(nowTimestamp());
        return true;
    }

    // ==================== UC-02: PROGRAMS & WORKSPACES ====================

    public synchronized List<Program> getAllPrograms() {
        return new ArrayList<>(programs.values());
    }

    public synchronized List<Program> getActive2026Programs() {
        List<Program> list = new ArrayList<>();
        for (Program p : programs.values()) {
            if (p.getEditionYear() >= 2026) {
                list.add(p);
            }
        }
        return list;
    }

    public synchronized List<Program> getRegistrablePrograms() {
        List<Program> list = new ArrayList<>();
        for (Program p : programs.values()) {
            if ("Approved".equalsIgnoreCase(p.getApprovalStatus()) && p.getEditionYear() >= 2026) {
                list.add(p);
            }
        }
        return list;
    }

    public synchronized Program getProgramById(String programId) {
        return programs.get(programId);
    }

    public synchronized List<ProgramGroup> getAllProgramGroups() {
        return new ArrayList<>(programGroups.values());
    }

    public synchronized List<ProgramGroup> getPastProgramGroups() {
        List<ProgramGroup> past = new ArrayList<>();
        for (ProgramGroup pg : programGroups.values()) {
            if (pg.getEditionYear() < 2026) {
                past.add(pg);
            }
        }
        return past;
    }

    public synchronized ProgramGroup getProgramGroupById(String groupId) {
        return programGroups.get(groupId);
    }

    public synchronized Program createProgramProposal(String title, String date, String time, String venue,
                                                      String objectives, double budgetRm, int capacity,
                                                      boolean repeatingAnnual, String priorGroupId, User creator) {
        seqCounter++;
        String prgId = "PRG-2026-" + seqCounter;
        String grpId = "PG-2026-" + seqCounter;

        String branchedLabel = null;
        if (repeatingAnnual && priorGroupId != null && !priorGroupId.trim().isEmpty()) {
            ProgramGroup prior = programGroups.get(priorGroupId.trim());
            if (prior != null) {
                branchedLabel = prior.getGroupName() + " (" + prior.getGroupId() + ")";
            }
        } else {
            priorGroupId = null;
        }

        ProgramGroup group = new ProgramGroup(
                grpId, title, prgId, 2026, priorGroupId, branchedLabel,
                creator.getFullName(), 20, "Awaiting Advisor Approval"
        );
        group.getRoleAssignments().add(new ProgramGroup.WorkspaceRoleAssignment(
                creator.getUserId(), creator.getFullName(), "Program Director", "Full Workspace & Proposal Edit Scope"
        ));
        group.getTasks().add(new ProgramGroup.WorkspaceTask(
                "TSK-" + seqCounter + "A", "Obtain UMT Club Advisor Proposal Approval", "Program Director", date, "In Progress"
        ));
        if (branchedLabel != null) {
            group.getUpdates().add(new ProgramGroup.WorkspaceUpdate(
                    nowTimestamp(), creator.getFullName(),
                    "Initialized workspace as annual branch referencing " + branchedLabel + ".",
                    "Prior_Edition_Reference_Link"
            ));
        } else {
            group.getUpdates().add(new ProgramGroup.WorkspaceUpdate(
                    nowTimestamp(), creator.getFullName(),
                    "Created new Program Group workspace and submitted proposal for Advisor review.",
                    "Draft_Kertas_Kerja.pdf"
            ));
        }
        programGroups.put(grpId, group);

        Program program = new Program(
                prgId, title, 2026, date,
                (time == null || time.isEmpty()) ? "09:00 AM - 05:00 PM" : time,
                venue, objectives, budgetRm, capacity, 0,
                repeatingAnnual, priorGroupId, grpId,
                "Pending Advisor Approval", "Submitted to UMT Club Advisor for review.",
                false, creator.getFullName()
        );
        programs.put(prgId, program);
        return program;
    }

    public synchronized ProgramGroup branchFromPastEdition(String priorGroupId, String newEditionTitle, User actor) {
        ProgramGroup prior = programGroups.get(priorGroupId);
        if (prior == null) {
            return null;
        }
        seqCounter++;
        String prgId = "PRG-2026-" + seqCounter;
        String grpId = "PG-2026-" + seqCounter;
        String title = (newEditionTitle != null && !newEditionTitle.trim().isEmpty())
                ? newEditionTitle.trim()
                : prior.getGroupName().replace("2025", "2026") + " (2026 Branch)";

        String branchLabel = prior.getGroupName() + " (" + prior.getGroupId() + ")";
        ProgramGroup branched = new ProgramGroup(
                grpId, title, prgId, 2026, prior.getGroupId(), branchLabel,
                actor.getFullName(), 35, "Active Workspace (Branched)"
        );
        branched.getRoleAssignments().add(new ProgramGroup.WorkspaceRoleAssignment(
                actor.getUserId(), actor.getFullName(), "Program Director (2026)", "Full Workspace & Inherited Archives Scope"
        ));
        branched.getTasks().add(new ProgramGroup.WorkspaceTask(
                "TSK-" + seqCounter + "1", "Review 2025 Post-Mortem & Update 2026 Budget", "Program Director (2026)", "2026-11-12", "Completed"
        ));
        branched.getTasks().add(new ProgramGroup.WorkspaceTask(
                "TSK-" + seqCounter + "2", "Submit Updated 2026 Kertas Kerja to Club Advisor", "Program Secretary", "2026-11-18", "In Progress"
        ));
        branched.getUpdates().add(new ProgramGroup.WorkspaceUpdate(
                nowTimestamp(), actor.getFullName(),
                "Branched from " + branchLabel + ". Past documents, post-mortem notes, and sponsor contacts linked.",
                "Linked_Archive_" + prior.getGroupId() + ".pdf"
        ));
        branched.recalculateProgress();
        programGroups.put(grpId, branched);

        Program program = new Program(
                prgId, title, 2026, "2026-12-12", "09:00 AM - 05:00 PM",
                "Dewan Sultan Mizan / FSKM UMT",
                "Annual 2026 continuation branched from " + branchLabel + " to preserve institutional memory.",
                3500.00, 100, 0, true, prior.getGroupId(), grpId,
                "Pending Advisor Approval", "Annual branch created — awaiting Advisor endorsement.",
                false, actor.getFullName()
        );
        programs.put(prgId, program);
        return branched;
    }

    public synchronized boolean reviewProgramProposal(String programId, boolean approved, String feedback) {
        Program p = programs.get(programId);
        if (p == null) {
            return false;
        }
        if (approved) {
            p.setApprovalStatus("Approved");
            p.setRegistrationOpen(true);
            p.setAdvisorFeedback((feedback == null || feedback.trim().isEmpty())
                    ? "Approved by UMT Club Advisor (mock)." : feedback.trim());
        } else {
            p.setApprovalStatus("Rejected");
            p.setRegistrationOpen(false);
            p.setAdvisorFeedback((feedback == null || feedback.trim().isEmpty())
                    ? "Revision requested by Club Advisor: Please refine budget breakdown." : feedback.trim());
        }
        ProgramGroup pg = programGroups.get(p.getProgramGroupId());
        if (pg != null) {
            pg.setWorkspaceStatus(approved ? "Active Workspace" : "Revision Required");
        }
        return true;
    }

    public synchronized boolean addWorkspaceRole(String groupId, String memberId, String programRole, String permissionScope) {
        ProgramGroup pg = programGroups.get(groupId);
        User member = users.get(memberId);
        if (pg == null || member == null) {
            return false;
        }
        pg.getRoleAssignments().add(new ProgramGroup.WorkspaceRoleAssignment(
                member.getUserId(), member.getFullName(), programRole, permissionScope
        ));
        return true;
    }

    public synchronized boolean addWorkspaceTask(String groupId, String taskTitle, String assignedRole, String dueDate) {
        ProgramGroup pg = programGroups.get(groupId);
        if (pg == null) {
            return false;
        }
        seqCounter++;
        pg.getTasks().add(new ProgramGroup.WorkspaceTask(
                "TSK-" + seqCounter, taskTitle, assignedRole, dueDate, "In Progress"
        ));
        pg.recalculateProgress();
        return true;
    }

    public synchronized boolean addWorkspaceUpdate(String groupId, String authorName, String message, String attachmentName) {
        ProgramGroup pg = programGroups.get(groupId);
        if (pg == null) {
            return false;
        }
        pg.getUpdates().add(0, new ProgramGroup.WorkspaceUpdate(
                nowTimestamp(), authorName, message,
                (attachmentName == null || attachmentName.trim().isEmpty()) ? "No attachment" : attachmentName.trim()
        ));
        return true;
    }

    // ==================== UC-03: PROGRAM REGISTRATION ====================

    public synchronized List<Registration> getRegistrationsForUser(String userId) {
        List<Registration> result = new ArrayList<>();
        for (Registration r : registrations) {
            if (r.getUserId().equalsIgnoreCase(userId) && "Confirmed".equalsIgnoreCase(r.getStatus())) {
                result.add(r);
            }
        }
        return result;
    }

    public synchronized Map<String, Boolean> getRegisteredProgramMapForUser(String userId) {
        Map<String, Boolean> map = new LinkedHashMap<>();
        for (Registration r : registrations) {
            if (r.getUserId().equalsIgnoreCase(userId) && "Confirmed".equalsIgnoreCase(r.getStatus())) {
                map.put(r.getProgramId(), Boolean.TRUE);
            }
        }
        return map;
    }

    public synchronized boolean isUserRegistered(String userId, String programId) {
        for (Registration r : registrations) {
            if (r.getUserId().equalsIgnoreCase(userId)
                    && r.getProgramId().equalsIgnoreCase(programId)
                    && "Confirmed".equalsIgnoreCase(r.getStatus())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Executes the UC-03 Activity Diagram registration check:
     * returns "ALREADY_REGISTERED", "NO_SLOTS", "NOT_FOUND", or "CONFIRMED".
     */
    public synchronized String registerUserForProgram(User user, String programId) {
        Program p = programs.get(programId);
        if (p == null || !"Approved".equalsIgnoreCase(p.getApprovalStatus())) {
            return "NOT_FOUND";
        }
        if (isUserRegistered(user.getUserId(), programId)) {
            return "ALREADY_REGISTERED";
        }
        if (p.getAvailableSlots() <= 0) {
            return "NO_SLOTS";
        }
        seqCounter++;
        p.setRegisteredCount(p.getRegisteredCount() + 1);
        registrations.add(0, new Registration(
                "REG-" + seqCounter, p.getProgramId(), p.getTitle(),
                user.getUserId(), user.getFullName(), nowTimestamp(), "Confirmed"
        ));
        return "CONFIRMED";
    }

    public synchronized boolean cancelRegistration(String userId, String programId) {
        Program p = programs.get(programId);
        for (Registration r : registrations) {
            if (r.getUserId().equalsIgnoreCase(userId)
                    && r.getProgramId().equalsIgnoreCase(programId)
                    && "Confirmed".equalsIgnoreCase(r.getStatus())) {
                r.setStatus("Cancelled");
                if (p != null && p.getRegisteredCount() > 0) {
                    p.setRegisteredCount(p.getRegisteredCount() - 1);
                }
                return true;
            }
        }
        return false;
    }

    // ==================== UC-04: DOCUMENTATION & PROPOSALS ====================

    public synchronized List<DocumentRecord> getAllDocuments() {
        return new ArrayList<>(documents);
    }

    public synchronized List<DocumentRecord> searchDocuments(String keyword, String docType, String yearStr) {
        List<DocumentRecord> filtered = new ArrayList<>();
        String kw = (keyword == null) ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        String type = (docType == null || "ALL".equalsIgnoreCase(docType)) ? "" : docType.trim();
        Integer yearFilter = null;
        if (yearStr != null && !yearStr.trim().isEmpty() && !"ALL".equalsIgnoreCase(yearStr.trim())) {
            try {
                yearFilter = Integer.parseInt(yearStr.trim());
            } catch (NumberFormatException ignored) {
            }
        }

        for (DocumentRecord d : documents) {
            if (!kw.isEmpty()) {
                boolean matchKw = d.getTitle().toLowerCase(Locale.ROOT).contains(kw)
                        || d.getProgramTitle().toLowerCase(Locale.ROOT).contains(kw)
                        || d.getDocId().toLowerCase(Locale.ROOT).contains(kw)
                        || d.getFileName().toLowerCase(Locale.ROOT).contains(kw)
                        || d.getUploadedBy().toLowerCase(Locale.ROOT).contains(kw);
                if (!matchKw) {
                    continue;
                }
            }
            if (!type.isEmpty() && !d.getDocType().equalsIgnoreCase(type)) {
                continue;
            }
            if (yearFilter != null && d.getYear() != yearFilter) {
                continue;
            }
            filtered.add(d);
        }
        return filtered;
    }

    public synchronized DocumentRecord findDocumentById(String docId) {
        if (docId == null) {
            return null;
        }
        for (DocumentRecord d : documents) {
            if (d.getDocId().equalsIgnoreCase(docId.trim())) {
                return d;
            }
        }
        return null;
    }

    public synchronized DocumentRecord addDocument(String title, String docType, int year,
                                                   String programTitle, String fileName,
                                                   String summaryNotes, User uploader) {
        seqCounter++;
        String id = "DOC-" + year + "-" + seqCounter;
        String safeFile = (fileName == null || fileName.trim().isEmpty())
                ? title.replaceAll("[^a-zA-Z0-9]+", "_") + ".pdf"
                : fileName.trim();
        String status = "Proposal (Kertas Kerja)".equalsIgnoreCase(docType)
                ? "Pending Advisor Review"
                : "Approved";
        DocumentRecord record = new DocumentRecord(
                id, title, docType, year, programTitle, safeFile, "1.4 MB (mock)",
                uploader.getFullName(), todayDate(), status, summaryNotes
        );
        documents.add(0, record);
        return record;
    }

    // ==================== UC-05: SPONSORSHIP CRM ====================

    public synchronized List<Sponsor> getAllSponsors() {
        return new ArrayList<>(sponsors.values());
    }

    public synchronized Sponsor findSponsorById(String sponsorId) {
        if (sponsorId == null) {
            return null;
        }
        return sponsors.get(sponsorId.trim());
    }

    public synchronized List<Sponsor> querySponsors(String keyword, String statusFilter, String sortBy) {
        List<Sponsor> list = new ArrayList<>();
        String kw = (keyword == null) ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        String st = (statusFilter == null || "ALL".equalsIgnoreCase(statusFilter)) ? "" : statusFilter.trim();

        for (Sponsor s : sponsors.values()) {
            if (!kw.isEmpty()) {
                boolean match = s.getCompanyName().toLowerCase(Locale.ROOT).contains(kw)
                        || s.getIndustry().toLowerCase(Locale.ROOT).contains(kw)
                        || s.getContactPerson().toLowerCase(Locale.ROOT).contains(kw)
                        || s.getTier().toLowerCase(Locale.ROOT).contains(kw)
                        || s.getLinkedProgram().toLowerCase(Locale.ROOT).contains(kw);
                if (!match) {
                    continue;
                }
            }
            if (!st.isEmpty() && !s.getStatus().equalsIgnoreCase(st)) {
                continue;
            }
            list.add(s);
        }

        String sort = (sortBy == null) ? "name" : sortBy.trim().toLowerCase(Locale.ROOT);
        switch (sort) {
            case "amount_desc":
                list.sort(Comparator.comparingDouble(Sponsor::getContributionRm).reversed());
                break;
            case "recent":
                list.sort(Comparator.comparing(Sponsor::getLastContacted).reversed());
                break;
            case "tier":
                list.sort(Comparator.comparingInt(DemoStore::tierRank).thenComparing(Sponsor::getCompanyName));
                break;
            case "name":
            default:
                list.sort(Comparator.comparing(Sponsor::getCompanyName, String.CASE_INSENSITIVE_ORDER));
                break;
        }
        return list;
    }

    private static int tierRank(Sponsor s) {
        if (s == null || s.getTier() == null) {
            return 9;
        }
        switch (s.getTier()) {
            case "Platinum":
                return 1;
            case "Gold":
                return 2;
            case "Silver":
                return 3;
            case "In-Kind":
                return 4;
            default:
                return 5;
        }
    }

    public synchronized Sponsor saveOrUpdateSponsor(String sponsorId, String companyName, String industry,
                                                    String tier, String contactPerson, String contactEmail,
                                                    String contactPhone, double contributionRm,
                                                    String contributionNotes, String status, String linkedProgram) {
        String id = sponsorId;
        if (id == null || id.trim().isEmpty() || !sponsors.containsKey(id.trim())) {
            seqCounter++;
            id = "SPN-" + seqCounter;
        } else {
            id = id.trim();
        }
        Sponsor sponsor = new Sponsor(
                id, companyName, industry, tier, contactPerson, contactEmail, contactPhone,
                contributionRm, contributionNotes, status, linkedProgram, todayDate()
        );
        sponsors.put(id, sponsor);
        return sponsor;
    }
}

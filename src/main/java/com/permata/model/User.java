package com.permata.model;

import java.io.Serializable;

/**
 * Plain JavaBean representing a PERMATA club member, committee officer, or Club Advisor.
 */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private String userId;
    private String fullName;
    private String email;
    private String password;
    private String facultyProgram;
    private String roleCode;
    private String roleLabel;
    private String clubPosition;
    private String scopeSummary;
    private String advisorApprovalStatus;
    private boolean presetDemoAccount;

    public User() {
    }

    public User(String userId, String fullName, String email, String password,
                String facultyProgram, String roleCode, String clubPosition,
                String scopeSummary, String advisorApprovalStatus, boolean presetDemoAccount) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.facultyProgram = facultyProgram;
        this.roleCode = RoleScope.normalizeRoleCode(roleCode);
        this.roleLabel = RoleScope.labelForRole(this.roleCode);
        this.clubPosition = clubPosition;
        this.scopeSummary = scopeSummary;
        this.advisorApprovalStatus = advisorApprovalStatus;
        this.presetDemoAccount = presetDemoAccount;
    }

    public boolean isHighCommittee() {
        return RoleScope.ROLE_HIGH_COMMITTEE.equalsIgnoreCase(RoleScope.normalizeRoleCode(roleCode));
    }

    public boolean isCommittee() {
        return RoleScope.ROLE_COMMITTEE.equalsIgnoreCase(RoleScope.normalizeRoleCode(roleCode));
    }

    public boolean isClubAdvisor() {
        return RoleScope.ROLE_CLUB_ADVISOR.equalsIgnoreCase(RoleScope.normalizeRoleCode(roleCode));
    }

    public boolean isAdmin() {
        return isHighCommittee();
    }

    public boolean isExco() {
        return isCommittee();
    }

    /**
     * Returns true ONLY for HIGH_COMMITTEE and COMMITTEE/EXCO roles.
     */
    public boolean isExcoOrAdmin() {
        return isHighCommittee() || isCommittee();
    }

    public boolean isCommitteeOrHighCommittee() {
        return isExcoOrAdmin();
    }

    public boolean isAdvisor() {
        return isClubAdvisor();
    }

    public boolean isMember() {
        return RoleScope.ROLE_MEMBER.equalsIgnoreCase(RoleScope.normalizeRoleCode(roleCode));
    }

    /**
     * Strictly restricted to HIGH_COMMITTEE and COMMITTEE/EXCO per UC-02 RBAC policy.
     */
    public boolean isCanManagePrograms() {
        return isExcoOrAdmin();
    }

    /**
     * Strictly restricted to CLUB_ADVISOR for dedicated proposal review decisions.
     */
    public boolean isCanReviewProposals() {
        return isClubAdvisor();
    }

    public boolean isCanManageDocs() {
        return isExcoOrAdmin() || isClubAdvisor();
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFacultyProgram() {
        return facultyProgram;
    }

    public void setFacultyProgram(String facultyProgram) {
        this.facultyProgram = facultyProgram;
    }

    public String getRoleCode() {
        return roleCode;
    }

    public void setRoleCode(String roleCode) {
        this.roleCode = RoleScope.normalizeRoleCode(roleCode);
        this.roleLabel = RoleScope.labelForRole(this.roleCode);
    }

    public String getRoleLabel() {
        return roleLabel;
    }

    public void setRoleLabel(String roleLabel) {
        this.roleLabel = roleLabel;
    }

    public String getClubPosition() {
        return clubPosition;
    }

    public void setClubPosition(String clubPosition) {
        this.clubPosition = clubPosition;
    }

    public String getScopeSummary() {
        return scopeSummary;
    }

    public void setScopeSummary(String scopeSummary) {
        this.scopeSummary = scopeSummary;
    }

    public String getAdvisorApprovalStatus() {
        return advisorApprovalStatus;
    }

    public void setAdvisorApprovalStatus(String advisorApprovalStatus) {
        this.advisorApprovalStatus = advisorApprovalStatus;
    }

    public boolean isPresetDemoAccount() {
        return presetDemoAccount;
    }

    public void setPresetDemoAccount(boolean presetDemoAccount) {
        this.presetDemoAccount = presetDemoAccount;
    }
}

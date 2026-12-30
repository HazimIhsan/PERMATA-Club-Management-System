package com.permata.model;

import java.io.Serializable;

/**
 * Plain JavaBean representing a user's RBAC Role and Scope assignment
 * within the PERMATA Club Management System.
 */
public class RoleScope implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final String ROLE_HIGH_COMMITTEE = "HIGH_COMMITTEE";
    public static final String ROLE_COMMITTEE = "COMMITTEE";
    public static final String ROLE_CLUB_ADVISOR = "CLUB_ADVISOR";
    public static final String ROLE_MEMBER = "MEMBER";

    // Backward-compatible aliases for lightweight stub views
    public static final String ROLE_ADMIN = ROLE_HIGH_COMMITTEE;
    public static final String ROLE_EXCO = ROLE_COMMITTEE;
    public static final String ROLE_ADVISOR = ROLE_CLUB_ADVISOR;

    private String id;
    private String userId;
    private String roleCode;
    private String roleLabel;
    private String positionTitle;
    private String scopeType;
    private String scopeTarget;
    private String academicSession;
    private String advisorApprovalStatus;
    private String updatedAt;

    public RoleScope() {
    }

    public RoleScope(String id, String userId, String roleCode, String positionTitle,
                     String scopeType, String scopeTarget, String academicSession,
                     String advisorApprovalStatus, String updatedAt) {
        this.id = id;
        this.userId = userId;
        this.roleCode = normalizeRoleCode(roleCode);
        this.roleLabel = labelForRole(this.roleCode);
        this.positionTitle = positionTitle;
        this.scopeType = scopeType;
        this.scopeTarget = scopeTarget;
        this.academicSession = academicSession;
        this.advisorApprovalStatus = advisorApprovalStatus;
        this.updatedAt = updatedAt;
    }

    public static String normalizeRoleCode(String code) {
        if (code == null) {
            return ROLE_MEMBER;
        }
        switch (code.trim().toUpperCase()) {
            case "HIGH_COMMITTEE":
            case "ADMIN":
                return ROLE_HIGH_COMMITTEE;
            case "COMMITTEE":
            case "EXCO":
                return ROLE_COMMITTEE;
            case "CLUB_ADVISOR":
            case "ADVISOR":
                return ROLE_CLUB_ADVISOR;
            case "MEMBER":
            case "GENERAL_MEMBER":
            default:
                return ROLE_MEMBER;
        }
    }

    public static String labelForRole(String code) {
        String normalized = normalizeRoleCode(code);
        switch (normalized) {
            case ROLE_HIGH_COMMITTEE:
                return "High Committee";
            case ROLE_COMMITTEE:
                return "Executive Committee (Exco)";
            case ROLE_CLUB_ADVISOR:
                return "Club Advisor";
            case ROLE_MEMBER:
            default:
                return "General Member";
        }
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getRoleCode() {
        return roleCode;
    }

    public void setRoleCode(String roleCode) {
        this.roleCode = normalizeRoleCode(roleCode);
        this.roleLabel = labelForRole(this.roleCode);
    }

    public String getRoleLabel() {
        return roleLabel;
    }

    public void setRoleLabel(String roleLabel) {
        this.roleLabel = roleLabel;
    }

    public String getPositionTitle() {
        return positionTitle;
    }

    public void setPositionTitle(String positionTitle) {
        this.positionTitle = positionTitle;
    }

    public String getScopeType() {
        return scopeType;
    }

    public void setScopeType(String scopeType) {
        this.scopeType = scopeType;
    }

    public String getScopeTarget() {
        return scopeTarget;
    }

    public void setScopeTarget(String scopeTarget) {
        this.scopeTarget = scopeTarget;
    }

    public String getAcademicSession() {
        return academicSession;
    }

    public void setAcademicSession(String academicSession) {
        this.academicSession = academicSession;
    }

    public String getAdvisorApprovalStatus() {
        return advisorApprovalStatus;
    }

    public void setAdvisorApprovalStatus(String advisorApprovalStatus) {
        this.advisorApprovalStatus = advisorApprovalStatus;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }
}

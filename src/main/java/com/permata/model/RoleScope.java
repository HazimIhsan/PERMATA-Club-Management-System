package com.permata.model;

import java.io.Serializable;

/**
 * Plain JavaBean representing a user's RBAC Role and Scope assignment
 * within the PERMATA Club Management System (UC-01 & UC-02).
 */
public class RoleScope implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_EXCO = "EXCO";
    public static final String ROLE_MEMBER = "MEMBER";
    public static final String ROLE_ADVISOR = "ADVISOR";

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
        this.roleCode = roleCode;
        this.roleLabel = labelForRole(roleCode);
        this.positionTitle = positionTitle;
        this.scopeType = scopeType;
        this.scopeTarget = scopeTarget;
        this.academicSession = academicSession;
        this.advisorApprovalStatus = advisorApprovalStatus;
        this.updatedAt = updatedAt;
    }

    public static String labelForRole(String code) {
        if (code == null) {
            return "General Member";
        }
        switch (code.trim().toUpperCase()) {
            case ROLE_ADMIN:
                return "High Committee (Admin)";
            case ROLE_EXCO:
                return "Executive Committee (Exco)";
            case ROLE_ADVISOR:
                return "UMT Club Advisor";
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
        this.roleCode = roleCode;
        this.roleLabel = labelForRole(roleCode);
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

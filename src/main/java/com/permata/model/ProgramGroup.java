package com.permata.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Plain JavaBean representing a Program Group workspace, supporting annual branching,
 * program-level RBAC role assignments, tasks, and workspace updates (UC-02).
 */
public class ProgramGroup implements Serializable {
    private static final long serialVersionUID = 1L;

    private String groupId;
    private String groupName;
    private String programId;
    private int editionYear;
    private String branchedFromGroupId;
    private String branchedFromLabel;
    private String leadDirector;
    private int progressPercent;
    private String workspaceStatus;
    private List<WorkspaceRoleAssignment> roleAssignments = new ArrayList<>();
    private List<WorkspaceTask> tasks = new ArrayList<>();
    private List<WorkspaceUpdate> updates = new ArrayList<>();

    public ProgramGroup() {
    }

    public ProgramGroup(String groupId, String groupName, String programId, int editionYear,
                        String branchedFromGroupId, String branchedFromLabel,
                        String leadDirector, int progressPercent, String workspaceStatus) {
        this.groupId = groupId;
        this.groupName = groupName;
        this.programId = programId;
        this.editionYear = editionYear;
        this.branchedFromGroupId = branchedFromGroupId;
        this.branchedFromLabel = branchedFromLabel;
        this.leadDirector = leadDirector;
        this.progressPercent = progressPercent;
        this.workspaceStatus = workspaceStatus;
    }

    public static class WorkspaceRoleAssignment implements Serializable {
        private static final long serialVersionUID = 1L;
        private String memberId;
        private String memberName;
        private String programRole;
        private String permissionScope;

        public WorkspaceRoleAssignment() {
        }

        public WorkspaceRoleAssignment(String memberId, String memberName, String programRole, String permissionScope) {
            this.memberId = memberId;
            this.memberName = memberName;
            this.programRole = programRole;
            this.permissionScope = permissionScope;
        }

        public String getMemberId() {
            return memberId;
        }

        public void setMemberId(String memberId) {
            this.memberId = memberId;
        }

        public String getMemberName() {
            return memberName;
        }

        public void setMemberName(String memberName) {
            this.memberName = memberName;
        }

        public String getProgramRole() {
            return programRole;
        }

        public void setProgramRole(String programRole) {
            this.programRole = programRole;
        }

        public String getPermissionScope() {
            return permissionScope;
        }

        public void setPermissionScope(String permissionScope) {
            this.permissionScope = permissionScope;
        }
    }

    public static class WorkspaceTask implements Serializable {
        private static final long serialVersionUID = 1L;
        private String taskId;
        private String taskTitle;
        private String assignedRole;
        private String dueDate;
        private String status;

        public WorkspaceTask() {
        }

        public WorkspaceTask(String taskId, String taskTitle, String assignedRole, String dueDate, String status) {
            this.taskId = taskId;
            this.taskTitle = taskTitle;
            this.assignedRole = assignedRole;
            this.dueDate = dueDate;
            this.status = status;
        }

        public String getTaskId() {
            return taskId;
        }

        public void setTaskId(String taskId) {
            this.taskId = taskId;
        }

        public String getTaskTitle() {
            return taskTitle;
        }

        public void setTaskTitle(String taskTitle) {
            this.taskTitle = taskTitle;
        }

        public String getAssignedRole() {
            return assignedRole;
        }

        public void setAssignedRole(String assignedRole) {
            this.assignedRole = assignedRole;
        }

        public String getDueDate() {
            return dueDate;
        }

        public void setDueDate(String dueDate) {
            this.dueDate = dueDate;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }

    public static class WorkspaceUpdate implements Serializable {
        private static final long serialVersionUID = 1L;
        private String timestamp;
        private String author;
        private String message;
        private String attachmentName;

        public WorkspaceUpdate() {
        }

        public WorkspaceUpdate(String timestamp, String author, String message, String attachmentName) {
            this.timestamp = timestamp;
            this.author = author;
            this.message = message;
            this.attachmentName = attachmentName;
        }

        public String getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(String timestamp) {
            this.timestamp = timestamp;
        }

        public String getAuthor() {
            return author;
        }

        public void setAuthor(String author) {
            this.author = author;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public String getAttachmentName() {
            return attachmentName;
        }

        public void setAttachmentName(String attachmentName) {
            this.attachmentName = attachmentName;
        }
    }

    public void recalculateProgress() {
        if (tasks == null || tasks.isEmpty()) {
            return;
        }
        int score = 0;
        for (WorkspaceTask t : tasks) {
            if ("Completed".equalsIgnoreCase(t.getStatus())) {
                score += 100;
            } else if ("In Progress".equalsIgnoreCase(t.getStatus())) {
                score += 50;
            }
        }
        this.progressPercent = Math.min(100, Math.round((float) score / tasks.size()));
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public String getProgramId() {
        return programId;
    }

    public void setProgramId(String programId) {
        this.programId = programId;
    }

    public int getEditionYear() {
        return editionYear;
    }

    public void setEditionYear(int editionYear) {
        this.editionYear = editionYear;
    }

    public String getParentGroupId() {
        return branchedFromGroupId;
    }

    public void setParentGroupId(String parentGroupId) {
        this.branchedFromGroupId = parentGroupId;
    }

    public String getBranchedFromGroupId() {
        return branchedFromGroupId;
    }

    public void setBranchedFromGroupId(String branchedFromGroupId) {
        this.branchedFromGroupId = branchedFromGroupId;
    }

    public String getBranchedFromLabel() {
        return branchedFromLabel;
    }

    public void setBranchedFromLabel(String branchedFromLabel) {
        this.branchedFromLabel = branchedFromLabel;
    }

    public String getLeadDirector() {
        return leadDirector;
    }

    public void setLeadDirector(String leadDirector) {
        this.leadDirector = leadDirector;
    }

    public int getProgressPercent() {
        return progressPercent;
    }

    public void setProgressPercent(int progressPercent) {
        this.progressPercent = progressPercent;
    }

    public String getWorkspaceStatus() {
        return workspaceStatus;
    }

    public void setWorkspaceStatus(String workspaceStatus) {
        this.workspaceStatus = workspaceStatus;
    }

    public List<WorkspaceRoleAssignment> getRoleAssignments() {
        return roleAssignments;
    }

    public void setRoleAssignments(List<WorkspaceRoleAssignment> roleAssignments) {
        this.roleAssignments = roleAssignments;
    }

    public List<WorkspaceTask> getTasks() {
        return tasks;
    }

    public void setTasks(List<WorkspaceTask> tasks) {
        this.tasks = tasks;
    }

    public List<WorkspaceUpdate> getUpdates() {
        return updates;
    }

    public void setUpdates(List<WorkspaceUpdate> updates) {
        this.updates = updates;
    }
}

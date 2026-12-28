package com.survey.model;

import java.io.Serializable;

public class Role implements Serializable {
    private static final long serialVersionUID = 1L;

    private String roleName;
    private String description;
    private int displayOrder;
    private boolean active;
    private boolean canEdit;
    private boolean admin;

    public Role() {}

    public Role(String roleName, String description, int displayOrder, boolean active, boolean canEdit, boolean admin) {
        this.roleName = roleName;
        this.description = description;
        this.displayOrder = displayOrder;
        this.active = active;
        this.canEdit = canEdit;
        this.admin = admin;
    }

    public String getRoleName() { return roleName; }
    public void setRoleName(String roleName) { this.roleName = roleName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(int displayOrder) { this.displayOrder = displayOrder; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public boolean isCanEdit() { return canEdit; }
    public void setCanEdit(boolean canEdit) { this.canEdit = canEdit; }

    public boolean isAdmin() { return admin; }
    public void setAdmin(boolean admin) { this.admin = admin; }
}

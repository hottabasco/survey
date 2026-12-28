package com.survey.model;

import java.io.Serializable;

public class Role implements Serializable {
    private static final long serialVersionUID = 1L;

    private String roleName;
    private String description;
    private int displayOrder;
    private boolean active;

    public Role() {}

    public Role(String roleName, String description, int displayOrder, boolean active) {
        this.roleName = roleName;
        this.description = description;
        this.displayOrder = displayOrder;
        this.active = active;
    }

    public String getRoleName() { return roleName; }
    public void setRoleName(String roleName) { this.roleName = roleName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(int displayOrder) { this.displayOrder = displayOrder; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}

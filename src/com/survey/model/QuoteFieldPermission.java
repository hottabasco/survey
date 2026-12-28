package com.survey.model;

import java.io.Serializable;

public class QuoteFieldPermission implements Serializable {
    private static final long serialVersionUID = 1L;

    private String roleName;
    private String fieldKey;
    private String fieldLabel;
    private boolean hasTableColumn;
    private boolean hasFormField;
    private boolean tableVisible;
    private boolean formVisible;

    public QuoteFieldPermission() {}

    public QuoteFieldPermission(String roleName, String fieldKey, String fieldLabel,
                                boolean hasTableColumn, boolean hasFormField,
                                boolean tableVisible, boolean formVisible) {
        this.roleName = roleName;
        this.fieldKey = fieldKey;
        this.fieldLabel = fieldLabel;
        this.hasTableColumn = hasTableColumn;
        this.hasFormField = hasFormField;
        this.tableVisible = tableVisible;
        this.formVisible = formVisible;
    }

    public String getRoleName() { return roleName; }
    public void setRoleName(String roleName) { this.roleName = roleName; }

    public String getFieldKey() { return fieldKey; }
    public void setFieldKey(String fieldKey) { this.fieldKey = fieldKey; }

    public String getFieldLabel() { return fieldLabel; }
    public void setFieldLabel(String fieldLabel) { this.fieldLabel = fieldLabel; }

    public boolean isHasTableColumn() { return hasTableColumn; }
    public void setHasTableColumn(boolean hasTableColumn) { this.hasTableColumn = hasTableColumn; }

    public boolean isHasFormField() { return hasFormField; }
    public void setHasFormField(boolean hasFormField) { this.hasFormField = hasFormField; }

    public boolean isTableVisible() { return tableVisible; }
    public void setTableVisible(boolean tableVisible) { this.tableVisible = tableVisible; }

    public boolean isFormVisible() { return formVisible; }
    public void setFormVisible(boolean formVisible) { this.formVisible = formVisible; }
}

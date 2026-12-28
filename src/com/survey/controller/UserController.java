package com.survey.controller;

import com.survey.model.Organisation;
import com.survey.model.Role;
import com.survey.model.User;
import com.survey.service.OrganisationService;
import com.survey.service.RoleService;
import com.survey.service.UserService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import org.primefaces.event.ColumnResizeEvent;
import org.primefaces.event.data.PageEvent;

@Named
@ViewScoped
public class UserController implements Serializable {
    private static final long serialVersionUID = 1L;

    @Inject
    private UserService userService;

    @Inject
    private OrganisationService organisationService;

    @Inject
    private RoleService roleService;

    @Inject 
    private LoginController loginController;

    private List<User> users;
    private User selectedUser;
    private List<Organisation> organisations;
    private List<Role> availableRoles;
    private int first = 0;
    private TableColumnWidthHelper columnWidthHelper;

    @PostConstruct
    public void init() {
        List<Organisation> orgList = organisationService.findAllOrganisations();
        this.organisations = (orgList != null) ? orgList : Collections.emptyList();
        List<Role> roleList = roleService.findActiveRoles();
        this.availableRoles = (roleList != null) ? roleList : Collections.emptyList();
        this.columnWidthHelper = new TableColumnWidthHelper("usersTable", loginController, userService);
        this.columnWidthHelper.load();
        prepareNewUser();
        loadUsers();
    }

    public void loadUsers() {
        this.users = userService.findAllUsers();
    }

    public void prepareNewUser() {
        this.selectedUser = new User();
    }

    public void saveUser() {
        if (!loginController.isAdmin()) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Access Denied", "Only ADMIN users can modify user accounts."));
            return;
        }
        try {
            userService.saveUser(selectedUser);
            loadUsers();
            prepareNewUser();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Saved", "User account saved successfully."));
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage()));
        }
    }

    public List<User> getUsers() { return users; }
    public User getSelectedUser() { return selectedUser; }
    public void setSelectedUser(User selectedUser) { this.selectedUser = selectedUser; }
    public List<Organisation> getOrganisations() { return organisations; }
    public List<Role> getAvailableRoles() { return availableRoles; }
    public int getFirst() { return first; }
    public void setFirst(int first) { this.first = first; }
    public void onPage(PageEvent event) {
        this.first = event.getPage() * 10;
    }

    public void onColumnResize(ColumnResizeEvent event) {
        columnWidthHelper.onColumnResize(event);
    }

    public void resetColumnWidths() {
        columnWidthHelper.reset();
    }

    public int getColWidth(String colKey, int defaultWidth) {
        return columnWidthHelper.getColWidth(colKey, defaultWidth);
    }
}

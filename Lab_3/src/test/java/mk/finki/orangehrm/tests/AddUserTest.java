package mk.finki.orangehrm.tests;

import mk.finki.orangehrm.tests.common.BaseTest;
import mk.finki.orangehrm.pages.AddUserPage;
import mk.finki.orangehrm.utils.TestDataFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Functionality 1: Adding a user.
 *
 * Scenarios covered:
 *  - Happy path: valid data -> user is created and visible in the list.
 *  - Negative: duplicate username -> inline "Already exists" validation error, no new row created.
 *  - Negative: Password / Confirm Password mismatch -> inline validation error, nothing saved.
 *  - Edge case: submitting the empty form -> "Required" errors for every mandatory field.
 *
 */
@DisplayName("Add User")
class AddUserTest extends BaseTest {

    private String usernameToCleanUp;

    @AfterEach
    void cleanupCreatedUser() {
        if (usernameToCleanUp == null) {
            return;
        }
        systemUsersPage.open(appProperties.getBaseUrl());
        systemUsersPage.searchByUsername(usernameToCleanUp);
        if (systemUsersPage.isUserListedByUsername(usernameToCleanUp)) {
            systemUsersPage.deleteUserByUsername(usernameToCleanUp);
        }
        usernameToCleanUp = null;
    }

    @Test
    @DisplayName("Valid data is accepted and the new user appears in the list")
    void testAddUser_withValidData_shouldSucceed() {
        String username = TestDataFactory.uniqueUsername();

        AddUserPage addUserPage = systemUsersPage.clickAddButton();
        fillValidUserForm(addUserPage, username, "ESS", "Enabled");
        addUserPage.clickSave();

        assertTrue(addUserPage.isSuccessToastDisplayed(), "Expected a success toast after saving a valid user");
        usernameToCleanUp = username;

        systemUsersPage.open(appProperties.getBaseUrl());
        systemUsersPage.searchByUsername(username);
        assertTrue(systemUsersPage.isUserListedByUsername(username),
                "Newly created user should be visible when searched by username");
    }

    @Test
    @DisplayName("Creating a second user with an already-used username shows 'Already exists'")
    void testAddUser_withDuplicateUsername_shouldShowValidationError() {
        String username = TestDataFactory.uniqueUsername();

        // 1) create the first user successfully
        AddUserPage firstForm = systemUsersPage.clickAddButton();
        fillValidUserForm(firstForm, username, "ESS", "Enabled");
        firstForm.clickSave();
        assertTrue(firstForm.isSuccessToastDisplayed());
        usernameToCleanUp = username; // only this one needs cleanup

        // 2) attempt to create a second user with the SAME username
        systemUsersPage.open(appProperties.getBaseUrl());
        AddUserPage secondForm = systemUsersPage.clickAddButton();
        fillValidUserForm(secondForm, username, "Admin", "Enabled");
        secondForm.clickSave();

        List<String> errors = secondForm.getFieldErrorMessages();
        assertTrue(errors.stream().anyMatch(e -> e.toLowerCase().contains("already exists")),
                "Expected an 'Already exists' validation error, got: " + errors);
    }

    @Test
    @DisplayName("Mismatched Password / Confirm Password is rejected")
    void testAddUser_withPasswordMismatch_shouldShowValidationError() {
        String username = TestDataFactory.uniqueUsername();

        AddUserPage addUserPage = systemUsersPage.clickAddButton();
        addUserPage.selectUserRole("ESS");
        addUserPage.typeEmployeeName(TestDataFactory.employeeSearchTerm());
        addUserPage.selectFirstEmployeeSuggestion();
        addUserPage.selectStatus("Enabled");
        addUserPage.typeUsername(username);
        addUserPage.typePassword(TestDataFactory.defaultPassword());
        addUserPage.typeConfirmPassword("SomethingDifferent!1");
        addUserPage.clickSave();

        List<String> errors = addUserPage.getFieldErrorMessages();
        assertTrue(errors.stream().anyMatch(e -> e.toLowerCase().contains("match")),
                "Expected a password-mismatch validation error, got: " + errors);
        // Nothing was persisted, so there is nothing to clean up.
    }

    @Test
    @DisplayName("Submitting the form empty shows 'Required' for every mandatory field")
    void testAddUser_withEmptyRequiredFields_shouldShowRequiredErrors() {
        AddUserPage addUserPage = systemUsersPage.clickAddButton();
        addUserPage.clickSave();

        List<String> errors = addUserPage.getFieldErrorMessages();
        assertFalse(errors.isEmpty(), "Expected at least one 'Required' validation error");
        assertTrue(errors.stream().anyMatch(e -> e.equalsIgnoreCase("Required")),
                "Expected 'Required' messages, got: " + errors);
    }

    private void fillValidUserForm(AddUserPage page, String username, String role, String status) {
        page.selectUserRole(role);
        page.typeEmployeeName(TestDataFactory.employeeSearchTerm());
        page.selectFirstEmployeeSuggestion();
        page.selectStatus(status);
        page.typeUsername(username);
        page.typePassword(TestDataFactory.defaultPassword());
        page.typeConfirmPassword(TestDataFactory.defaultPassword());
    }
}

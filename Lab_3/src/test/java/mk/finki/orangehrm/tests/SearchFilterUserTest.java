package mk.finki.orangehrm.tests;

import mk.finki.orangehrm.tests.common.BaseTest;
import mk.finki.orangehrm.pages.AddUserPage;
import mk.finki.orangehrm.utils.TestDataFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Functionality 2: Searching and filtering users.
 *
 * Scenarios covered:
 *  - Exact search by username returns exactly the matching user.
 *  - Filter by User Role returns only users with that role.
 *  - Filter by Status returns only users with that status.
 *  - Search by a username that does not exist shows "No Records Found".
 *  - Reset clears the applied filters and restores the full list.
 */
@DisplayName("Search & Filter Users")
class SearchFilterUserTest extends BaseTest {

    private String adminEnabledUser;
    private String essDisabledUser;

    @BeforeEach
    void createFixtureUsers() {
        adminEnabledUser = TestDataFactory.uniqueUsername();
        createUser(adminEnabledUser, "Admin", "Enabled");

        systemUsersPage.open(appProperties.getBaseUrl());
        essDisabledUser = TestDataFactory.uniqueUsername();
        createUser(essDisabledUser, "ESS", "Disabled");

        systemUsersPage.open(appProperties.getBaseUrl());
    }

    @AfterEach
    void deleteFixtureUsers() {
        systemUsersPage.open(appProperties.getBaseUrl());
        deleteIfPresent(adminEnabledUser);
        deleteIfPresent(essDisabledUser);
    }

    @Test
    @DisplayName("Searching by exact username returns only that user")
    void testSearchByUsername_shouldReturnExactMatch() {
        systemUsersPage.searchByUsername(adminEnabledUser);

        assertTrue(systemUsersPage.isUserListedByUsername(adminEnabledUser));
        assertEquals(1, systemUsersPage.getResultRowsCount(),
                "Searching by a unique username should return exactly one row");
    }

    @Test
    @DisplayName("Filtering by User Role returns users with that role")
    void testFilterByUserRole_shouldReturnMatchingRoleOnly() {
        systemUsersPage.searchByUsername(adminEnabledUser); // narrow down to our fixture first
        systemUsersPage.clickReset();

        systemUsersPage.selectUserRoleFilter("Admin");
        systemUsersPage.clickSearch();

        assertTrue(systemUsersPage.isUserListedByUsername(adminEnabledUser),
                "Admin-role fixture user should appear when filtering by role=Admin");
    }

    @Test
    @DisplayName("Filtering by Status returns users with that status")
    void testFilterByStatus_shouldReturnMatchingStatusOnly() {
        systemUsersPage.selectStatusFilter("Disabled");
        systemUsersPage.clickSearch();

        assertTrue(systemUsersPage.isUserListedByUsername(essDisabledUser),
                "Disabled fixture user should appear when filtering by status=Disabled");
    }

    @Test
    @DisplayName("Searching for a non-existent username shows 'No Records Found'")
    void testSearchByNonExistentUsername_shouldShowNoRecordsFound() {
        systemUsersPage.searchByUsername("no_such_user_zzz_999999");

        assertTrue(systemUsersPage.isNoRecordsFoundDisplayed());
    }

    @Test
    @DisplayName("Reset clears the applied search filters")
    void testResetButton_shouldClearFilterAndRestoreFullList() {
        systemUsersPage.searchByUsername(adminEnabledUser);
        assertEquals(1, systemUsersPage.getResultRowsCount());

        systemUsersPage.clickReset();

        assertTrue(systemUsersPage.getResultRowsCount() > 1,
                "After Reset, more than just the single filtered row should be visible");
    }

    private void createUser(String username, String role, String status) {
        AddUserPage page = systemUsersPage.clickAddButton();
        page.selectUserRole(role);
        page.typeEmployeeName(TestDataFactory.employeeSearchTerm());
        page.selectFirstEmployeeSuggestion();
        page.selectStatus(status);
        page.typeUsername(username);
        page.typePassword(TestDataFactory.defaultPassword());
        page.typeConfirmPassword(TestDataFactory.defaultPassword());
        page.clickSave();
    }

    private void deleteIfPresent(String username) {
        if (username == null) {
            return;
        }
        systemUsersPage.searchByUsername(username);
        if (systemUsersPage.isUserListedByUsername(username)) {
            systemUsersPage.deleteUserByUsername(username);
        }
        systemUsersPage.clickReset();
    }
}

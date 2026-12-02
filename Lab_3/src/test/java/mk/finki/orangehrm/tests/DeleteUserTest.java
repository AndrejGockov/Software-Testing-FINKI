package mk.finki.orangehrm.tests;

import mk.finki.orangehrm.tests.common.BaseTest;
import mk.finki.orangehrm.pages.AddUserPage;
import mk.finki.orangehrm.utils.TestDataFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Functionality 3: Deleting a user.
 *
 * Scenarios covered:
 *  - Deleting a single user via its row's delete icon removes it from the list.
 *  - Cancelling the delete confirmation dialog leaves the user untouched.
 *  - Bulk delete: selecting multiple users via checkboxes and confirming
 *    removes all of them in one action.
 *
 */
@DisplayName("Delete User")
class DeleteUserTest extends BaseTest {

    private final List<String> leftoverUsernames = new ArrayList<>();

    @AfterEach
    void cleanupAnyRemainingUsers() {
        systemUsersPage.open(appProperties.getBaseUrl());
        for (String username : leftoverUsernames) {
            systemUsersPage.searchByUsername(username);
            if (systemUsersPage.isUserListedByUsername(username)) {
                systemUsersPage.deleteUserByUsername(username);
            }
            systemUsersPage.clickReset();
        }
        leftoverUsernames.clear();
    }

    @Test
    @DisplayName("Deleting a single user removes it from the list")
    void testDeleteSingleUser_shouldRemoveUserFromList() {
        String username = createDisposableUser();
        leftoverUsernames.add(username);

        systemUsersPage.searchByUsername(username);
        systemUsersPage.deleteUserByUsername(username);

        systemUsersPage.searchByUsername(username);
        assertTrue(systemUsersPage.isNoRecordsFoundDisplayed(),
                "Deleted user should no longer appear in search results");

        leftoverUsernames.remove(username); // already gone, no cleanup needed
    }

    @Test
    @DisplayName("Cancelling the delete confirmation keeps the user")
    void testDeleteUser_whenCancelled_shouldKeepUser() {
        String username = createDisposableUser();
        leftoverUsernames.add(username);

        systemUsersPage.searchByUsername(username);
        systemUsersPage.selectUserCheckbox(username);
        systemUsersPage.clickDeleteSelectedButton();
        systemUsersPage.cancelDelete();

        systemUsersPage.searchByUsername(username);
        assertTrue(systemUsersPage.isUserListedByUsername(username),
                "User should still be listed after cancelling the delete confirmation");
        // leftoverUsernames still contains it -> cleaned up in @AfterEach
    }

    @Test
    @DisplayName("Bulk-deleting multiple selected users removes all of them")
    void testDeleteMultipleUsers_shouldRemoveAllSelected() {
        String firstUser = createDisposableUser();
        systemUsersPage.open(appProperties.getBaseUrl());
        String secondUser = createDisposableUser();
        leftoverUsernames.add(firstUser);
        leftoverUsernames.add(secondUser);

        // Search on the shared "selTest" prefix instead of opening the
        // unfiltered list: that guarantees BOTH freshly created users are
        // visible together on one page of results, regardless of how many
        // other accounts exist on this shared demo instance or how the
        // unfiltered list happens to be sorted/paginated.
        systemUsersPage.searchByUsername(TestDataFactory.usernamePrefix());
        systemUsersPage.selectUserCheckbox(firstUser);
        systemUsersPage.selectUserCheckbox(secondUser);
        systemUsersPage.clickDeleteSelectedButton();
        systemUsersPage.confirmDelete();

        systemUsersPage.searchByUsername(firstUser);
        assertTrue(systemUsersPage.isNoRecordsFoundDisplayed(), firstUser + " should have been deleted");
        systemUsersPage.clickReset();

        systemUsersPage.searchByUsername(secondUser);
        assertTrue(systemUsersPage.isNoRecordsFoundDisplayed(), secondUser + " should have been deleted");

        leftoverUsernames.clear(); // both confirmed gone
    }

    private String createDisposableUser() {
        String username = TestDataFactory.uniqueUsername();
        AddUserPage page = systemUsersPage.clickAddButton();
        page.selectUserRole("ESS");
        page.typeEmployeeName(TestDataFactory.employeeSearchTerm());
        page.selectFirstEmployeeSuggestion();
        page.selectStatus("Enabled");
        page.typeUsername(username);
        page.typePassword(TestDataFactory.defaultPassword());
        page.typeConfirmPassword(TestDataFactory.defaultPassword());
        page.clickSave();
        // After saving, OrangeHRM may land on an edit/detail view for the
        // new user rather than back on the System Users list, so force-
        // navigate back to the list before the caller tries to search or
        // select rows on it.
        systemUsersPage.open(appProperties.getBaseUrl());
        return username;
    }
}
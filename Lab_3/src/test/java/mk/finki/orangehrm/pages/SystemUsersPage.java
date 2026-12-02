package mk.finki.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.Duration;
import java.util.List;

/**
 * Page Object for Admin > User Management > System Users
 * (https://opensource-demo.orangehrmlive.com/web/index.php/admin/viewSystemUsers).
 *
 * Covers: opening the Add User form, the search/filter form, reading the
 * results table, and deleting users (single row, bulk selection).
 */
public class SystemUsersPage extends BasePage {

    private final By addButton = By.xpath("//button[normalize-space()='Add']");

    // Search/filter form (labels used as stable anchors, same pattern as AddUserPage:
    // label's parent div -> following sibling div -> the actual control)
    private final By usernameFilterInput =
            By.xpath("//label[text()='Username']/../following-sibling::div[1]//input");
    private final By userRoleFilterTrigger =
            By.xpath("//label[text()='User Role']/../following-sibling::div[1]//div[contains(@class,'oxd-select-text')]");
    private final By statusFilterTrigger =
            By.xpath("//label[text()='Status']/../following-sibling::div[1]//div[contains(@class,'oxd-select-text')]");
    private final By dropdownOptionsList = By.cssSelector(".oxd-select-dropdown span");
    private final By searchButton = By.xpath("//button[normalize-space()='Search']");
    private final By resetButton = By.xpath("//button[normalize-space()='Reset']");

    // Results table
    private final By tableRows = By.cssSelector(".oxd-table-card");
    private final By noRecordsFound = By.xpath("//span[text()='No Records Found']");
    private final By recordsFoundLabel = By.cssSelector(".orangehrm-horizontal-padding span");

    // Delete flow
    private final By deleteSelectedButton = By.xpath("//button[contains(.,'Delete Selected')]");
    private final By confirmDeleteButton = By.xpath("//button[normalize-space()='Yes, Delete']");
    private final By cancelDeleteButton = By.xpath("//button[normalize-space()='Cancel']");

    public SystemUsersPage(WebDriver driver, long timeoutSeconds) {
        super(driver, timeoutSeconds);
    }

    /** Navigates directly to the System Users list (deep link, avoids flaky menu clicks). */
    public SystemUsersPage open(String baseUrl) {
        driver.get(baseUrl + "/admin/viewSystemUsers");
        waitVisible(addButton);
        return this;
    }

    public AddUserPage clickAddButton() {
        click(addButton);
        // Confirm the SPA actually navigated before handing off to AddUserPage,
        // so a failure here clearly reads as "navigation didn't happen" rather
        // than being masked as a misleading "field not found" error.
        // Note: OrangeHRM uses the same route, /admin/saveSystemUser, for both
        // showing the Add User form (GET) and submitting it (POST) - there is
        // no separate "addSystemUser" route.
        wait.until(ExpectedConditions.urlContains("saveSystemUser"));
        return new AddUserPage(driver, timeoutSeconds);
    }

    // ---------- Search / filter ----------

    public SystemUsersPage searchByUsername(String username) {
        type(usernameFilterInput, username);
        clickSearch();
        return this;
    }

    public SystemUsersPage selectUserRoleFilter(String role) {
        selectFromCustomDropdown(userRoleFilterTrigger, role);
        return this;
    }

    public SystemUsersPage selectStatusFilter(String status) {
        selectFromCustomDropdown(statusFilterTrigger, status);
        return this;
    }

    public SystemUsersPage clickSearch() {
        click(searchButton);
        waitForTableToSettle();
        return this;
    }

    public SystemUsersPage clickReset() {
        click(resetButton);
        waitForTableToSettle();
        return this;
    }

    // ---------- Reading results ----------

    public boolean isNoRecordsFoundDisplayed() {
        return isDisplayedSafely(noRecordsFound);
    }

    public int getResultRowsCount() {
        if (isNoRecordsFoundDisplayed()) {
            return 0;
        }
        return driver.findElements(tableRows).size();
    }

    public boolean isUserListedByUsername(String username) {
        if (isNoRecordsFoundDisplayed()) {
            return false;
        }
        return !driver.findElements(usernameCellLocator(username)).isEmpty();
    }

    // ---------- Delete ----------

    /** Deletes a single user by clicking its row's trash icon and confirming the dialog. */
    public SystemUsersPage deleteUserByUsername(String username) {
        WebElement row = findRowByUsername(username);
        List<WebElement> actionButtons = row.findElements(By.cssSelector(".oxd-table-cell-actions button"));
        // Convention on this screen: first action button = Edit (pencil), second = Delete (trash)
        WebElement deleteIcon = actionButtons.get(actionButtons.size() - 1);
        deleteIcon.click();
        confirmDelete();
        return this;
    }

    public SystemUsersPage selectUserCheckbox(String username) {
        WebElement row = findRowByUsername(username);
        row.findElement(By.cssSelector("input[type='checkbox']")).click();
        return this;
    }

    public void clickDeleteSelectedButton() {
        click(deleteSelectedButton);
    }

    public SystemUsersPage confirmDelete() {
        click(confirmDeleteButton);
        waitUntilInvisible(confirmDeleteButton);
        waitForTableToSettle();
        return this;
    }

    public SystemUsersPage cancelDelete() {
        click(cancelDeleteButton);
        return this;
    }

    // ---------- Internals ----------

    private By usernameCellLocator(String username) {
        return By.xpath("//div[contains(@class,'oxd-table-cell') and normalize-space()='" + username + "']");
    }

    private WebElement findRowByUsername(String username) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//div[contains(@class,'oxd-table-row')][.//div[contains(@class,'oxd-table-cell') and normalize-space()='"
                        + username + "']]")));
    }

    private void selectFromCustomDropdown(By trigger, String visibleText) {
        click(trigger);
        List<WebElement> options = waitVisibleAll(dropdownOptionsList);
        WebElement match = options.stream()
                .filter(option -> option.getText().trim().equalsIgnoreCase(visibleText))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Dropdown option not found: " + visibleText));
        match.click();
    }

    /**
     * The results table re-renders after Search/Reset/Delete; a short, bounded
     * wait for either "No Records Found" or at least one row avoids asserting
     * against a stale/empty intermediate DOM state.
     */
    private void waitForTableToSettle() {
        try {
            new org.openqa.selenium.support.ui.WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
                    .until(d -> isDisplayedSafely(noRecordsFound) || !d.findElements(tableRows).isEmpty());
        } catch (Exception ignored) {
            // leave assertions in the test to surface the real failure
        }
    }
}

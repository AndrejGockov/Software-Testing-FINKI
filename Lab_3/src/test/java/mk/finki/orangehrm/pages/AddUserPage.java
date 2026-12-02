package mk.finki.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * Page Object for the "Add User" form (Admin > User Management > System Users > Add).
 * The same form/layout is used for Add and Edit, so this class models the form controls only.
 */
public class AddUserPage extends BasePage {

    // Custom dropdown/input fields are identified via their preceding <label>:
    // the label's own parent <div> (the "label container") has a following
    // sibling <div> (the "control container") that holds the actual input/
    // select control. This mirrors OrangeHRM's oxd-input-group markup
    //   <div class="oxd-input-group">
    //     <div class="oxd-label-container"><label>...</label></div>
    //     <div class="oxd-input ...">(the real control)</div>
    //   </div>
    // and is more resilient than anchoring on a specific ancestor CSS class,
    // which can change between OrangeHRM releases.
    private final By userRoleDropdownTrigger =
            By.xpath("//label[text()='User Role']/../following-sibling::div[1]//div[contains(@class,'oxd-select-text')]");
    private final By statusDropdownTrigger =
            By.xpath("//label[text()='Status']/../following-sibling::div[1]//div[contains(@class,'oxd-select-text')]");
    private final By employeeNameInput =
            By.xpath("//label[text()='Employee Name']/../following-sibling::div[1]//input");
    private final By usernameInput =
            By.xpath("//label[text()='Username']/../following-sibling::div[1]//input");
    private final By passwordInput =
            By.xpath("//label[text()='Password']/../following-sibling::div[1]//input");
    private final By confirmPasswordInput =
            By.xpath("//label[text()='Confirm Password']/../following-sibling::div[1]//input");

    private final By dropdownOptionsList = By.cssSelector(".oxd-select-dropdown span");
    // Use a substring class match (class*=) instead of a single exact class
    // name: it covers "oxd-autocomplete-option", "...-option-wrapper", and
    // any similar variant without having to re-guess the precise name again.
    private final By employeeAutocompleteOptions =
            By.cssSelector(".oxd-autocomplete-dropdown li, .oxd-autocomplete-dropdown div[class*='oxd-autocomplete-option']");

    private final By saveButton = By.xpath("//button[normalize-space()='Save']");
    private final By cancelButton = By.xpath("//button[normalize-space()='Cancel']");

    private final By fieldErrorMessages = By.cssSelector(".oxd-input-field-error-message, .oxd-text--toast-message");
    private final By successToast = By.cssSelector(".oxd-toast-content");

    public AddUserPage(WebDriver driver, long timeoutSeconds) {
        super(driver, timeoutSeconds);
        waitVisible(usernameInput);
    }

    public AddUserPage selectUserRole(String role) {
        selectFromCustomDropdown(userRoleDropdownTrigger, role);
        return this;
    }

    public AddUserPage selectStatus(String status) {
        selectFromCustomDropdown(statusDropdownTrigger, status);
        return this;
    }

    /**
     * Types into the Employee Name autocomplete field and waits for at
     * least one suggestion to appear (does not pick one yet).
     */
    public AddUserPage typeEmployeeName(String partialName) {
        type(employeeNameInput, partialName);
        waitVisibleAll(employeeAutocompleteOptions);
        return this;
    }

    /**
     * Selects a suggestion from the Employee Name autocomplete dropdown.
     * Picks a RANDOM match rather than always the first one: OrangeHRM
     * enforces a 1:1 relationship between an Employee and a System User
     * login, so always picking the same (first) employee across many test
     * runs risks permanently colliding with an employee that already has a
     * system user account left over from an earlier run (e.g. one whose own
     * cleanup failed) - which then makes every subsequent "Add User" using
     * that employee silently fail validation. Spreading selections across
     * the available matches makes that collision far less likely.
     */
    public AddUserPage selectFirstEmployeeSuggestion() {
        List<WebElement> options = waitVisibleAll(employeeAutocompleteOptions);
        WebElement choice = options.get(ThreadLocalRandom.current().nextInt(options.size()));
        choice.click();
        return this;
    }

    public AddUserPage typeUsername(String username) {
        type(usernameInput, username);
        return this;
    }

    public AddUserPage typePassword(String password) {
        type(passwordInput, password);
        return this;
    }

    public AddUserPage typeConfirmPassword(String confirmPassword) {
        type(confirmPasswordInput, confirmPassword);
        return this;
    }

    /**
     * Clicks Save. The caller is responsible for deciding afterwards whether
     * to expect success (navigation back to the list) or validation errors
     * (form stays open) via getFieldErrorMessages()/isSuccessToastDisplayed().
     */
    public void clickSave() {
        click(saveButton);
    }

    public void clickCancel() {
        click(cancelButton);
    }

    /**
     * True once the save succeeded. OrangeHRM navigates AWAY from the
     * /admin/saveSystemUser form on success (to the list or the new user's
     * own page) and keeps you on it - with an inline field error - on
     * failure. Checking navigation is more robust than matching only the
     * success toast's exact CSS class: the toast is transient UI chrome
     * that is easy to mistime and whose markup can change between
     * OrangeHRM releases, whereas "did we leave the save URL" is a stable,
     * binary signal of the actual outcome.
     */
    public boolean isSuccessToastDisplayed() {
        try {
            wait.until(d -> !d.getCurrentUrl().contains("/admin/saveSystemUser")
                    || isDisplayedSafely(successToast)
                    || !d.findElements(fieldErrorMessages).isEmpty());
        } catch (Exception ignored) {
            // fall through to the definitive check below regardless
        }
        return !driver.getCurrentUrl().contains("/admin/saveSystemUser");
    }

    /** Returns the text of every inline validation error currently shown on the form. */
    public List<String> getFieldErrorMessages() {
        return driver.findElements(fieldErrorMessages).stream()
                .map(WebElement::getText)
                .filter(text -> !text.isBlank())
                .collect(Collectors.toList());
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
}
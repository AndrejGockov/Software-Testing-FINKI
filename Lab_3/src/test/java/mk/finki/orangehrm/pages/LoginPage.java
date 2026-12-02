package mk.finki.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Page Object for https://opensource-demo.orangehrmlive.com/web/index.php/auth/login
 */
public class LoginPage extends BasePage {

    private final By usernameInput = By.cssSelector("input[name='username']");
    private final By passwordInput = By.cssSelector("input[name='password']");
    private final By loginButton = By.cssSelector("button[type='submit']");

    public LoginPage(WebDriver driver, long timeoutSeconds) {
        super(driver, timeoutSeconds);
    }

    /**
     * Logs in and waits for the dashboard to load, then returns the
     * System Users page object ready for navigation (navigate() still
     * needs to be called by the caller to actually open the Admin module).
     */
    public void login(String username, String password) {
        type(usernameInput, username);
        type(passwordInput, password);
        click(loginButton);
        wait.until(ExpectedConditions.urlContains("/dashboard"));
    }
}

package mk.finki.orangehrm.tests.common;

import io.github.bonigarcia.wdm.WebDriverManager;
import mk.finki.orangehrm.SeleniumTestApplication;
import mk.finki.orangehrm.config.AppProperties;
import mk.finki.orangehrm.config.SeleniumProperties;
import mk.finki.orangehrm.pages.LoginPage;
import mk.finki.orangehrm.pages.SystemUsersPage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Duration;

/**
 * Parent of every test class.
 *
 * Responsibilities:
 *  - Loads the Spring ApplicationContext so AppProperties/SeleniumProperties
 *    (externalized config from application.yml) can be injected.
 *  - Creates a FRESH WebDriver (fresh browser session) before each @Test and
 *    quits it afterwards. A brand-new session per test is what makes tests
 *    independent of execution order and of each other's side effects.
 *  - Logs in as Admin and navigates to the System Users screen, since every
 *    one of the three required functionalities (add/search/delete users)
 *    starts from that screen.
 */
@SpringBootTest(classes = SeleniumTestApplication.class)
public abstract class BaseTest {

    @Autowired
    protected AppProperties appProperties;

    @Autowired
    protected SeleniumProperties seleniumProperties;

    protected WebDriver driver;
    protected SystemUsersPage systemUsersPage;

    @BeforeEach
    void setUpDriverAndLogin() {
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        if (seleniumProperties.isHeadless()) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1920,1080");
        options.addArguments("--remote-allow-origins=*");

        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(seleniumProperties.getImplicitWaitSeconds()));

        driver.get(appProperties.getBaseUrl() + "/auth/login");
        LoginPage loginPage = new LoginPage(driver, seleniumProperties.getExplicitWaitSeconds());
        loginPage.login(appProperties.getAdmin().getUsername(), appProperties.getAdmin().getPassword());

        systemUsersPage = new SystemUsersPage(driver, seleniumProperties.getExplicitWaitSeconds())
                .open(appProperties.getBaseUrl());
    }

    @AfterEach
    void tearDownDriver() {
        if (driver != null) {
            driver.quit();
        }
    }
}

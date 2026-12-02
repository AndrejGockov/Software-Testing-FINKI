package mk.finki.orangehrm.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

// Binds the "selenium.*" section of application.yml
@ConfigurationProperties(prefix = "selenium")
public class SeleniumProperties {

    private String browser = "chrome";
    private boolean headless = false;
    private long implicitWaitSeconds = 5;
    private long explicitWaitSeconds = 15;

    public String getBrowser() {
        return browser;
    }

    public void setBrowser(String browser) {
        this.browser = browser;
    }

    public boolean isHeadless() {
        return headless;
    }

    public void setHeadless(boolean headless) {
        this.headless = headless;
    }

    public long getImplicitWaitSeconds() {
        return implicitWaitSeconds;
    }

    public void setImplicitWaitSeconds(long implicitWaitSeconds) {
        this.implicitWaitSeconds = implicitWaitSeconds;
    }

    public long getExplicitWaitSeconds() {
        return explicitWaitSeconds;
    }

    public void setExplicitWaitSeconds(long explicitWaitSeconds) {
        this.explicitWaitSeconds = explicitWaitSeconds;
    }
}

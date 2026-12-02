package mk.finki.orangehrm.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

// Binds the "app.*" section of application.yml.
// Keeps the base URL and admin credentials here
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private String baseUrl;
    private Admin admin = new Admin();

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public Admin getAdmin() {
        return admin;
    }

    public void setAdmin(Admin admin) {
        this.admin = admin;
    }

    public static class Admin {
        private String username;
        private String password;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}

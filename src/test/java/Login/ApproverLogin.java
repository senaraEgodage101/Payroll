package Login;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.Duration;

public class ApproverLogin extends TestBase {

    // ---------- Locators ----------
    private static final By LOGIN_FORM       = By.id("loginForm");
    private static final By USER_INPUT       = By.id("usernameUserInput");
    private static final By PASS_INPUT       = By.id("password");
    private static final By SIGNIN_BTN       = By.id("sign-in-button");

    private static final By GENERIC_ERR      = By.id("error-msg");
    private static final By USERNAME_ERR_TXT = By.id("usernameErrorText");
    private static final By PASSWORD_ERR_TXT = By.id("passwordErrorText");

    // ---------- Static messages ----------
    private static final String USER_EMPTY_MSG = "Username cannot be empty.";
    private static final String PASS_EMPTY_MSG = "Password cannot be empty.";

    // ---------- Wait ----------
    private WebDriverWait waitShort() {
        return new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ---------- Helpers ----------
    private By dashboardText(String text) {
        return By.xpath("//*[normalize-space()='" + text + "']");
    }

    private void openLogin() {
        driver.get(ConfigReader.get("base.url"));
        waitShort().until(ExpectedConditions.visibilityOfElementLocated(LOGIN_FORM));
        waitShort().until(ExpectedConditions.visibilityOfElementLocated(USER_INPUT));
        waitShort().until(ExpectedConditions.visibilityOfElementLocated(PASS_INPUT));
    }

    private void type(By locator, String value) {
        WebElement el = waitShort().until(ExpectedConditions.visibilityOfElementLocated(locator));
        el.clear();
        el.sendKeys(value == null ? "" : value);
    }

    private void click(By locator) {
        waitShort().until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    private boolean isPresent(By by) {
        return !driver.findElements(by).isEmpty();
    }

    private void login(String username, String password) {
        type(USER_INPUT, username);
        type(PASS_INPUT, password);
        click(SIGNIN_BTN);
    }

    /** Wait until one of the result states appears (dashboard OR any error/validation). */
    private void waitForResult(String expectedDashText) {
        waitShort().until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(dashboardText(expectedDashText)),
                ExpectedConditions.visibilityOfElementLocated(GENERIC_ERR),
                ExpectedConditions.visibilityOfElementLocated(USERNAME_ERR_TXT),
                ExpectedConditions.visibilityOfElementLocated(PASSWORD_ERR_TXT)
        ));
        if (isPresent(dashboardText(expectedDashText))) {
            try {
                Thread.sleep(10_000); // 10 seconds
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    // ---------- Data ----------
    @DataProvider(name = "loginCombos")
    public Object[][] loginCombos() {
        String validUser = ConfigReader.get("validApprover1.username");
        String validPass = ConfigReader.get("validApprover1.password");

        return new Object[][]{
                { "both invalid",        "invalid.user@example.com",  "wrong123", false },
                { "valid user bad pass", validUser,                   "wrong123", false },
                { "bad user valid pass", "invalid.user@example.com",  validPass,  false },
                { "empty user",          "",                          validPass,  false },
                { "empty pass",          validUser,                   "",         false },
                { "both empty",          "",                          "",         false }
        };
    }

    // ---------- Parametrized test ----------
    @Test()
    public void validApproverLogin() {
        openLogin();
        String username =ConfigReader.get("validApprover1.username");
        String password = ConfigReader.get("validApprover1.password");
        Boolean expectSuccess = true;
        type(USER_INPUT, username);
        type(PASS_INPUT, password);
        click(SIGNIN_BTN);

        String dash = ConfigReader.get("approver.dashboardText");
        waitForResult(dash);

        boolean onDashboard = isPresent(dashboardText(dash));
        boolean hasGeneric  = isPresent(GENERIC_ERR);

        if (expectSuccess) {
            Assert.assertTrue(onDashboard, "[ " + "bath valid" + " ] Expected to land on dashboard.");
            Assert.assertFalse(hasGeneric,  "[ " + "bath valid" + " ] Unexpected generic error.");
        } else {
            Assert.assertFalse(onDashboard, "[ " + "bath valid" + " ] Should not land on dashboard.");

            // Field-level messages for empty inputs
            if (username.isEmpty()) {
                String actual = driver.findElement(USERNAME_ERR_TXT).getText().trim();
                Assert.assertEquals(actual, USER_EMPTY_MSG, "[ " + "bath valid" + " ] Username error mismatch.");
            }
            if (password.isEmpty()) {
                String actual = driver.findElement(PASSWORD_ERR_TXT).getText().trim();
                Assert.assertEquals(actual, PASS_EMPTY_MSG, "[ " + "bath valid" + " ] Password error mismatch.");
            }
        }
    }

    @Test(dataProvider = "loginCombos")
    public void invalidApproverLogin (String caseName, String username, String password, boolean expectSuccess) {
        openLogin();
        login(username, password);

        String dash = ConfigReader.get("approver.dashboardText");
        waitForResult(dash);

        boolean onDashboard = isPresent(dashboardText(dash));
        boolean hasGeneric  = isPresent(GENERIC_ERR);

        if (expectSuccess) {
            Assert.assertTrue(onDashboard, "[ " + caseName + " ] Expected to land on dashboard.");
            Assert.assertFalse(hasGeneric,  "[ " + caseName + " ] Unexpected generic error.");
        } else {
            Assert.assertFalse(onDashboard, "[ " + caseName + " ] Should not land on dashboard.");

            // Field-level messages for empty inputs
            if (username.isEmpty()) {
                String actual = driver.findElement(USERNAME_ERR_TXT).getText().trim();
                Assert.assertEquals(actual, USER_EMPTY_MSG, "[ " + caseName + " ] Username error mismatch.");
            }
            if (password.isEmpty()) {
                String actual = driver.findElement(PASSWORD_ERR_TXT).getText().trim();
                Assert.assertEquals(actual, PASS_EMPTY_MSG, "[ " + caseName + " ] Password error mismatch.");
            }
        }
    }
}

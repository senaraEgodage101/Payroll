package CheckerPage;

import Login.TestBase;      // your base with WebDriver setup
import Login.ConfigReader;  // your existing config reader
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

public class CheckerPage extends TestBase {

    private WebDriverWait shortWait() {
        return new WebDriverWait(driver, Duration.ofSeconds(15));
    }
    private WebElement el(By by) {
        return shortWait().until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    // Locators
    private static final By USERNAME_INPUT = By.id("usernameUserInput");
    private static final By PASSWORD_INPUT = By.id("password");
    private static final By SIGNIN_BUTTON  = By.id("sign-in-button");

    private By dashboardText(String text) {
        return By.xpath("//*[normalize-space()='" + text + "']");
    }


    public void loginChecker() {
        // 1) Get values from config.properties
        String checkerUser = ConfigReader.get("validChecker2.username");
        String checkerPass = ConfigReader.get("validChecker2.password");
        String loginUrl    = ConfigReader.get("base.url"); // adjust if you have a separate login URL

        // 2) Open login page
        driver.get(loginUrl);

        // 3) Enter credentials
        el(USERNAME_INPUT).sendKeys(checkerUser);
        el(PASSWORD_INPUT).sendKeys(checkerPass);

        // 4) Click Sign in
        el(SIGNIN_BUTTON).click();

        String expectedDash = ConfigReader.get("checker.dashboardText");
        new WebDriverWait(driver, Duration.ofSeconds(20))
                .until(ExpectedConditions.visibilityOfElementLocated(dashboardText(expectedDash)));

        Assert.assertEquals(
                driver.findElement(dashboardText(expectedDash)).getText().trim(),
                expectedDash
        );

    }
}

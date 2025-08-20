package AdminPage;

import Login.ConfigReader;
import Login.TestBase;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;

public class CanNotBlockUserTest extends TestBase {

    private WebDriverWait wait;
    private static final String BASE_URL    = ConfigReader.get("base.url");
    private static final String ADMIN_EMAIL = ConfigReader.get("validAdmin1.username");
    private static final String ADMIN_PASS  = ConfigReader.get("validAdmin1.password");
    private static final By USERNAME = By.id("usernameUserInput");
    private static final By PASSWORD = By.id("password");
    private static final By SIGN_IN  = By.id("sign-in-button");
    // ---------------- Locators (as provided) ----------------
    private static final By BLOCK_BTN_APPROVER = By.xpath("//*[@id=\"root\"]/div/div[3]/div/div/div/div/div[3]/table/tbody/tr[1]/td[6]/button");
    private static final By BLOCK_BTN_CHECKER = By.xpath("//*[@id=\"root\"]/div/div[3]/div/div/div/div/div[3]/table/tbody/tr[2]/td[6]/button");
    private static final By BLOCK_BTN_MAKER = By.xpath("//*[@id=\"root\"]/div/div[3]/div/div/div/div/div[3]/table/tbody/tr[3]/td[6]/button");
    private static final By SUCCESS_TOAST = By.xpath("//*[@id='root']/div/div[3]/div/div/div/div/div[3]/p");
    private static final By ACTIVATIVE_TABLE = By.xpath("//*[@id=\"root\"]/div/div[3]/div/div/div/div/div[1]/p");
    private static final String EXPECTED_TEXT_APPROVER = "The number of users in the Approver category needs to be between 1 and 10. Please add another Approver if you are below the minimum number of Approvers.";
    private static final String EXPECTED_TEXT_CHECKER = "The number of users in the Checker category needs to be between 1 and 10. Please add another Checker if you are below the minimum number of Checkers.";
    private static final String EXPECTED_TEXT_MAKER =  "The number of users in the Maker category needs to be between 1 and 10. Please add another Maker if you are below the minimum number of Makers.";
    @BeforeMethod
    public void openAndLogin() {
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.get(BASE_URL);

        type(USERNAME, ADMIN_EMAIL);
        type(PASSWORD, ADMIN_PASS);
        clickAndPause(SIGN_IN);

        // open the user menu so we can click "Register Enterprise User"
        clickAndPause(ACTIVATIVE_TABLE);
        wait.until(ExpectedConditions.visibilityOfElementLocated(ACTIVATIVE_TABLE));
    }

    private void clickAndPause(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
        sleep(4000); // tiny pause so you can see the click happen
    }
    private void type(By locator, String value) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        el.clear();
        el.sendKeys(value);
    }

    // ---------------- Helpers ----------------
    private WebElement waitVisible(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    private WebElement waitClickable(By by) {
        return wait.until(ExpectedConditions.elementToBeClickable(by));
    }

    private void click(By by) {
        waitClickable(by).click();
    }

    // ---------------- Test ----------------
    @Test(description = "Delete action is disabled when the organization has exactly one approver.")
    public void canNotBlockApprover() {

        // 1) Click delete on row
        click(BLOCK_BTN_APPROVER);

        // Wait until the success toast element is visible (displayed on screen)
        WebElement toastElement = wait.until(ExpectedConditions.visibilityOfElementLocated(SUCCESS_TOAST));

        // Assert it is displayed before reading text
        Assert.assertTrue(toastElement.isDisplayed(), "Success toast is not displayed.");

        // Now get the text and assert
        String toastText = toastElement.getText().trim();
        Assert.assertEquals(toastText, EXPECTED_TEXT_APPROVER, "Success toast mismatch.");



    }

    @Test(description = "Delete action is disabled when the organization has exactly one checker.")
    public void canNotBlockChecker() {

        // 1) Click delete on row
        click(BLOCK_BTN_CHECKER);

        // Wait until the success toast element is visible (displayed on screen)
        WebElement toastElement = wait.until(ExpectedConditions.visibilityOfElementLocated(SUCCESS_TOAST));

        // Assert it is displayed before reading text
        Assert.assertTrue(toastElement.isDisplayed(), "Success toast is not displayed.");

        // Now get the text and assert
        String toastText = toastElement.getText().trim();
        Assert.assertEquals(toastText, EXPECTED_TEXT_CHECKER, "Success toast mismatch.");

    }


    @Test(description = "Delete action is disabled when the organization has exactly one maker.")
    public void canNotBlockMaker() {

        // 1) Click delete on row
        click(BLOCK_BTN_MAKER);

        // Wait until the success toast element is visible (displayed on screen)
        WebElement toastElement = wait.until(ExpectedConditions.visibilityOfElementLocated(SUCCESS_TOAST));

        // Assert it is displayed before reading text
        Assert.assertTrue(toastElement.isDisplayed(), "Success toast is not displayed.");

        // Now get the text and assert
        String toastText = toastElement.getText().trim();
        Assert.assertEquals(toastText, EXPECTED_TEXT_MAKER, "Success toast mismatch.");

    }
   private void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }
}



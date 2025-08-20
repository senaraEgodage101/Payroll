package AdminPage;

import Login.ConfigReader;
import Login.TestBase;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.*;

import java.time.Duration;

public class DeleteInvitationTest extends TestBase {

    private WebDriverWait wait;
    private static final String BASE_URL    = ConfigReader.get("base.url");
    private static final String ADMIN_EMAIL = ConfigReader.get("admin.email");
    private static final String ADMIN_PASS  = ConfigReader.get("admin.password");
    private static final By USERNAME = By.id("usernameUserInput");
    private static final By PASSWORD = By.id("password");
    private static final By SIGN_IN  = By.id("sign-in-button");
    private static final By DELETE_BTN = By.xpath("//*[@id='root']/div/div[3]/div/div/div/div/div[3]/table/tbody/tr[1]/td[6]/button");
    private static final By CONFIRM_BTN = By.xpath("//footer//button[normalize-space()='Confirm']");
    private static final By SUCCESS_TOAST = By.xpath("//*[@id='toast-1-title']");
    private static final By ROW = By.xpath("//*[@id='root']/div/div[3]/div/div/div/div/div[3]/table/tbody/tr[1]");
    private static final By ACTIVATION_PENDING_TABLE = By.xpath("//*[@id='root']/div/div[1]/a[2]/div/p");
    private static final String EXPECTED_SUCCESS_TEXT = "Delete invitation successfully.";

    @BeforeMethod
    public void openAndLogin() {
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.get(BASE_URL);

        type(USERNAME, ADMIN_EMAIL);
        type(PASSWORD, ADMIN_PASS);
        clickAndPause(SIGN_IN);

        // open the user menu so we can click "Register Enterprise User"
        clickAndPause(ACTIVATION_PENDING_TABLE);
        wait.until(ExpectedConditions.visibilityOfElementLocated(ACTIVATION_PENDING_TABLE));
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
    @Test
    public void deleteInvitation_Row7_Succeeds() {

        WebElement row7Before = waitVisible(ROW);

        // 1) Click delete on row
        click(DELETE_BTN);


        // Wait for the modal confirm/delete button to be visible and clickable
        WebElement confirmButton = wait.until(ExpectedConditions.elementToBeClickable(CONFIRM_BTN));
        confirmButton.click();


        // Wait until the success toast element is visible (displayed on screen)
        WebElement toastElement = wait.until(ExpectedConditions.visibilityOfElementLocated(SUCCESS_TOAST));

        // Assert it is displayed before reading text
        Assert.assertTrue(toastElement.isDisplayed(), "Success toast is not displayed.");

        // Now get the text and assert
        String toastText = toastElement.getText().trim();
        Assert.assertEquals(toastText, EXPECTED_SUCCESS_TEXT, "Success toast mismatch.");


        // 5) Verify the deleted row is removed (original DOM node becomes stale)
        boolean stale = wait.until(ExpectedConditions.stalenessOf(row7Before));
        Assert.assertTrue(stale, "Row 7 element is still present after deletion.");
    }
    private void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }
}

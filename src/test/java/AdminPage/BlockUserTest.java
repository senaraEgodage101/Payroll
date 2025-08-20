
package AdminPage;

import Login.ConfigReader;
import Login.TestBase;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import java.util.List;

import java.time.Duration;

public class BlockUserTest extends TestBase {

    private WebDriverWait wait;
    private static final String BASE_URL    = ConfigReader.get("base.url");
    private static final String ADMIN_EMAIL = ConfigReader.get("block.username");
    private static final String ADMIN_PASS  = ConfigReader.get("block.password");
    private static final By USERNAME = By.id("usernameUserInput");
    private static final By PASSWORD = By.id("password");
    private static final By SIGN_IN  = By.id("sign-in-button");

    // ---------------- Locators (as provided) ----------------
    private static final By BLOCK_BTN = By.xpath("//*[@id=\"root\"]/div/div[3]/div/div/div/div/div[3]/table/tbody/tr[1]/td[6]/button");
    private static final By ACTIVATIVE_TABLE = By.xpath("//*[@id=\"root\"]/div/div[3]/div/div/div/div/div[1]/p");
    private static final By CONFIRM_BTN = By.xpath("//footer//button[normalize-space()='Confirm']");
    private static final By BLOCK_MSG = By.xpath("//*[@id=\"toast-1-title\"]");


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

    private static final By TABLE_ROWS = By.xpath("//*[@id='root']//table/tbody/tr");

    // Index of the "Action" column (6th in your case, 1-based)
    private static final int ACTION_COL_INDEX = 6;

    protected WebDriverWait getWait(int seconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(seconds));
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
    @Test(description = "Block User.")
    public void blockUser() {
        List<WebElement> rows = getWait(30).until(ExpectedConditions.visibilityOfAllElementsLocatedBy(TABLE_ROWS));

        for (int i = 1; i <= rows.size(); i++) {
            // XPath for the button in the 6th column of row[i]
            By buttonLocator = By.xpath("//*[@id='root']/div/div[3]/div/div/div/div/div[3]/table/tbody/tr[" + i + "]/td[6]/button");

            WebElement button = driver.findElement(buttonLocator);
            String btnText = button.getText().trim();

            if (btnText.equalsIgnoreCase("Block")) {
                click(buttonLocator);
                click(CONFIRM_BTN);
                wait.until(ExpectedConditions.visibilityOfElementLocated(BLOCK_MSG));
                String actual = driver.findElement(BLOCK_MSG).getText().trim();
                Assert.assertEquals(actual, "User blocked successfully.");
                System.out.println("Clicked Block button at row: " + i);
                break; // remove this if you want to click all "Block" buttons
            }


        }

    }


    @Test(description = "Block User.")
    public void unblockUser() {
        List<WebElement> rows = getWait(30).until(ExpectedConditions.visibilityOfAllElementsLocatedBy(TABLE_ROWS));

        for (int i = 1; i <= rows.size(); i++) {
            // XPath for the button in the 6th column of row[i]
            By buttonLocator = By.xpath("//*[@id='root']/div/div[3]/div/div/div/div/div[3]/table/tbody/tr[" + i + "]/td[6]/button");

            WebElement button = driver.findElement(buttonLocator);
            String btnText = button.getText().trim();

            if (btnText.equalsIgnoreCase("Unblock")) {
                click(buttonLocator);
                click(CONFIRM_BTN);
                wait.until(ExpectedConditions.visibilityOfElementLocated(BLOCK_MSG));
                String actual = driver.findElement(BLOCK_MSG).getText().trim();
                Assert.assertEquals(actual, "User unblocked successfully.");
                System.out.println("Clicked Block button at row: " + i);
                break; // remove this if you want to click all "Block" buttons
            }


        }

    }

    private void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }
}




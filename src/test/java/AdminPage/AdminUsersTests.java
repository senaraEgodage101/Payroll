
package AdminPage;

import Login.ConfigReader;
import Login.TestBase;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AdminUsersTests extends TestBase {

    // ---------- Config ----------
    private static final String BASE_URL    = ConfigReader.get("base.url");
    private static final String ADMIN_EMAIL = ConfigReader.get("admin.email");
    private static final String ADMIN_PASS  = ConfigReader.get("admin.password");

    private static final String EXPECTED_BU_NAME    = ConfigReader.get("expected.bu.name");
    private static final String EXPECTED_BU_CODE    = ConfigReader.get("expected.bu.code");
    private static final String EXPECTED_PAY_METHOD = ConfigReader.get("expected.pay.method");

    private WebDriverWait wait;

    // ---------- Locators (UNCHANGED) ----------
    // Login
    private static final By USERNAME = By.id("usernameUserInput");
    private static final By PASSWORD = By.id("password");
    private static final By SIGN_IN  = By.id("sign-in-button");

    // Menu → Register Enterprise User
    private static final By ACTIVE_USERS_MENU      = By.xpath("//*[@id='menu-button-7']");
    private static final By REGISTER_USER_OPEN_BTN = By.xpath("//*[@id='menu-list-7-menuitem-3']");


    // Modal fields
    private static final By EMAIL_INPUT     = By.xpath("//*[@id='field-19']");
    private static final By FIRSTNAME_INPUT = By.xpath("//*[@id='field-20']");
    private static final By LASTNAME_INPUT  = By.xpath("//*[@id='field-21']");
    private static final By BU_NAME_INPUT   = By.xpath("//*[@id='field-22']");
    private static final By BU_CODE_INPUT   = By.xpath("//*[@id='field-23']");
    private static final By PAY_METHOD_VIEW = By.xpath("//*[@id='field-24']");
    private static final By ROLE_SELECT     = By.xpath("//*[@id='field-25']");
    private static final By REGISTER_SUBMIT = By.xpath("//*[@id='chakra-modal-17']/footer/button[2]");


    private static final By SUCCESS_TOAST        = By.xpath("//*[contains(@class,'toast') or contains(@class,'alert')][contains(.,'uccess') or contains(.,'registered') or contains(.,'Successfully')]");


    private static final By COUNT_MAKER    = By.xpath("//*[contains(normalize-space(),'Business Maker')]/following::span[1]");
    private static final By COUNT_CHECKER  = By.xpath("//*[contains(normalize-space(),'Business Checker')]/following::span[1]");
    private static final By COUNT_APPROVER = By.xpath("//*[contains(normalize-space(),'Business Approver')]/following::span[1]");
    private static final By SEARCH_INPUT   = By.xpath("//*[@id='root']/div/div[3]/div/div/div/div/div[2]/div[1]/div/input");
    private static final By TABLE          = By.xpath("//*[@id='root']/div/div[3]/div/div/div/div/div[1]/p");

    // ---------- Setup ----------
    @BeforeMethod
    public void openAndLogin() {
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.get(BASE_URL);

        processWait(USERNAME, ADMIN_EMAIL);
        processWait(PASSWORD, ADMIN_PASS);
        clickAndPause(SIGN_IN);

        // open the user menu so we can click "Register Enterprise User"
        clickAndPause(ACTIVE_USERS_MENU);
        wait.until(ExpectedConditions.visibilityOfElementLocated(REGISTER_USER_OPEN_BTN));
    }


    // ---------- Tests (three simple ones) ----------
    @Test(priority = 1)
    public void register_Business_Maker_shows_success_toast() {
        registerEnterpriseUserAndVerifyToast("Business Maker");
    }

    @Test(priority = 2)
    public void register_Business_Checker_shows_success_toast() {
        registerEnterpriseUserAndVerifyToast("Business Checker");
    }

    @Test(priority = 3)
    public void register_Business_Approver_shows_success_toast() {
        registerEnterpriseUserAndVerifyToast("Business Approver");
    }
    // --- NEW: parse integer text safely (handles commas/spaces) ---
    private int getInt(By locator) {
        String raw = getText(locator).replaceAll("[^0-9]", "");
        return raw.isEmpty() ? 0 : Integer.parseInt(raw);
    }

    // --- NEW: wait until the role count increases by +1 ---



    // ---------- Core flow (short & clear) ----------
   private void registerEnterpriseUserAndVerifyToast(String roleText) {
        // Open Register modal (wait for inputs, not the dynamic header id)
        clickAndPause(REGISTER_USER_OPEN_BTN);
        wait.until(ExpectedConditions.visibilityOfElementLocated(EMAIL_INPUT));

        // Unique data
        String stamp   = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss").format(LocalDateTime.now());
        String first   = stamp + " ";
        String last    = roleText.replace("Business ", "");
        String email   = ("senara.egodage+" + last.toLowerCase() + "_" + stamp + "@101digital.io").replace(" ", "");

        // Fill the form
        processWait(EMAIL_INPUT,     email);
        processWait(FIRSTNAME_INPUT, first);
        processWait(LASTNAME_INPUT,  last);

        // Quick sanity checks for auto-filled values
        Assert.assertEquals(getValue(BU_NAME_INPUT), EXPECTED_BU_NAME, "Unexpected BU Name");
        Assert.assertEquals(getValue(BU_CODE_INPUT), EXPECTED_BU_CODE, "Unexpected BU Code");
        Assert.assertTrue(getText(PAY_METHOD_VIEW).contains(EXPECTED_PAY_METHOD), "Unexpected Pay Method");

        // Select role (works for <select> and custom dropdown)
        selectRoleOption(ROLE_SELECT, roleText);

        // Submit & verify success message
        clickAndPause(REGISTER_SUBMIT);

        // prefer the exact id when present, fall back to generic toast if needed
        WebElement toast = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[@id='toast-1-title']")));
        String toastText = toast.getText().trim();
        Assert.assertEquals(toastText, "Enterprise User registered successfully.", "Unexpected success message");


        // also ensure a toast actually appeared (defensive)
        wait.until(ExpectedConditions.visibilityOfElementLocated(SUCCESS_TOAST));
    }

    // ---------- Tiny helpers (simple + readable) ----------
    private void clickAndPause(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
        sleep(4000); // tiny pause so you can see the click happen
    }

    private void processWait(By locator, String value) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        el.clear();
        el.sendKeys(value);
    }

    private String getValue(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).getAttribute("value");
    }

    private String getText(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).getText();
    }

    private void selectRoleOption(By dropdown, String visibleText) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(dropdown));
        if ("select".equalsIgnoreCase(el.getTagName())) {
            new Select(el).selectByVisibleText(visibleText);
        } else {
            el.click();
            // option in custom list
            By option = By.xpath(
                    "//div[@role='option' or @role='listbox']//div[normalize-space()='" + visibleText + "']" +
                            " | //li[normalize-space()='" + visibleText + "']"
            );
            clickAndPause(option);
        }
    }

    private void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }
}


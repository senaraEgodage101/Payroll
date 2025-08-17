package AdminPage;

import Login.ConfigReader;
import Login.TestBase;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public abstract class AdminUsersBase extends TestBase {

    // ---------- Config ----------
    protected static final String BASE_URL    = ConfigReader.get("base.url");
    protected static final String ADMIN_EMAIL = ConfigReader.get("admin.email");
    protected static final String ADMIN_PASS  = ConfigReader.get("admin.password");

    protected static final String EXPECTED_BU_NAME    = ConfigReader.get("expected.bu.name");
    protected static final String EXPECTED_BU_CODE    = ConfigReader.get("expected.bu.code");
    protected static final String EXPECTED_PAY_METHOD = ConfigReader.get("expected.pay.method");

    protected WebDriverWait wait;

    // ---------- Locators (UNCHANGED) ----------
    // Login
    protected static final By USERNAME = By.id("usernameUserInput");
    protected static final By PASSWORD = By.id("password");
    protected static final By SIGN_IN  = By.id("sign-in-button");

    // Menu → Register Enterprise User
    protected static final By ACTIVE_USERS_MENU      = By.xpath("//*[@id='menu-button-7']");
    protected static final By REGISTER_USER_OPEN_BTN = By.xpath("//*[@id='menu-list-7-menuitem-3']");

    // Modal fields
    protected static final By EMAIL_INPUT     = By.xpath("//*[@id='field-19']");
    protected static final By FIRSTNAME_INPUT = By.xpath("//*[@id='field-20']");
    protected static final By LASTNAME_INPUT  = By.xpath("//*[@id='field-21']");
    protected static final By BU_NAME_INPUT   = By.xpath("//*[@id='field-22']");
    protected static final By BU_CODE_INPUT   = By.xpath("//*[@id='field-23']");
    protected static final By PAY_METHOD_VIEW = By.xpath("//*[@id='field-24']");
    protected static final By ROLE_SELECT     = By.xpath("//*[@id='field-25']");
    protected static final By REGISTER_SUBMIT = By.xpath("//*[@id='chakra-modal-17']/footer/button[2]");
    private static final By SUCCESS_TOAST     = By.xpath("//*[contains(@class,'toast') or contains(@class,'alert')][contains(.,'uccess') or contains(.,'registered') or contains(.,'Successfully')]");

    protected static final By COUNT_MAKER    = By.xpath("//*[contains(normalize-space(),'Business Maker')]/following::span[1]");

    protected static final By COUNT_CHECKER  = By.xpath("//*[contains(normalize-space(),'Business Checker')]/following::span[1]");
    protected static final By COUNT_APPROVER = By.xpath("//*[contains(normalize-space(),'Business Approver')]/following::span[1]");

    // ---------- Setup ----------
    @BeforeMethod
    public void openAndLoginAsAdmin() {

        wait = new WebDriverWait(driver, Duration.ofSeconds(15)); // a touch more patient
        driver.get(BASE_URL);

        type(USERNAME, ADMIN_EMAIL);
        type(PASSWORD, ADMIN_PASS);
        clickAndPause(SIGN_IN);

        clickAndPause(ACTIVE_USERS_MENU);
        wait.until(ExpectedConditions.visibilityOfElementLocated(REGISTER_USER_OPEN_BTN));
    }

    // ---------- Public flows used by subclasses ----------
    protected void registerUserAndExpectSuccessToast(String roleText) {
        clickAndPause(REGISTER_USER_OPEN_BTN);
        wait.until(ExpectedConditions.visibilityOfElementLocated(EMAIL_INPUT));

        String stamp = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss").format(LocalDateTime.now());
        String first = stamp + " ";
        String last  = roleText.replace("Business ", "");
        String email = ("senara.egodage+" + last.toLowerCase() + "_" + stamp + "@101digital.io").replace(" ", "");

        type(EMAIL_INPUT, email);
        type(FIRSTNAME_INPUT, first);
        type(LASTNAME_INPUT,  last);

        Assert.assertEquals(getValue(BU_NAME_INPUT), EXPECTED_BU_NAME, "Unexpected BU Name");
        Assert.assertEquals(getValue(BU_CODE_INPUT), EXPECTED_BU_CODE, "Unexpected BU Code");
        Assert.assertTrue(getText(PAY_METHOD_VIEW).contains(EXPECTED_PAY_METHOD), "Unexpected Pay Method");

        selectRoleOption(ROLE_SELECT, roleText);
        clickAndPause(REGISTER_SUBMIT);

        //String text = getToastText(); // robust toast read
        WebElement toast = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[@id='toast-1-title']")));
        String toastText = toast.getText().trim();
        Assert.assertEquals(toastText, "Enterprise User registered successfully.", "Unexpected success message");


        // also ensure a toast actually appeared (defensive)
        wait.until(ExpectedConditions.visibilityOfElementLocated(SUCCESS_TOAST));
    }


    protected void clickAndPause(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
        sleep(3000); // small visual pause so you can see the action
    }

    protected void type(By locator, String value) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        el.clear();
        el.sendKeys(value);
    }

    protected String getValue(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).getAttribute("value");
    }

    protected String getText(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).getText();
    }

    protected void selectRoleOption(By dropdown, String visibleText) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(dropdown));
        if ("select".equalsIgnoreCase(el.getTagName())) {
            new Select(el).selectByVisibleText(visibleText);
        } else {
            el.click();
            By option = By.xpath(
                    "//div[@role='option' or @role='listbox']//div[normalize-space()='" + visibleText + "']" + " | //li[normalize-space()='" + visibleText + "']"
            );
            clickAndPause(option);
        }
    }

    protected void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }
}

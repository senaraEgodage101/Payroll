package ActiveDirectory;

import Login.ConfigReader;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

public class RegisterBusinessAdministrator extends AzureAD {

    /* ===================== Locators ===================== */
    private static final By MODAL_TITLE_REGISTER_BA =
            By.xpath("//header[normalize-space()='Register Business Administrator']");
    private static final By LOADING_SPINNER = By.cssSelector(".chakra-spinner");
    private static final By BUTTON_REGISTER_ENABLED =
            By.xpath("//button[normalize-space()='Register' and not(@disabled)]");

    // Form fields (data-testid are stable and test-friendly)
    private static final By FIELD_EMAIL              = By.cssSelector("[data-testid='email-create-enterprise']");
    private static final By FIELD_FIRST_NAME         = By.cssSelector("[data-testid='firstname-create-enterprise']");
    private static final By FIELD_LAST_NAME          = By.cssSelector("[data-testid='lastname-create-enterprise']");
    private static final By FIELD_BUSINESS_UNIT_NAME = By.cssSelector("[data-testid='bussinessUnitName-create-enterprise']");
    private static final By FIELD_BUSINESS_UNIT_CODE = By.cssSelector("[data-testid='bussinessUnitCode-create-enterprise']");
    private static final By SELECT_PAYMENT_METHOD    = By.cssSelector("[data-testid='paymentMethod-create-enterprise']");
    private static final By SELECT_PAYROLL_MANAGED_BY= By.cssSelector("[data-testid='payrollManagedBy-create-enterprise']");

    // Navigation
    private static final By BUTTON_PROFILE_MENU =
            By.cssSelector("button[id^='menu-button-'][aria-haspopup='menu']");
    private static final By MENUITEM_REGISTER_BA =
            By.xpath("//div[starts-with(@id,'menu-list-') and @role='menu']//*[normalize-space()='Register Business Administrator']");
    private static final By NAV_ACTIVE_ENTERPRISE_USERS =
            By.xpath("//*[normalize-space()='Active Enterprise Users']");

    /* ===================== Wait helpers ===================== */
    private WebDriverWait waitUntil() {
        return new WebDriverWait(driver, Duration.ofSeconds(20));
    }
    private WebElement waitForVisible(By locator) {
        return waitUntil().until(ExpectedConditions.visibilityOfElementLocated(locator));
    }
    private WebElement waitForClickable(By locator) {
        return waitUntil().until(ExpectedConditions.elementToBeClickable(locator));
    }

    /* ===================== Small actions ===================== */
    private void clickElement(By locator) {
        WebElement element = waitForClickable(locator);
        try {
            element.click();
        } catch (Exception ignored) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }

    private void enterText(By locator, String text) {
        WebElement field = waitForVisible(locator);
        field.clear();
        field.sendKeys(text);
    }

    /** Ensures value sticks even if the form re-renders after dropdown changes. */
    private void setTextAndEnsureValue(By locator, String value) {
        WebElement field = waitForVisible(locator);
        field.clear();
        field.sendKeys(value);

        if (!value.equals(field.getAttribute("value"))) {
            ((JavascriptExecutor) driver).executeScript(
                    "const el=arguments[0],v=arguments[1];" +
                            "el.value=''; el.dispatchEvent(new Event('input',{bubbles:true}));" +
                            "el.value=v;  el.dispatchEvent(new Event('input',{bubbles:true}));" +
                            "el.dispatchEvent(new Event('change',{bubbles:true}));", field, value
            );
            waitUntil().until(d -> value.equals(field.getAttribute("value")));
        }
    }

    private void selectDropdownText(By locator, String visibleText) {
        new Select(waitForClickable(locator)).selectByVisibleText(visibleText);
    }

    private void assertToastTitleVisible(String expectedTitle) {
        // toast id is dynamic, so match by role + class + text
        By toastTitle = By.xpath(
                "//div[@role='alert']//div[contains(@class,'chakra-alert__title') and contains(normalize-space(),'" +
                        expectedTitle + "')]"
        );
        Assert.assertTrue(waitUntil().until(ExpectedConditions.visibilityOfElementLocated(toastTitle)).isDisplayed(),
                "Expected toast not shown: " + expectedTitle);
    }

    /* ===================== Test ===================== */
    @Test
    public void registerBusinessAdministrator_createsRow_and_showsSuccessToast() {
        loginViaAAD();
        openRegisterBusinessAdministratorModal();
        fillRegistrationFormAndSubmit();
        assertToastTitleVisible("Enterprise User registered successfully.");
        verifyEnterpriseUserRowInTable();
    }

    /* ===================== Steps ===================== */
    private void openRegisterBusinessAdministratorModal() {
        clickElement(BUTTON_PROFILE_MENU);
        clickElement(MENUITEM_REGISTER_BA);

        waitUntil().until(ExpectedConditions.visibilityOfElementLocated(MODAL_TITLE_REGISTER_BA));
        try {
            waitUntil().until(ExpectedConditions.invisibilityOfElementLocated(LOADING_SPINNER));
        } catch (TimeoutException ignored) {
            // spinner might not appear on fast environments
        }
    }

    private void fillRegistrationFormAndSubmit() {
        // 1) Email and names
        enterText(FIELD_EMAIL,      ConfigReader.get("regAdmin.email"));
        //waitUntil().until(ExpectedConditions.invisibilityOfElementLocated(FIELD_EMAIL));
        enterText(FIELD_FIRST_NAME, ConfigReader.get("regAdmin.firstName"));
        enterText(FIELD_LAST_NAME,  ConfigReader.get("regAdmin.lastName"));

        // 2) Dropdowns first (some UIs re-render after select changes)
        selectDropdownText(SELECT_PAYMENT_METHOD,     ConfigReader.get("regAdmin.paymentMethod"));     // Prepaid / Postpaid
        selectDropdownText(SELECT_PAYROLL_MANAGED_BY, ConfigReader.get("regAdmin.payrollManagedBy"));  // In-house HR / PSP / Shared Service

        // 3) Business Unit fields (verify they persist after any re-render)
        String buName = ConfigReader.get("regAdmin.businessUnit");
        String buCode = ConfigReader.get("regAdmin.businessUnitCode");
        if (buCode != null && buCode.length() > 15) buCode = buCode.substring(0, 15); // respect maxlength
        setTextAndEnsureValue(FIELD_BUSINESS_UNIT_NAME, buName);
        setTextAndEnsureValue(FIELD_BUSINESS_UNIT_CODE, buCode);

        // 4) Submit
        clickElement(BUTTON_REGISTER_ENABLED);

        // optional: wait for modal to close
        try {
            waitUntil().until(ExpectedConditions.invisibilityOfElementLocated(MODAL_TITLE_REGISTER_BA));
        } catch (TimeoutException ignored) {}
    }

    private void verifyEnterpriseUserRowInTable() {
        // Navigate to the list if the side link is present
        if (!driver.findElements(NAV_ACTIVE_ENTERPRISE_USERS).isEmpty()) {
            clickElement(NAV_ACTIVE_ENTERPRISE_USERS);
        }

        String registeredEmail = ConfigReader.get("regAdmin.email");
        By rowByEmail = By.xpath("//table//tr[.//td[normalize-space()='" + registeredEmail + "']]");
        WebElement userRow = waitUntil().until(ExpectedConditions.visibilityOfElementLocated(rowByEmail));

        // Map column headers to indices
        List<WebElement> headers = driver.findElements(By.xpath("//table//th"));
        int colName  = findHeaderIndex(headers, "NAME");
        int colRole  = findHeaderIndex(headers, "USER ROLE");
        int colBuNm  = findHeaderIndex(headers, "BUSINESS UNIT NAME");
        int colBuCd  = findHeaderIndex(headers, "BUSINESS UNIT CODE");
        int colPay   = findHeaderIndex(headers, "PAYMENT METHOD");

        // Expected values
        String expectedFullName = (ConfigReader.get("regAdmin.firstName") + " " + ConfigReader.get("regAdmin.lastName")).trim();
        String expectedRole     = "Business Admin"; // adjust if your UI uses another label
        String expectedBuName   = ConfigReader.get("regAdmin.businessUnit");
        String expectedBuCode   = ConfigReader.get("regAdmin.businessUnitCode");
        String expectedPayment  = ConfigReader.get("regAdmin.paymentMethod");

        // Actual cells
        Assert.assertTrue(getCellText(userRow, colName).equalsIgnoreCase(expectedFullName), "Name mismatch");
        Assert.assertTrue(getCellText(userRow, colRole).equalsIgnoreCase(expectedRole),     "Role mismatch");
        Assert.assertEquals(getCellText(userRow, colBuNm), expectedBuName,                  "BU Name mismatch");
        Assert.assertEquals(getCellText(userRow, colBuCd), expectedBuCode,                  "BU Code mismatch");
        Assert.assertEquals(getCellText(userRow, colPay),  expectedPayment,                 "Payment Method mismatch");
    }

    /* ===================== Table helpers ===================== */
    private int findHeaderIndex(List<WebElement> headerCells, String headerText) {
        for (int i = 0; i < headerCells.size(); i++) {
            if (headerCells.get(i).getText().trim().equalsIgnoreCase(headerText)) {
                return i + 1; // table XPath indices are 1-based
            }
        }
        throw new AssertionError("Table header not found: " + headerText);
    }

    private String getCellText(WebElement row, int oneBasedColumnIndex) {
        return row.findElement(By.xpath("./td[" + oneBasedColumnIndex + "]")).getText().trim();
    }
}

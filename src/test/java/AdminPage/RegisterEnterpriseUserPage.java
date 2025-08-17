
package AdminPage;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;



public class RegisterEnterpriseUserPage extends BasePage {

    // ---------- Page identity ----------
    private final By pageTitle = By.xpath(
            "//*[normalize-space()='Register Enterprise User' or @data-testid='register-title']");

    // ---------- Form fields ----------
    private final By fullNameInput = By.cssSelector("[data-testid='reg-name'], input[name='name']");
    private final By emailInput    = By.cssSelector("[data-testid='reg-email'], input[name='email']");
    private final By mobileInput   = By.cssSelector("[data-testid='reg-mobile'], input[name='mobile']");
    private final By roleDropdown  = By.cssSelector("[data-testid='reg-role'], [role='combobox'], select[name='role']");

    // ---------- Actions ----------
    private final By submitButton  = By.cssSelector("[data-testid='reg-submit'], button[type='submit']");
    private final By cancelButton  = By.cssSelector("[data-testid='reg-cancel'], button:has(*:contains('Cancel'))");

    // ---------- Feedback ----------
    private final By globalLoader  = By.cssSelector("[data-testid='loader'], .spinner, .loading");
    private final By toastMessage  = By.cssSelector("[role='alert'], [data-testid='toast']");
    private final By fieldError    = By.cssSelector(".error, [data-scope='field'][role='alert']");

    public RegisterEnterpriseUserPage(WebDriver driver) {
        super(driver);
    }

    public RegisterEnterpriseUserPage waitUntilLoaded() {
        waitForVisible(pageTitle);
        if (isPresent(globalLoader)) waitUntilGone(globalLoader);
        return this;
    }

    // ===================== Fillers =====================

    public RegisterEnterpriseUserPage enterFullName(String name) {
        clearAndType(fullNameInput, name);
        return this;
    }

    public RegisterEnterpriseUserPage enterEmail(String email) {
        clearAndType(emailInput, email);
        return this;
    }

    public RegisterEnterpriseUserPage enterMobile(String mobile) {
        clearAndType(mobileInput, mobile);
        return this;
    }



    public RegisterEnterpriseUserPage chooseRole(String visibleText) {
        if (isPresent(By.cssSelector("select[name='role']"))) {
            // Native <select> — send the visible text
            clearAndType(roleDropdown, visibleText);
        } else {
            // Custom dropdown — open then pick
            clickWhenReady(roleDropdown);
            selectFromCustomDropdown(visibleText);
        }
        return this;
    }

    // ===================== Actions =====================

    public RegisterEnterpriseUserPage submit() {
        clickWhenReady(submitButton);
        if (isPresent(globalLoader)) waitUntilGone(globalLoader);
        return this;
    }

    public RegisterEnterpriseUserPage cancel() {
        if (isPresent(cancelButton)) clickWhenReady(cancelButton);
        return this;
    }

    // ===================== Assertions / feedback =====================

    //Returns toast text after submit; empty string if no toast shown.

    public String waitForToastText() {
        return isPresent(toastMessage) ? getText(toastMessage) : "";
    }

    //True if any field-level error is rendered.

    public boolean hasAnyFieldError() {
        return isPresent(fieldError);
    }
}


/*
package AdminPage.components;

import AdminPage.BasePage;
import AdminPage.RegisterEnterpriseUserPage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

*/
/**
 * Component object for the Admin page header/user menu.
 * Handles actions like opening the menu and navigating to sub-pages.
 *//*

public class AdminHeader extends BasePage {

    // ---------- Locators ----------
    private final By userMenuButton = By.cssSelector(
            "[data-testid='user-menu'], .avatar, [aria-haspopup='menu']");

    private final By menuRegisterEnterpriseUser = By.xpath(
            "//div[@role='menu' or @role='listbox']//*[normalize-space()='Register Enterprise User']"
                    + "|//a[normalize-space()='Register Enterprise User']");

    private final By menuChangePassword = By.xpath(
            "//div[@role='menu' or @role='listbox']//*[normalize-space()='Change Password']");

    private final By menuSignOut = By.xpath(
            "//div[@role='menu' or @role='listbox']//*[normalize-space()='Sign out']"
                    + "|//a[normalize-space()='Sign out']");

    public AdminHeader(WebDriver driver) {
        super(driver);
    }

    */
/** Opens the user menu in the top-right corner. *//*

    public AdminHeader openUserMenu() {
        clickWhenReady(userMenuButton);
        return this;
    }

    */
/** Navigates to the Register Enterprise User page. *//*

    public RegisterEnterpriseUserPage goToRegisterEnterpriseUser() {
        openUserMenu();
        clickWhenReady(menuRegisterEnterpriseUser);
        return new RegisterEnterpriseUserPage(driver).waitUntilLoaded();
    }

    */
/** Navigates to Change Password page. *//*

    public void goToChangePassword() {
        openUserMenu();
        clickWhenReady(menuChangePassword);
        // Return a ChangePasswordPage object if you build one
    }

    */
/** Clicks the Sign Out menu item. *//*

    public void signOut() {
        openUserMenu();
        clickWhenReady(menuSignOut);
    }
}
*/

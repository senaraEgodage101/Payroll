/*
package AdminPage;

import Login.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

public class SearchByUserRole extends AdminUsersBase {

    private static final By PENDING_PAGE =   By.xpath("//p[contains(normalize-space(.), 'Activation Pending')]");
    private static final By SEARCH_USER_INPUT = By.xpath("//*[@id='root']/div/div[3]/div/div/div/div/div[2]/div[1]/div/input");
    private static final By PENDING_BUTTON = By.xpath("//*[@id='root']/div/div[1]/a[2]/div/p");
    private static final By USER_ROLE_ACTIVE = By.xpath("//*[@id='menu-button-62']");
    private static final By MAKER = By.xpath("//*[@id=\"menu-list-62-menuitem-58\"]");
    private static final By CHECKER = By.xpath("//*[@id=\"menu-list-62-menuitem-59\"]");
    private static final By APPROVER = By.xpath("//*[@id=\"menu-list-62-menuitem-60\"]/div");

    @Test
    public void searchByUserFromActiveTable() {
        // Type the name in the search box
        WebElement roleBtn = wait.until(ExpectedConditions.elementToBeClickable(USER_ROLE_ACTIVE));
        roleBtn.click();

        By option = By.xpath(
                "//div[starts-with(@id,'menu-list-') and @role='menu']" +
                        "//div[normalize-space()="
        );
        wait.until(ExpectedConditions.visibilityOfElementLocated(USER_ROLE_ACTIVE));
        wait.until(ExpectedConditions.elementToBeClickable(option)).click();
    }
}
*/
package AdminPage;

import Login.ConfigReader;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

public class SearchByUserRole extends AdminUsersBase {
    private static final By HDR_PENDING =
            By.xpath("//p[normalize-space()='View Activation Pending Enterprise Users']");

    // --- Role dropdown (Chakra UI MenuButton) ---
    private static final By ROLE_MENU_BUTTON =
            By.xpath("//button[starts-with(@id,'menu-button-') and @aria-haspopup='menu']");
    private static final By ROLE_MENU_PANEL =
            By.xpath("//div[starts-with(@id,'menu-list-') and @role='menu']");

    // --- Table ---
    private static final By TABLE_HEADERS = By.xpath("//table//thead//th");
    private static final By TABLE_ROWS    = By.xpath("//table//tbody/tr[td]");

    // Test data (or pass via @DataProvider)
    private final String roleToFilter = ConfigReader.get("pending.role");
    // --- Page markers ---
    private static final By HDR_ACTIVE  = By.xpath("//p[normalize-space()='View Active Enterprise Users']");
    //private static final By HDR_PENDING = By.xpath("//p[contains(normalize-space(.), 'Activation Pending')]");

    // --- Possible nav to Pending (tab/left-nav/button). Tries both. ---
    private static final By NAV_PENDING =
            By.xpath("(//a[.//p[normalize-space()='Activation Pending'] or normalize-space()='Activation Pending'])[1]"
                    + " | //button[normalize-space()='Activation Pending']");

    // Optional loader/spinner (adjust if yours differs)
    private static final By SPINNER =
            By.cssSelector("[data-testid='spinner'], .chakra-spinner");

    // Go to the Pending page if not already there
    private void ensurePendingPage() {
        // First see which page we're on
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(HDR_ACTIVE),
                ExpectedConditions.visibilityOfElementLocated(HDR_PENDING)
        ));
        if (!driver.findElements(HDR_PENDING).isEmpty()) return; // already on Pending

        // Try to click a nav/tab to switch
        if (!driver.findElements(NAV_PENDING).isEmpty()) {
            WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(NAV_PENDING));
            btn.click();
        } else {
            // Fallback: direct route (use your real URL)
            driver.navigate().to(ConfigReader.get("base.url") + "/enterprise-users/pending");
        }

        // Wait for route change
        try { wait.until(ExpectedConditions.invisibilityOfElementLocated(SPINNER)); } catch (Exception ignored) {}
        wait.until(ExpectedConditions.visibilityOfElementLocated(HDR_PENDING));
    }

    @Test
    public void filterByRoleAndVerifyTable() {
        ensurePendingPage();  // <-- prevents the Timeout on the header

        selectRole(roleToFilter);
        assertAllRowsHaveRole(roleToFilter);
    }


    private void selectRole(String visibleText) {
        // Open dropdown
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(ROLE_MENU_BUTTON));
        btn.click();

        // Click the role option by its visible text
        By option = By.xpath(
                "//div[starts-with(@id,'menu-list-') and @role='menu']" +
                        "//div[normalize-space()=" + quote(visibleText) + "]"
        );
        wait.until(ExpectedConditions.visibilityOfElementLocated(ROLE_MENU_PANEL));
        wait.until(ExpectedConditions.elementToBeClickable(option)).click();

        // Wait for menu to close and table to refresh
        wait.until(ExpectedConditions.invisibilityOfElementLocated(ROLE_MENU_PANEL));

        // Wait until rows appear or (valid case) zero rows
        wait.until(d -> !d.findElements(TABLE_ROWS).isEmpty() || rowsCount() == 0);
    }

    private void assertAllRowsHaveRole(String expectedRole) {
        List<WebElement> rows = driver.findElements(TABLE_ROWS);
        if (rows.isEmpty()) {
            System.out.println("No rows after filtering for role: " + expectedRole);
            return; // 0 results is acceptable depending on data
        }

        int roleColIdx = findColumnIndex("USER ROLE"); // 0-based index
        int roleTd = roleColIdx + 1; // XPath is 1-based

        for (WebElement r : rows) {
            String name = r.findElement(By.xpath("./td[2]")).getText().trim();
            String role = r.findElement(By.xpath("./td[" + roleTd + "]")).getText().trim();
            Assert.assertEquals(role, expectedRole, "Wrong role for row name: " + name);
            System.out.println("✓ " + name + " → " + role);
        }
        System.out.println("Total rows for " + expectedRole + ": " + rows.size());
    }

    private int rowsCount() {
        return driver.findElements(TABLE_ROWS).size();
    }

    private int findColumnIndex(String headerText) {
        List<WebElement> headers = driver.findElements(TABLE_HEADERS);
        for (int i = 0; i < headers.size(); i++) {
            if (headers.get(i).getText().trim().equalsIgnoreCase(headerText)) return i;
        }
        throw new AssertionError("Header not found: " + headerText);
    }

    // Safely quote text for XPath equals()
    private static String quote(String s) {
        if (!s.contains("'")) return "'" + s + "'";
        String[] parts = s.split("'");
        StringBuilder sb = new StringBuilder("concat(");
        for (int i = 0; i < parts.length; i++) {
            sb.append("'").append(parts[i]).append("'");
            if (i < parts.length - 1) sb.append(", \"'\", ");
        }
        sb.append(")");
        return sb.toString();
    }

}

package AdminPage;

import Login.TestBase;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

public class FilterByUserRoleTest extends AdminUsersBase {

    private WebDriverWait getwait() { return new WebDriverWait(driver, Duration.ofSeconds(30)); }
    private static final By USER_ROLE = By.xpath("//*[@id='menu-button-15']");

    // Options inside the opened listbox (Chakra/HeadlessUI style). We’ll match by visible text.
    private static By roleOption(String role) {
        return By.xpath(String.format(
                "//*[@id='root']//*[contains(@role,'listbox') or contains(@class,'menu') or contains(@class,'popover')]//*[normalize-space()='%s']",
                role
        ));
    }

    // Table & helpers
    private static final By TABLE_ROWS = By.xpath("//*[@id='root']//table/tbody/tr");
    private static final By NO_RECORDS = By.xpath("//*[@id='root']//*[normalize-space()='No records found']");

    private int findColumnIndex(String headerText) {
        List<WebElement> ths = getwait().until(ExpectedConditions.visibilityOfAllElementsLocatedBy(
                By.xpath("//*[@id='root']//table/thead/tr/th")));
        for (int i = 0; i < ths.size(); i++) {
            if (ths.get(i).getText().trim().equalsIgnoreCase(headerText)) return i + 1; // 1-based index
        }
        throw new AssertionError("Header not found: " + headerText);
    }

    private void openUserRoleDropdown() {
        WebElement ur = getwait().until(ExpectedConditions.elementToBeClickable(USER_ROLE));
        ur.click();

    }

    private void selectUserRole(String role) {
        openUserRoleDropdown();
        WebElement opt = getwait().until(ExpectedConditions.elementToBeClickable(roleOption(role)));
        opt.click();
    }

    private void waitForTableToRefresh() {
        // After selecting a role, either rows appear or the "No records found" banner shows up.
        getwait().until(driver1 -> {
            boolean noRecords = !driver1.findElements(NO_RECORDS).isEmpty();
            boolean hasRows   = !driver1.findElements(TABLE_ROWS).isEmpty();
            return noRecords || hasRows;
        });
    }

    @DataProvider
    public Object[][] roles() {
        return new Object[][]{
                {"Business Maker"},
                {"Business Checker"},
                {"Business Approver"}
        };
    }

    @Test(dataProvider = "roles", description = "User Role filter shows only matching rows (or none).")
    public void filterByRole_ShowsOnlySelectedRole(String role) {

        selectUserRole(role);
        waitForTableToRefresh();


        List<WebElement> rows = driver.findElements(TABLE_ROWS);
        if (rows.isEmpty()) {
            Assert.assertTrue(driver.findElements(NO_RECORDS).size() > 0,
                    "Expected 'No records found' after filtering by role, but neither rows nor banner appeared.");
            return;
        }


        int roleCol = findColumnIndex("USER ROLE"); // header text seen in your screenshot
        for (int i = 1; i <= rows.size(); i++) {
            By cell = By.xpath(String.format(
                    "//*[@id='root']//table/tbody/tr[%d]/td[%d]", i, roleCol));
            String cellText = getwait().until(ExpectedConditions.visibilityOfElementLocated(cell)).getText().trim();
            Assert.assertEquals(cellText, role, "Row " + i + " shows wrong role after filtering.");
        }
    }
}

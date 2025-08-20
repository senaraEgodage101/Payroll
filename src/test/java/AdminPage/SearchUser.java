package AdminPage;

import Login.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

public class SearchUser extends AdminUsersBase{
    private static final By PENDING_PAGE =   By.xpath("//p[contains(normalize-space(.), 'Activation Pending')]");
    private static final By SEARCH_USER_INPUT = By.xpath("//*[@id='root']/div/div[3]/div/div/div/div/div[2]/div[1]/div/input");
    private static final By PENDING_BUTTON = By.xpath("//*[@id='root']/div/div[1]/a[2]/div/p");
    String searchActiveName = ConfigReader.get("searchByActive.name");
    String searchPendingName = "20250820_003500 Maker";


    @Test
    public void searchByUserFromActiveTable() {
        // Type the name in the search box
        wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_USER_INPUT)).clear();
        driver.findElement(SEARCH_USER_INPUT).sendKeys(searchActiveName);

        // Wait until table updates with the filtered result
        By userRowLocator = By.xpath("//table//tr[td[contains(text(),'" + searchActiveName + "')]]");
        WebElement userRow = wait.until(ExpectedConditions.visibilityOfElementLocated(userRowLocator));

        // Verify that the correct user appears
        String actualName = userRow.findElement(By.xpath("./td[2]")).getText().trim();
        Assert.assertEquals(actualName, "sena maker 1", "User name in table does not match search term.");

    }

    @Test
    public void searchByUserFromPendingTable() {
        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(PENDING_BUTTON));
        button.click();

        WebElement headerElement = wait.until(ExpectedConditions.visibilityOfElementLocated(PENDING_PAGE));

        // Get the header text
        String headerText = headerElement.getText().trim();

        // Assert the header matches the expected value
        String expectedHeader = "Activation Pending Enterprise Users";
        Assert.assertEquals(headerText, expectedHeader, "Page header is incorrect after redirection.");

        System.out.println("Redirect successful. Found header: " + headerText);

        // Type the name in the search box
        wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_USER_INPUT)).clear();
        driver.findElement(SEARCH_USER_INPUT).sendKeys(searchPendingName);

        // Wait until table updates with the filtered result
        By userRowLocator = By.xpath("//table//tr[td[contains(text(),'" + searchPendingName + "')]]");
        WebElement userRow = wait.until(ExpectedConditions.visibilityOfElementLocated(userRowLocator));

        // Verify that the correct user appears
        String actualName = userRow.findElement(By.xpath("./td[2]")).getText().trim();
        Assert.assertEquals(actualName, searchPendingName, "User name in table does not match search term.");


    }


    @Test(description = "Search Invalid user (Active Table)")
    public void searchByInvalidUserFromActiveTable() {
        String searchName = "abc";
                // Type the name in the search box
        wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_USER_INPUT)).clear();
        driver.findElement(SEARCH_USER_INPUT).sendKeys(searchName);

        // Wait until table updates with the filtered result
        By userRowLocator = By.xpath("//p[normalize-space()='No records found']");
        WebElement userRow = wait.until(ExpectedConditions.visibilityOfElementLocated(userRowLocator));

        // Verify that the correct user appears
        String actual = userRow.findElement(By.xpath("//p[normalize-space()='No records found']")).getText().trim();
        Assert.assertEquals(actual, "No records found", "User name in table does not match search term.");

    }


    @Test(description = "Search Invalid user (Pending Table)")
    public void searchByInvalidUserPendingTable() {
        String searchName = "abc";
        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(PENDING_BUTTON));
        button.click();

        WebElement headerElement = wait.until(ExpectedConditions.visibilityOfElementLocated(PENDING_PAGE));

        // Get the header text
        String headerText = headerElement.getText().trim();

        // Assert the header matches the expected value
        String expectedHeader = "Activation Pending Enterprise Users";
        Assert.assertEquals(headerText, expectedHeader, "Page header is incorrect after redirection.");

        System.out.println("Redirect successful. Found header: " + headerText);

        // Type the name in the search box
        wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_USER_INPUT)).clear();
        driver.findElement(SEARCH_USER_INPUT).sendKeys(searchName);

        // Wait until table updates with the filtered result
        By userRowLocator = By.xpath("//p[normalize-space()='No records found']");
        WebElement userRow = wait.until(ExpectedConditions.visibilityOfElementLocated(userRowLocator));

        // Verify that the correct user appears
        String actual = userRow.findElement(By.xpath("//p[normalize-space()='No records found']")).getText().trim();
        Assert.assertEquals(actual, "No records found", "User name in table does not match search term.");


    }
}

package AdminPage;

import Login.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

public class SearchUser extends AdminUsersBase{
    private static final By PENDING_PAGE =   By.xpath("//p[contains(normalize-space(.), 'Activation Pending')]");
    private static final By SEARCH_USER_INPUT = By.xpath("//*[@id='root']/div/div[3]/div/div/div/div/div[2]/div[1]/div/input");
    private static final By PENDING_BUTTON = By.xpath("//*[@id='root']/div/div[1]/a[2]/div/p");
    String searchActiveName = ConfigReader.get("searchByActive.name");
    String searchPendingName = ConfigReader.get("searchByActive.name");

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
        Assert.assertEquals(actualName, searchActiveName, "User name in table does not match search term.");

        // Optionally: print row details
        String email = userRow.findElement(By.xpath("./td[3]")).getText().trim();
        String role = userRow.findElement(By.xpath("./td[4]")).getText().trim();
        System.out.println("Found User → Name: " + actualName + ", Email: " + email + ", Role: " + role);
    }

    @Test
    public void searchByUserFromPendingTable() {
        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(PENDING_BUTTON));
        button.click();

        WebElement headerElement = wait.until(ExpectedConditions.visibilityOfElementLocated(PENDING_PAGE));

        // Get the header text
        String headerText = headerElement.getText().trim();

        // Assert the header matches the expected value
        String expectedHeader = "View Activation Pending Enterprise Users";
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

        // Optionally: print row details
        String email = userRow.findElement(By.xpath("./td[3]")).getText().trim();
        String role = userRow.findElement(By.xpath("./td[4]")).getText().trim();
        System.out.println("Found User → Name: " + actualName + ", Email: " + email + ", Role: " + role);
    }

}

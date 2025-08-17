package ActiveDirectory;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import Login.ConfigReader;
import java.time.Duration;
import java.util.Set;

public class AzureAD extends TestBase {

    protected void loginViaAAD() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        driver.get(ConfigReader.get("base.url"));
        wait.until(ExpectedConditions.elementToBeClickable(By.id("icon-1"))).click();

        // Switch window if opened
        String main = driver.getWindowHandle();
        Set<String> before = driver.getWindowHandles();
        wait.until(d -> d.getWindowHandles().size() >= before.size());
        Set<String> after = driver.getWindowHandles(); after.removeAll(before);
        if (!after.isEmpty()) driver.switchTo().window(after.iterator().next());

        // Pick account
        if (!driver.findElements(By.id("otherTile")).isEmpty()) {
            driver.findElement(By.id("otherTile")).click();
        }

        // Email
        WebElement emailBox = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("input#i0116, input[name='loginfmt']")));
        emailBox.clear();
        emailBox.sendKeys(ConfigReader.get("paymentOps.username"));
        driver.findElement(By.id("idSIButton9")).click();

        // Password
        WebElement passBox = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("input#i0118, input[name='passwd']")));
        passBox.sendKeys(ConfigReader.get("paymentOps.password"));
        driver.findElement(By.id("idSIButton9")).click();

        // Stay signed in? (No)
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.elementToBeClickable(By.id("idBtn_Back"))).click();
        } catch (TimeoutException ignored) {}

        // Back to main window
        if (driver.getWindowHandles().contains(main)) driver.switchTo().window(main);

        // Wait for any landing page element
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[contains(.,'Payment Request Summary')]")),
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[contains(.,'Active Enterprise Users')]"))
        ));
    }
}

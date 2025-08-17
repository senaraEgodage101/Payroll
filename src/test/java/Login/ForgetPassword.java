package Login;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.Set;

public class ForgetPassword extends TestBase{
    private static final By FORGOT_LINK = By.xpath("//*[@id=\"passwordRecoverLink\"]");
    private static final By EMAIL_INPUT = By.cssSelector("#usernameUserInput");
    private static final By SUBMIT_BTN  = By.xpath("//*[@id=\"recoverySubmit\"]");
    private static final By SUCCESS_MSG = By.xpath("//*[contains(normalize-space(.),'Check your email') or contains(normalize-space(.),'email has been sent') or contains(normalize-space(.),'We have sent')]");
    private static final By ERROR_MSG   = By.xpath("//*[contains(@class,'error') or contains(@class,'alert') or @role='alert' or @id='error-msg']");

    private WebDriverWait w(long s){ return new WebDriverWait(driver, Duration.ofSeconds(s)); }
    private void open(){ driver.get(ConfigReader.get("base.url")); }

    private void clickForgotPassword() {
        String before = driver.getWindowHandle();
        Set<String> handlesBefore = driver.getWindowHandles();

        w(10).until(ExpectedConditions.elementToBeClickable(FORGOT_LINK)).click();

        w(5).until(d -> d.getWindowHandles().size() >= handlesBefore.size());
        Set<String> now = driver.getWindowHandles();
        if (now.size() > handlesBefore.size()) {
            now.removeAll(handlesBefore);
            String newest = now.iterator().next();
            driver.switchTo().window(newest);
        } else {
            // same tab – do nothing
        }
    }

    private void requestReset(String email){
        w(10).until(ExpectedConditions.visibilityOfElementLocated(EMAIL_INPUT)).clear();
        driver.findElement(EMAIL_INPUT).sendKeys(email);
        w(5).until(ExpectedConditions.elementToBeClickable(SUBMIT_BTN)).click();
    }

    // ---------- Positive: existing user ----------
    @Test
    public void forgotPassword_positive_existingUser() throws InterruptedException {
        open();
        clickForgotPassword();
        requestReset(ConfigReader.get("validAdmin1.username")); // use the real email of an existing admin

        // Either your app shows a standard success banner, or you configured exact text
        String expected = ConfigReader.get("forgot.successText"); // e.g. "Check your email for a reset link"
        String actual = w(10).until(ExpectedConditions.visibilityOfElementLocated(SUCCESS_MSG)).getText().trim();
        Assert.assertTrue(actual.contains(expected), "Success message mismatch.\nExpected contains: " + expected + "\nActual: " + actual);

        Thread.sleep(5000); // stay on the last page 5s
    }

    // ---------- Negative: unknown / invalid email ----------
    @Test
    public void forgotPassword_negative_unknownEmail() throws InterruptedException {
        open();
        clickForgotPassword();
        requestReset(ConfigReader.get("invalid.email")); // e.g. "noone+fake@yourdomain.test"

        String expectedErr = ConfigReader.get("forgot.errorText"); // e.g. "We couldn't find an account"
        String actualErr = w(10).until(ExpectedConditions.visibilityOfElementLocated(ERROR_MSG)).getText().trim();
        Assert.assertTrue(actualErr.contains(expectedErr), "Error message mismatch.\nExpected contains: " + expectedErr + "\nActual: " + actualErr);

        Thread.sleep(5000); // stay on the last page 5s
    }
}

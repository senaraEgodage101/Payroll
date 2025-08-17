package CheckerPage;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

public class CheckerApproval extends CheckerPage {

    private static final By FIRST_ROW_TBODY = By.xpath("//*[@id='root']/div/div[3]/div/div/div/div/div[2]/table/tbody/tr[1]/td[3]");
    private static final By HEADER_DASH     = By.xpath("//*[@id='root']/div/div[3]/div/div/div/div/p");
    private static final By HEADER_DETAIL   = By.xpath("//*[@id='root']/div/div[3]/div/div/div/div/p");
    private static final By PROCEED_BTN = By.xpath("//*[@id='root']/div/div[3]/div/div/div/div/div/div/div[1]/div[3]/button[1]");
    private static final By PROCEED_PAYMENT =By.xpath("//*[@id='chakra-modal--header-23']");
    private static final By CONFIRM_BTN = By.xpath("//*[@id='chakra-modal-23']/footer/button[2]");
    private static final By REJECT_BTN = By.xpath("//*[@id='root']/div/div[3]/div/div/div/div/div/div/div[1]/div[3]/button[2]");

    private static final String HEADER_TEXT = "Payment Approval by Checker";
    private static final String PROCEED_TEXT  = "Proceed Payment";

    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(400));


    public void makerRedirectPaymentApproval(){
        loginChecker();

        // Step 2: Wait for dashboard header and first row
        wait.until(ExpectedConditions.visibilityOfElementLocated(HEADER_DASH));
        wait.until(ExpectedConditions.visibilityOfElementLocated(FIRST_ROW_TBODY));

        // Step 3: Click the first row cell
        WebElement firstRowCell = wait.until(ExpectedConditions.elementToBeClickable(FIRST_ROW_TBODY));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'})", firstRowCell);
        firstRowCell.click();

        // Step 4: Wait for the detail page header
        wait.until(ExpectedConditions.visibilityOfElementLocated(HEADER_DETAIL));

        String actual = driver.findElement(HEADER_DETAIL).getText().trim();
        Assert.assertEquals(actual, HEADER_TEXT, "");

    }

    @Test(description = "Checker Approved")
    public void paymentProceed() {
        // Step 1: Login via CheckerPage method
      makerRedirectPaymentApproval();

        WebElement proceed = wait.until(ExpectedConditions.elementToBeClickable(PROCEED_BTN));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'})", proceed);
        proceed.click();

        String proceedActual = driver.findElement(PROCEED_PAYMENT).getText().trim();
        Assert.assertEquals(proceedActual, PROCEED_TEXT, "");

        WebElement confirm = wait.until(ExpectedConditions.elementToBeClickable(CONFIRM_BTN));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'})", confirm);
        confirm.click();

    }


    @Test(description = "Checker Reject")
    public void paymentReject() {
        // Step 1: Login via CheckerPage method
       makerRedirectPaymentApproval();
        WebElement proceed = wait.until(ExpectedConditions.elementToBeClickable(PROCEED_BTN));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'})", proceed);
        proceed.click();

        String proceedActual = driver.findElement(PROCEED_PAYMENT).getText().trim();
        Assert.assertEquals(proceedActual, PROCEED_TEXT, "");

        WebElement confirm = wait.until(ExpectedConditions.elementToBeClickable(CONFIRM_BTN));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'})", confirm);
        confirm.click();

    }
}

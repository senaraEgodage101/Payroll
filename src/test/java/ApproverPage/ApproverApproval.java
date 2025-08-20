package ApproverPage;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

public class ApproverApproval extends ApproverPage {

    // --- Dashboard locators ---
    private static final By HEADER_DASH = By.xpath("//*[@id='root']/div/div[3]/div/div/div/div/p");

    // --- Detail page + actions ---
    private static final By HEADER_DETAIL = By.xpath("//*[@id='root']/div/div[3]/div/div/div/div/p");
    private static final By APPROVE_BTN = By.xpath("//*[@id='root']/div/div[3]/div/div/div/div/div/div/div[1]/div[3]/button[1]");

    private static final By MODAL_CONFIRM = By.xpath("//*[@id='chakra-modal-23']/footer/button[2]");
    private static final By SUCUSS_POPU_MESSAGE = By.xpath("//*[@id='toast-1-title']");
    private static final String HEADER_TEXT = "Payment Approval by Approver";

    private static final By APPROVAL_DASHBOARD = By.xpath("//*[@id='root']/div/div[1]/a[1]/div/p");

    private static final By APPROVED =By.xpath("//*[@id='root']/div/div[3]/div/div/div/div/div/div/div[1]/div[1]/span");
    private static final By DISAPPROVE_BTN = By.xpath("//*[@id='root']/div/div[3]/div/div/div/div/div/div/div[1]/div[3]/button[2]");
    private static final By MODAL_TITLE = By.xpath("//*[@id='chakra-modal--header-23']");
    private static final By DISAPPROVE_COMMENTBOX = By.xpath("//*[@id='chakra-modal--body-23']/textarea");
    private static final By DISAPPROVE_MODAL_CONFIRM = By.xpath("//*[@id='chakra-modal-23']/footer/button[2]");
    private static final By DISAPPROVED = By.xpath("//span[normalize-space()='Disapproved by Approver']");

    private WebDriverWait getWait(long seconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(seconds));
    }


    public void makerRedirectPaymentApproval() {
        loginApprover();
        ((JavascriptExecutor) driver).executeScript("document.body.style.zoom='80%'");
        getWait(30).until(ExpectedConditions.visibilityOfElementLocated(HEADER_DASH));

        List<WebElement> rows = getWait(30).until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath("//*[@id='root']/div/div[3]/div/div/div/div/div[2]/table/tbody/tr")));

        for (WebElement row : rows) {
            WebElement statusCell = row.findElement(By.xpath("./td[8]"));
            String statusText = statusCell.getText().trim();

            if (statusText.equalsIgnoreCase("Reviewed")) {
                getWait(30).until(ExpectedConditions.elementToBeClickable(row));
                row.click();
                break;
            }
        }

        // Now wait until detail page is visible
        getWait(30).until(ExpectedConditions.visibilityOfElementLocated(HEADER_DETAIL));
        String actual = driver.findElement(HEADER_DETAIL).getText().trim();
        Assert.assertEquals(actual, HEADER_TEXT, "Detail header mismatch");

    }


    @Test(description = "Approver Approved")
    public void paymentApproval() {
        makerRedirectPaymentApproval();

        WebElement proceed = getWait(30).until(ExpectedConditions.elementToBeClickable(APPROVE_BTN));
        proceed.click();

        WebElement confirm = getWait(30).until(ExpectedConditions.elementToBeClickable(MODAL_CONFIRM));
        confirm.click();

        getWait(30).until(ExpectedConditions.visibilityOfElementLocated(SUCUSS_POPU_MESSAGE));
        String actual = driver.findElement(SUCUSS_POPU_MESSAGE).getText().trim();
        Assert.assertEquals(actual, "Payment successfully approved.", "Detail header mismatch");


        getWait(30).until(ExpectedConditions.visibilityOfElementLocated(APPROVED));
        String approve = driver.findElement(APPROVED).getText().trim();
        Assert.assertEquals(approve, "Approved", "Detail header mismatch");

        WebElement dashLink = getWait(20).until(ExpectedConditions.elementToBeClickable(APPROVAL_DASHBOARD));

        dashLink.click();
        getWait(20).until(ExpectedConditions.visibilityOfElementLocated(HEADER_DASH));

    }


    @Test(description = "Approver Reject")
    public void paymentReject() {
        makerRedirectPaymentApproval();

        WebElement disapprove = getWait(30).until(ExpectedConditions.elementToBeClickable(DISAPPROVE_BTN));
        disapprove.click();

        // Modal visible
        getWait(20).until(ExpectedConditions.visibilityOfElementLocated(MODAL_TITLE));

        // Type a comment (required to enable Confirm)
        WebElement comment = getWait(20).until(ExpectedConditions.visibilityOfElementLocated(DISAPPROVE_COMMENTBOX));
        comment.clear();
        comment.sendKeys("Automated test rejecting this payment for QA validation");

        // Some UIs enable the button on blur; trigger it just in case
        ((JavascriptExecutor) driver).executeScript("arguments[0].dispatchEvent(new Event('blur'))", comment);

        // Wait until Confirm is actually enabled/clickable
        WebDriverWait wait = getWait(20);
        wait.until(d -> {
            WebElement btn = d.findElement(DISAPPROVE_MODAL_CONFIRM);
            String disabled = btn.getAttribute("disabled");
            String aria     = btn.getAttribute("aria-disabled");
            boolean notDisabled = (disabled == null || "false".equalsIgnoreCase(disabled))
                    && (aria == null || "false".equalsIgnoreCase(aria));
            return notDisabled && btn.isEnabled();
        });

        WebElement confirm = wait.until(ExpectedConditions.elementToBeClickable(DISAPPROVE_MODAL_CONFIRM ));
        try {
            confirm.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", confirm);
        }

        // Verify status updated to Rejected
        getWait(30).until(ExpectedConditions.visibilityOfElementLocated(DISAPPROVED));
        String disapproved = driver.findElement(DISAPPROVED).getText().trim();
        Assert.assertEquals(disapproved, "Disapproved by Approver", "Detail header mismatch");


        WebElement dashLink = getWait(20).until(ExpectedConditions.elementToBeClickable(APPROVAL_DASHBOARD));

        dashLink.click();
        getWait(20).until(ExpectedConditions.visibilityOfElementLocated(HEADER_DASH));
    }
}

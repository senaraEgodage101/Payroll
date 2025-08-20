package CheckerPage;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

public class CheckerApproval extends CheckerPage {

    private static final By PROCEED_BTN     = By.xpath("//button[normalize-space()='Proceed']");
    private static final By REJECT_BTN      = By.xpath("//button[normalize-space()='Reject']");
    private static final By REJECT_COMMENTBOX = By.xpath("//*[@id='chakra-modal--body-23']/textarea");
    private static final By MODAL_TITLE     = By.xpath("//*[contains(@id,'chakra-modal--header') or contains(@class,'chakra-modal__header')]");
    private static final By MODAL_CONFIRM   = By.xpath("//button[@data-testid='decline-button' and normalize-space()='Confirm']");
    private static final By SUCUSS_POPU_MESSAGE = By.xpath("//*[@id='1']");
    private static final String PROCEED_TITLE = "Proceed Payment"; // expected modal title
    private static final By APPROVAL_DASHBOARD = By.xpath("//*[@id='root']/div/div[1]/a[1]/div");
    private static final By APPROVED =By.xpath("//*[@id='root']/div/div[3]/div/div/div/div/div/div/div[1]/div[1]/span");
    private static final By REJECT_MODAL_CONFIRM   = By.xpath("//*[@id='chakra-modal-23']/footer/button[2]");
    private static final By REJECTED = By.xpath("//span[normalize-space()='Rejected by Checker']");
    private WebDriverWait getWait(long seconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(seconds));
    }


    private int findColumnIndex(String headerText) {
        ((JavascriptExecutor) driver).executeScript("document.body.style.zoom='80%'");
        List<WebElement> ths = getWait(20).until(
                ExpectedConditions.visibilityOfAllElementsLocatedBy(
                        By.xpath("//*[@id='root']//table/thead/tr/th"))
        );
        for (int i = 0; i < ths.size(); i++) {
            if (ths.get(i).getText().trim().equalsIgnoreCase(headerText)) return i + 1; // 1-based
        }
        throw new AssertionError("Header not found: " + headerText);
    }

    public void openFirstSubmittedRow_Dynamic() {
        loginChecker();
        int statusCol = findColumnIndex("Status");

        List<WebElement> rows = getWait(30).until(
                ExpectedConditions.visibilityOfAllElementsLocatedBy(
                        By.xpath("//*[@id='root']//table/tbody/tr"))
        );

        for (WebElement row : rows) {
            // read this row's Status cell (supports span inside)
            String status = row.findElement(By.xpath("./td[" + statusCol + "]")).getText().trim();
            if (status.equalsIgnoreCase("Submitted")) {
                ((JavascriptExecutor) driver).executeScript(
                        "arguments[0].style.border='dark blue'; " +
                                "arguments[0].style.backgroundColor='light blue';", row
                );

                // Scroll into view
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", row);
                getWait(30);
                try {
                    getWait(50).until(ExpectedConditions.elementToBeClickable(row));
                    Thread.sleep(20);
                    row.click();
                } catch (ElementClickInterceptedException e) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", row);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                return;
            }
        }
        throw new AssertionError("No row with Status = 'Submitted' found.");
    }


    @Test(description = "Checker Approved")
    public void paymentProceed() {
        openFirstSubmittedRow_Dynamic();

        WebElement proceed = getWait(30).until(ExpectedConditions.elementToBeClickable(PROCEED_BTN));
        proceed.click();

        WebElement title = getWait(30).until(ExpectedConditions.visibilityOfElementLocated(MODAL_TITLE));
        Assert.assertTrue(title.getText().trim().equalsIgnoreCase(PROCEED_TITLE),
                "Expected modal title: " + PROCEED_TITLE + " but was: " + title.getText());

        WebElement confirm = getWait(30).until(ExpectedConditions.elementToBeClickable(MODAL_CONFIRM));
        confirm.click();

        getWait(30).until(ExpectedConditions.visibilityOfElementLocated(SUCUSS_POPU_MESSAGE));
        String actual = driver.findElement(SUCUSS_POPU_MESSAGE).getText().trim();
        Assert.assertEquals(actual, "Payment successfully approved.", "Detail header mismatch");

        getWait(30).until(ExpectedConditions.visibilityOfElementLocated(APPROVED));
        String approve = driver.findElement(APPROVED).getText().trim();
        Assert.assertEquals(approve, "Reviewed", "Detail header mismatch");

        WebElement dashboard = getWait(30).until(ExpectedConditions.elementToBeClickable(APPROVAL_DASHBOARD));
        dashboard.click();

    }


    @Test(description = "Checker Reject")
    public void paymentReject() {
        openFirstSubmittedRow_Dynamic();

        WebElement reject = getWait(30).until(ExpectedConditions.elementToBeClickable(REJECT_BTN));
        reject.click();

        // Modal visible
        getWait(20).until(ExpectedConditions.visibilityOfElementLocated(MODAL_TITLE));

        // Type a comment (required to enable Confirm)
        WebElement comment = getWait(20).until(ExpectedConditions.visibilityOfElementLocated(REJECT_COMMENTBOX));
        comment.clear();
        comment.sendKeys("Automated test rejecting this payment for QA validation");

        // Some UIs enable the button on blur; trigger it just in case
        ((JavascriptExecutor) driver).executeScript("arguments[0].dispatchEvent(new Event('blur'))", comment);

        // Wait until Confirm is actually enabled/clickable
        WebDriverWait wait = getWait(20);
        wait.until(d -> {
            WebElement btn = d.findElement(REJECT_MODAL_CONFIRM);
            String disabled = btn.getAttribute("disabled");
            String aria     = btn.getAttribute("aria-disabled");
            boolean notDisabled = (disabled == null || "false".equalsIgnoreCase(disabled))
                    && (aria == null || "false".equalsIgnoreCase(aria));
            return notDisabled && btn.isEnabled();
        });

        WebElement confirm = wait.until(ExpectedConditions.elementToBeClickable(REJECT_MODAL_CONFIRM));
        try {
            confirm.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", confirm);
        }

        // Verify status updated to Rejected
        getWait(30).until(ExpectedConditions.visibilityOfElementLocated(REJECTED));
        String approve = driver.findElement(REJECTED).getText().trim();
        Assert.assertEquals(approve, "Rejected by Checker", "Detail header mismatch");

        WebElement dashboard = getWait(30).until(ExpectedConditions.elementToBeClickable(APPROVAL_DASHBOARD));
        dashboard.click();

    }
}

package ActiveDirectory;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

public class PaymentProcess extends AzureAD {

    // ---------- Stable, semantic locators ----------
    private static final By HEADER_DASH   = By.xpath("//*[@id='root']/div/div[3]/div/div/div/div/p");
    private static final By HEADER_DETAIL = By.xpath("//*[@id='root']/div/div[3]/div/div/div/div/p[1]");

    private static final By TABLE_ROWS    = By.xpath("//*[@id='root']/div/div[3]/div/div/div/div/div[2]/table/tbody/tr");
    private static final int STATUS_COL   = 8; // 1-based (adjust if table changes)

    private static final By PROCESS_BTN   = By.xpath("//*[@id='root']/div/div[3]/div/div/div/div/div/div/div[1]/div[3]/button[1]");

    // Upload section
    private static final By UPLOAD_BTN            = By.xpath("//*[@id='root']/div/div[3]/div/div/div/div/div/div/div[2]/div[2]/div[2]/div[5]/button");
    private static final By FILE_INPUT_ANY        = By.cssSelector("input[type='file']");
    private static final By MODAL                 = By.cssSelector("div[role='dialog']");
    private static final By FILE_INPUT_IN_MODAL   = By.cssSelector("div[role='dialog'] input[type='file']");
    private static final By UPLOAD_SUBMIT_BTN = By.xpath("//footer//button[normalize-space()='Submit']");
    private static final By SUCCESS_TOAST_TXT     = By.xpath("//*[contains(normalize-space(.), 'File Uploaded Successfully')]");

    // Process Payment modal (avoid dynamic chakra IDs)
    private static final By MODAL_OVERLAY       = By.cssSelector(".chakra-modal__overlay");

    // Status + navigation
    private static final By APPROVED_STATUS_TEXT       = By.cssSelector("#root > div > div.contentsecuritypolicy-1mod9ti > div > div > div > div > div > div > div.contentsecuritypolicy-vf29r6 > div.contentsecuritypolicy-bdbwla > span");
    private static final By PAYMENT_PROCESSING_REQUEST = By.xpath("//*[@id='root']/div/div[1]/a[1]/div/p");


    private static final By DISAPPROVE_BTN = By.xpath("//*[@id='root']/div/div[3]/div/div/div/div/div/div/div[1]/div[3]/button[2]");
    private static final By PAYMENT_PROCESSING_REQUEST_BTN = By.xpath("//*[@id='root']/div/div[1]/a[1]");
    private static final By DECLINE_MODAL =
            By.xpath("//section[@role='alertdialog' and not(@aria-hidden='true') and " +
                    "not(contains(@style,'display: none'))]");
    private static final By DECLINE_TITLE =
            By.xpath("//section[@role='alertdialog' and not(@aria-hidden='true')]//header[contains(normalize-space(.),'Decline')]");
    // Inside the visible alertdialog: either a <textarea> or a contenteditable field
    private static final By DECLINE_COMMENTBOX = By.xpath(".//textarea | .//*[@contenteditable='true']");
    private static final By DECLINE_CONFIRM_BTN   = By.cssSelector("section[role='alertdialog'] button[data-testid='decline-button']");

    private static final By PROCESS_MODAL2 =
            By.xpath("//section[@role='alertdialog' and not(contains(@style,'display: none'))]");

    // Confirm button inside that modal
    private static final By PROCESS_CONFIRM =
            By.xpath(".//button[@data-testid='decline-button' and normalize-space()='Confirm']");


    // ---------- Config ----------
    private WebDriverWait getWait(long seconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(seconds));
    }

    // Stable page button
    private static final By PROCESS_BTN1 =
            By.xpath("//button[normalize-space()='Process']");

    // Visible Chakra modal (ignore hidden duplicates)
    private static final By VISIBLE_MODAL =
            By.xpath("//section[@role='alertdialog' and not(@aria-hidden='true') and not(contains(@style,'display: none'))]");

    // Elements INSIDE the visible modal (note the leading dot => relative to modal)
    private static final By MODAL_TITLE      = By.xpath(".//header");
    private static final By MODAL_COMMENT    = By.xpath(".//textarea | .//*[@contenteditable='true']");
    private static final By MODAL_CONFIRM    = By.xpath("//footer//button[normalize-space()='Confirm']");


    @Test
    public void paymentProcess() {
        makerRedirectPaymentProcess();
        uploadDisbursementReport("D:\\101Digital\\Payroll Project\\Disbursement Report\\GOT_HEM21_PREPAID_DISBURSEMENT_20250816c.csv");

        // Open the Process modal
        WebElement process = getWait(20).until(ExpectedConditions.elementToBeClickable(PROCESS_BTN));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", process);
        try { process.click(); } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", process);
        }

        // Work inside the visible modal only
        WebElement modal = getWait(15).until(ExpectedConditions.visibilityOfElementLocated(VISIBLE_MODAL));

        // Optional assert on title text (don’t use dynamic IDs)
        String title = modal.findElement(MODAL_TITLE).getText().trim();
        Assert.assertTrue(title.equalsIgnoreCase("Process Payment"), "Unexpected modal title: " + title);

        // Type a short comment if the field exists (often required to enable Confirm)
        List<WebElement> fields = modal.findElements(MODAL_COMMENT);
        if (!fields.isEmpty()) {
            WebElement comment = fields.get(0);
            // Your existing helper works fine:
            typeSmart(comment, "Proceeding with processing via automation.");
        }

        // Ensure Confirm is really enabled
        WebElement confirmFile = getWait(30).until(ExpectedConditions.elementToBeClickable(MODAL_CONFIRM));

        confirmFile.click();

        // Click Confirm (overlay guard + JS fallback)
        waitForOverlayToSettle();

        // Verify status
        getWait(30).until(ExpectedConditions.visibilityOfElementLocated(APPROVED_STATUS_TEXT));
        Assert.assertEquals(driver.findElement(APPROVED_STATUS_TEXT).getText().trim(),
                "Processed by GoTyme Ops Team");

        // Back to dashboard
        getWait(20).until(ExpectedConditions.elementToBeClickable(PAYMENT_PROCESSING_REQUEST)).click();
        getWait(20).until(ExpectedConditions.visibilityOfElementLocated(HEADER_DASH));
    }


    private void typeSmart(WebElement field, String text) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", field);
        field.click();
        // Try normal typing first
        try {
            field.sendKeys(Keys.chord(Keys.CONTROL, "a"));
            field.sendKeys(Keys.DELETE);
            field.sendKeys(text);
        } catch (Exception ignored) {}

        // If it's a textarea, check .value; if contenteditable, check textContent
        Object val = ((JavascriptExecutor) driver).executeScript(
                "return arguments[0].tagName.toLowerCase()==='textarea' || arguments[0].tagName.toLowerCase()==='input' "
                        + "? arguments[0].value : arguments[0].textContent;", field);

        if (val == null || !text.equals(String.valueOf(val))) {
            // Force value + fire React events
            ((JavascriptExecutor) driver).executeScript(
                    "if (arguments[0].isContentEditable) {" +
                            "  arguments[0].textContent = arguments[1];" +
                            "  arguments[0].dispatchEvent(new InputEvent('input', {bubbles:true}));" +
                            "  arguments[0].dispatchEvent(new Event('change', {bubbles:true}));" +
                            "} else {" +
                            "  const el = arguments[0];" +
                            "  const last = el.value;" +
                            "  el.value = arguments[1];" +
                            "  const e = new Event('input', {bubbles:true});" +
                            "  // React 16+ tracks value tracker; poke it to notice change" +
                            "  const desc = Object.getOwnPropertyDescriptor(el.__proto__, 'value');" +
                            "  if (desc && desc.set) desc.set.call(el, arguments[1]);" +
                            "  el.dispatchEvent(e);" +
                            "  el.dispatchEvent(new Event('change', {bubbles:true}));" +
                            "}", field, text
            );
        }
        // Blur to trigger validation enabling the button
        ((JavascriptExecutor) driver).executeScript("arguments[0].dispatchEvent(new Event('blur', {bubbles:true}))", field);
    }

    @Test(description = "PaymentOps Reject")
    public void paymentReject() {
        makerRedirectPaymentProcess();

        // Open Decline modal
        WebElement disapprove = getWait(30).until(ExpectedConditions.elementToBeClickable(DISAPPROVE_BTN));
        disapprove.click();

        // Wait for the VISIBLE alertdialog section (hidden duplicates are ignored)
        WebElement modal = getWait(15).until(ExpectedConditions.visibilityOfElementLocated(DECLINE_MODAL));

        // Optional: assert we really opened a Decline modal (don’t over‑constrain)
        String heading = getWait(5).until(ExpectedConditions
                .visibilityOfNestedElementsLocatedBy(modal, DECLINE_TITLE)).get(0).getText().trim();
        Assert.assertTrue(heading.toLowerCase().contains("decline"), "Wrong modal: " + heading);

        // Find comment box INSIDE the modal scope and type reliably
        WebElement comment = getWait(10).until(ExpectedConditions
                .visibilityOfNestedElementsLocatedBy(modal, DECLINE_COMMENTBOX)).get(0);
        typeSmart(comment, "Automated test declining for QA validation.");

        // Ensure the Confirm button becomes enabled
        waitButtonEnabled(DECLINE_CONFIRM_BTN);

        // Guard against overlay animation
        waitForOverlayToSettle();

        // Click Confirm (JS fallback if intercepted)
        WebElement confirm = driver.findElement(DECLINE_CONFIRM_BTN);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", confirm);
        try {
            getWait(10).until(ExpectedConditions.elementToBeClickable(confirm)).click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", confirm);
        }



        WebElement dashLink = getWait(20).until(ExpectedConditions.elementToBeClickable(PAYMENT_PROCESSING_REQUEST_BTN));

        dashLink.click();
        getWait(20).until(ExpectedConditions.visibilityOfElementLocated(HEADER_DASH));
    }



    // ---------- Flows ----------
    public void makerRedirectPaymentProcess() {
        loginViaAAD();

        // If you use zoom elsewhere, reset to avoid click coordinate issues
        ((JavascriptExecutor) driver).executeScript("document.body.style.zoom='80%'");

        getWait(30).until(ExpectedConditions.visibilityOfElementLocated(HEADER_DASH));

        List<WebElement> rows = getWait(30).until(ExpectedConditions.visibilityOfAllElementsLocatedBy(TABLE_ROWS));

        boolean clicked = false;
        for (WebElement row : rows) {
            WebElement statusCell = row.findElement(By.xpath("./td[" + STATUS_COL + "]"));
            String statusText = statusCell.getText().trim();
            if (statusText.equalsIgnoreCase("Approved")) {
                getWait(30).until(ExpectedConditions.elementToBeClickable(row));
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", row);
                row.click();
                clicked = true;
                break;
            }
        }
        Assert.assertTrue(clicked, "No row with Status=Approved found.");

        // Now wait until detail page is visible
        getWait(30).until(ExpectedConditions.visibilityOfElementLocated(HEADER_DETAIL));
        String actual = driver.findElement(HEADER_DETAIL).getText().trim();
        Assert.assertEquals(actual, "Payment Acknowledgement", "Detail header mismatch");
    }

    // Upload report and confirm inside modal (no double-submit outside)
    protected void uploadDisbursementReport(String path) {
        safeClick(UPLOAD_BTN);

        // Wait for either modal or any file input
        getWait(20).until(ExpectedConditions.or(
                ExpectedConditions.presenceOfElementLocated(MODAL),
                ExpectedConditions.presenceOfElementLocated(FILE_INPUT_ANY)
        ));

        // Prefer file input inside modal
        WebElement fileInput = null;
        List<WebElement> modalElems = driver.findElements(MODAL);
        if (!modalElems.isEmpty()) {
            List<WebElement> inModal = driver.findElements(FILE_INPUT_IN_MODAL);
            if (!inModal.isEmpty()) fileInput = inModal.get(0);
        }
        // Fallback: any input on page/iframes
        if (fileInput == null) fileInput = findUsableFileInputAcrossContexts();

        makeUsableIfHidden(fileInput);
        fileInput.sendKeys(path);

        // Confirm upload if modal present

            WebElement confirmFile = getWait(30).until(ExpectedConditions.elementToBeClickable(UPLOAD_SUBMIT_BTN));

            confirmFile.click();



        // Assert success toast
        String toastText = getWait(30)
                .until(ExpectedConditions.visibilityOfElementLocated(SUCCESS_TOAST_TXT))
                .getText().trim();
        Assert.assertTrue(toastText.contains("File Uploaded Successfully"),
                "Unexpected success message: " + toastText);
    }



    // ---------- Helpers ----------
    private void safeClick(By locator) {
        WebElement el = getWait(20).until(ExpectedConditions.elementToBeClickable(locator));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
        try {
            el.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        }
    }

    private void makeUsableIfHidden(WebElement input) {
        if (input == null) throw new AssertionError("File input is null.");
        if (!input.isDisplayed() || !input.isEnabled()) {
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].style.display='block';" +
                            "arguments[0].style.visibility='visible';" +
                            "arguments[0].removeAttribute('hidden');", input
            );
        }
    }

    /** Search for a usable <input type='file'> in page or iframes */
    private WebElement findUsableFileInputAcrossContexts() {
        // Current context first
        List<WebElement> inputs = driver.findElements(FILE_INPUT_ANY);
        for (WebElement i : inputs) if (i.isDisplayed() && i.isEnabled()) return i;
        if (!inputs.isEmpty()) return inputs.get(0);

        // Then iframes
        List<WebElement> iframes = driver.findElements(By.tagName("iframe"));
        for (WebElement frame : iframes) {
            try {
                driver.switchTo().frame(frame);
                inputs = driver.findElements(FILE_INPUT_ANY);
                for (WebElement i : inputs) if (i.isDisplayed() && i.isEnabled()) return i;
                if (!inputs.isEmpty()) return inputs.get(0);
            } finally {
                driver.switchTo().defaultContent();
            }
        }
        throw new AssertionError("No <input type='file'> found in page or iframes.");
    }

    /** Wait until a button is truly enabled (no disabled/aria-disabled) */
    private void waitButtonEnabled(By by) {
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(d -> {
            WebElement e = d.findElement(by);
            String aria = String.valueOf(e.getAttribute("aria-disabled"));
            boolean disabledAttr = e.getAttribute("disabled") != null;
            return e.isDisplayed() && e.isEnabled() && !"true".equalsIgnoreCase(aria) && !disabledAttr;
        });
    }

    /** Chakra UI overlay/animation guard */
    private void waitForOverlayToSettle() {
        try {
            WebDriverWait w = getWait(10);
            List<WebElement> overlays = driver.findElements(MODAL_OVERLAY);
            if (!overlays.isEmpty()) {
                w.until(ExpectedConditions.invisibilityOfAllElements(overlays));
            }
        } catch (Exception ignored) {}
    }
}

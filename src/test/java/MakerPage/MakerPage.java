package MakerPage;

import Login.ConfigReader;
import Login.TestBase;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.time.Duration;

public class MakerPage extends TestBase {
    protected static final String BASE_URL    = ConfigReader.get("base.url");
    protected static final String ADMIN_EMAIL = ConfigReader.get("validMaker2.username");
    protected static final String ADMIN_PASS  = ConfigReader.get("validMaker2.password");

    protected WebDriverWait wait;

    protected static final By USERNAME = By.id("usernameUserInput");
    protected static final By PASSWORD = By.id("password");
    protected static final By SIGN_IN  = By.id("sign-in-button");
    private static final By PAYROLL_RADIO = By.cssSelector("#root > div > div.contentsecuritypolicy-1mod9ti > div > div > div > div > div > div > div.contentsecuritypolicy-1lnwe5h > div:nth-child(1) > div.contentsecuritypolicy-1arvph6");
    private static final By PREFUND_RADIO = By.cssSelector("#root > div > div.contentsecuritypolicy-1mod9ti > div > div > div > div > div > div > div.contentsecuritypolicy-1lnwe5h > div:nth-child(2) > div.contentsecuritypolicy-1arvph6 > p");
    private static final By PAYROLL_FILE_INPUT = By.xpath("//*[normalize-space()='Upload a payroll file']/ancestor::*[self::div or self::section][1]//input[@type='file']");
    private static final By PREFUND_FILE_INPUT = By.xpath("//*[normalize-space()='Upload proof of prefund']/ancestor::*[self::div or self::section][1]//input[@type='file']");
    protected  static final By SUCCESS_TOAST = By.xpath("//*[contains(@class,'toast') or contains(@id,'toast') or @role='alert'][contains(.,'File Uploaded Successfully')]");
    private static final String EXPECTED_SUCCESS_TEXT = "File Uploaded Successfully";

    private static final By CALENDAR_ICON = By.cssSelector("#root > div > div.contentsecuritypolicy-1mod9ti > div > div > div > div > div > div > div.contentsecuritypolicy-1lnwe5h > div.contentsecuritypolicy-0 > div.contentsecuritypolicy-1k1gbv1 > div > div > div > div > svg");
    private static final By DATE_INPUT = By.cssSelector("input[placeholder='Click to select a date'][readonly]");
    private static final By DATE_PICKER_POP = By.xpath("//*[ @role='dialog' or contains(@class,'popover') or contains(@class,'datepicker')]");
    private static final By DATE_PICKER_CONTAINER = By.cssSelector(".react-datepicker");
    protected static final By SUBMIT_BTN = By.xpath("//*[@id='root']/div/div[3]/div/div/div/div/button");
    @BeforeMethod
    public void openAndLoginAsAdmin() {
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        driver.get(BASE_URL);
        type(USERNAME, ADMIN_EMAIL);
        type(PASSWORD, ADMIN_PASS);
        click(SIGN_IN);
    }

    protected void type(By locator, String value) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        el.clear();
        el.sendKeys(value);
    }

    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }



    private void uploadFile(By radio, By fileInput, String path) {

        // 1) Click the section/radio
        click(radio);

        // 2) WAIT for the file input to exist in the DOM (and give React a beat)
        WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(fileInput));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", input);

        // 4) Use your absolute path (ensure it’s valid & absolute)
        input.sendKeys(path);
        closeNativeFileDialog();
    }

    private void closeNativeFileDialog() {
        try {
            Robot rb = new Robot();
            rb.setAutoDelay(120);

            // (Optional) ensure the dialog has focus: jump to "File name" field
            rb.keyPress(KeyEvent.VK_ALT); rb.keyPress(KeyEvent.VK_N);
            rb.keyRelease(KeyEvent.VK_N); rb.keyRelease(KeyEvent.VK_ALT);

            // Press Esc to close (Cancel)
            rb.keyPress(KeyEvent.VK_ESCAPE);
            rb.keyRelease(KeyEvent.VK_ESCAPE);
        } catch (AWTException e) {
            throw new RuntimeException("Failed to close file dialog", e);
        }
    }

    protected void fileUploadTest(String path, String fileType) {
        if ("payroll".equalsIgnoreCase(fileType)) {
            uploadFile(PAYROLL_RADIO, PAYROLL_FILE_INPUT, path);
        } else if ("prefund".equalsIgnoreCase(fileType)) {
            uploadFile(PREFUND_RADIO, PREFUND_FILE_INPUT, path);
        } else {
            throw new IllegalArgumentException("fileType must be 'payroll' or 'prefund'");
        }

        String toastText = wait.until(ExpectedConditions.visibilityOfElementLocated(SUCCESS_TOAST))
                .getText().trim();
        Assert.assertTrue(toastText.contains(EXPECTED_SUCCESS_TEXT),
                "Unexpected success message: " + toastText);
    }

    /*  private void waitUntilInputHasFile(WebElement input, String expectedFileName, long timeoutSec) {
        new WebDriverWait(driver, Duration.ofSeconds(timeoutSec)).until(d -> {
            Object name = ((JavascriptExecutor) d).executeScript(
                    "var i=arguments[0]; return (i && i.files && i.files.length) ? i.files[0].name : null;", input);
            return expectedFileName.equalsIgnoreCase(String.valueOf(name));
        });
    }

    private void waitForToastOrFilename(String fileName, WebElement input) {
        // Case-insensitive match for “uploaded” or “success” in any toast/alert
        By toast = By.xpath(
                "//*[(@role='alert' or @role='status' or contains(@class,'toast') or contains(@class,'chakra-alert'))]" +
                        "[contains(translate(.,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'upload') or " +
                        " contains(translate(.,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'success')]"
        );
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOfElementLocated(toast));
        } catch (TimeoutException ignore) {
            // Fallback: filename visible somewhere near the dropzone/input
            By filenameNear = By.xpath("//*[contains(normalize-space(.),'" + fileName + "')]");
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.visibilityOfElementLocated(filenameNear));
        }
    }



  private void uploadFile(By dropzone, By fileInput, String path) {
        // Click dropzone to open OS dialog
        click(dropzone);
        try { Thread.sleep(600); } catch (InterruptedException ignored) {}

        // Put absolute path on clipboard
        String abs = java.nio.file.Paths.get(path).toAbsolutePath().toString();
        java.awt.Toolkit.getDefaultToolkit().getSystemClipboard()
                .setContents(new java.awt.datatransfer.StringSelection(abs), null);

        // Paste + Enter
        try {
            java.awt.Robot rb = new java.awt.Robot();
            rb.setAutoDelay(120);
            rb.keyPress(java.awt.event.KeyEvent.VK_CONTROL); rb.keyPress(java.awt.event.KeyEvent.VK_V);
            rb.keyRelease(java.awt.event.KeyEvent.VK_V);     rb.keyRelease(java.awt.event.KeyEvent.VK_CONTROL);
            rb.keyPress(java.awt.event.KeyEvent.VK_ENTER);   rb.keyRelease(java.awt.event.KeyEvent.VK_ENTER);
        } catch (java.awt.AWTException e) {
            throw new RuntimeException(e);
        }

        // Wait until the hidden input actually has the file
        WebElement input = new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.presenceOfElementLocated(fileInput));
        String fileName = java.nio.file.Paths.get(abs).getFileName().toString();
        waitUntilInputHasFile(input, fileName, 10);

        // Then wait for either toast or filename visible in UI
        waitForToastOrFilename(fileName, input);
    }
*/

    // Open the date picker (click SVG; JS fallback if needed)
    public void openCalendar() {
        WebElement icon = wait.until(ExpectedConditions.visibilityOfElementLocated(CALENDAR_ICON));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", icon);
        try {
            wait.until(ExpectedConditions.elementToBeClickable(icon)).click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor)driver).executeScript("arguments[0].click();", icon);
        }
        // small proof the popover showed up (best-effort, won’t fail if not matched)
        try { new WebDriverWait(driver, Duration.ofSeconds(3))
                .until(ExpectedConditions.visibilityOfElementLocated(DATE_PICKER_POP)); } catch (TimeoutException ignored) {}
    }

    // Select a specific calendar day (by number) currently visible in the picker
    public void selectDay(int dayOfMonth) {
        // make sure the calendar popup is visible
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOfElementLocated(DATE_PICKER_CONTAINER));
        } catch (TimeoutException ignored) { /* proceed anyway */ }

        String d = String.valueOf(dayOfMonth);

        By[] candidates = new By[] {
                // Typical React Datepicker day cell by TEXT, excluding outside/disabled days
                By.xpath("//div[contains(@class,'react-datepicker__day') " +
                        "and not(contains(@class,'react-datepicker__day--outside-month')) " +
                        "and not(contains(@class,'react-datepicker__day--disabled')) " +
                        "and normalize-space(text())='" + d + "']"),

                // ARIA role=option with the day text (common in react-datepicker)
                By.xpath("//div[@role='option' and normalize-space(text())='" + d + "' and @aria-disabled='false']"),

                // By aria-label (covers st/nd/rd/th suffixes)
                By.xpath("//div[contains(@class,'react-datepicker__day') and @aria-label and " +
                        "(contains(@aria-label,' " + d + "st, ') or " +
                        "contains(@aria-label,' " + d + "nd, ') or " +
                        "contains(@aria-label,' " + d + "rd, ') or " +
                        "contains(@aria-label,' " + d + "th, ')) and @aria-disabled='false']")
        };

        for (By by : candidates) {
            try {
                WebElement el = new WebDriverWait(driver, Duration.ofSeconds(5))
                        .until(ExpectedConditions.elementToBeClickable(by));
                try {
                    el.click();
                } catch (ElementClickInterceptedException e) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
                }
                return;
            } catch (TimeoutException ignored) { /* try next */ }
        }
        throw new NoSuchElementException("Could not find day cell for: " + d);
    }


    // Verify the readonly input shows a value (and optionally that it contains the day)
    public void assertDateInputUpdated(int expectedDay) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(DATE_INPUT));
        String val = input.getAttribute("value");  // readonly input updates its value
        Assert.assertNotNull(val, "Date input value is null");
        Assert.assertFalse(val.isEmpty(), "Date input did not update");
        // Optional: light check that chosen day appears in displayed value
        Assert.assertTrue(val.contains(String.valueOf(expectedDay)),
                "Expected day " + expectedDay + " not found in value: " + val);
    }



    // ===== Locators (put with your other locators) =====
    private static final By PENDING_HEADER = By.xpath(
            "//*[@id=\"root\"]/div/div[3]/div/div/div/div/h2"
    );
    private static final By DETAILS_HEADING = By.xpath("//*[@id=\"root\"]/div/div[3]/div/div/div/div/div[2]/div[1]/p");
    private By detailsValue(String label) {
        // value cell immediately to the right of the label
        return By.xpath("//*[normalize-space()='" + label + "']/following-sibling::*[1]");
    }


    public void assertPendingApprovalPage(String expectedPayrollFile, String expectedPrefundFile, String expectedScheduleText) {

        WebDriverWait w = new WebDriverWait(driver, Duration.ofSeconds(30));

        // 1) Redirected: header + DETAILS visible
        WebElement header = w.until(ExpectedConditions.visibilityOfElementLocated(PENDING_HEADER));
        w.until(ExpectedConditions.visibilityOfElementLocated(DETAILS_HEADING));
        Assert.assertEquals(header.getText().trim(), "This payroll is pending approval.");

        // 2) File name
        String actualFile = w.until(ExpectedConditions.visibilityOfElementLocated(detailsValue("File name"))).getText().trim();
        Assert.assertTrue(actualFile.contains(expectedPayrollFile), "File name mismatch. Expected to contain: " + expectedPayrollFile + " | Actual: " + actualFile);

        // 3) Prefund
        String actualPrefund = w.until(ExpectedConditions.visibilityOfElementLocated(detailsValue("Prefund"))).getText().trim();
        Assert.assertTrue(actualPrefund.contains(expectedPrefundFile), "Prefund mismatch. Expected to contain: " + expectedPrefundFile + " | Actual: " + actualPrefund);

        // 4) Scheduled (UI prefixes with 'On')
        String actualScheduled = w.until(ExpectedConditions.visibilityOfElementLocated(detailsValue("Scheduled"))).getText().trim();
        Assert.assertTrue(actualScheduled.contains(expectedScheduleText), "Scheduled mismatch. Expected to contain: " + expectedScheduleText + " | Actual: " + actualScheduled);

        // 5) Status
        String status = w.until(ExpectedConditions.visibilityOfElementLocated(detailsValue("Status"))).getText().trim();
        Assert.assertTrue(status.equalsIgnoreCase("Submitted"), "Status should be Submitted, but was: " + status);
    }



}

package MakerPage;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

public class UploadFiles extends MakerPage {

    private static final By PENDING = By.xpath("//*[@id='root']/div/div[3]/div/div/div/div/h2");
    private static final By PAYMENT_SUMMARY_BTN = By.xpath("//*[@id='root']/div/div[1]/a[2]/div/p");

    private WebDriverWait getWait(long seconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(seconds));
    }

    @Test(priority = 1)
    public void uploadPayroll() {
        String path = "D:\\101Digital\\Payroll Project\\Test Files\\GOT_HEM21_PREPAID_DISBURSEMENT_20250826.csv";
        fileUploadTest(path,"payroll");
    }

    @Test(priority = 2)
    public void uploadPrefund() {
        String path = "D:\\101Digital\\Payroll Project\\Test Files\\PREFUND_GOT_HEM21_PREPAID_DISBURSEMENT_20250826.jpg";
        fileUploadTest(path,"prefund");
    }

    private void waitForUploadToastToClear() {
        try {
            var toast = wait.until(ExpectedConditions.visibilityOfElementLocated(SUCCESS_TOAST));
            wait.until(ExpectedConditions.stalenessOf(toast)); // or invisibility
        } catch (Exception ignored) {}
    }


    @Test
    public void pickDate_updatesInput() {
        // 1) open the calendar
        openCalendar();

        // 2) select a day (example: 14)
        int day = 16;
        selectDay(day);

        // 3) verify the readonly input shows the chosen date
        assertDateInputUpdated(day);
    }

    @Test
    public void uploadProcess() {
        String payroll = "D:\\101Digital\\Payroll Project\\Test Files\\GOT_HEM21_PREPAID_DISBURSEMENT_20251009.csv";
        String prefund = "D:\\101Digital\\Payroll Project\\Test Files\\PREFUND_GOT_HEM21_PREPAID_DISBURSEMENT_20251009.jpg";

        // 1) upload payroll CSV
        fileUploadTest(payroll, "payroll");
        // waitForUploadToastToClear();

        // 2) upload proof of prefund
        fileUploadTest(prefund, "prefund");

        //3)Select date
        openCalendar();
        int day = 27;
        selectDay(day);
        assertDateInputUpdated(day);

        wait.until(ExpectedConditions.visibilityOfElementLocated(SUBMIT_BTN));
        click(SUBMIT_BTN);
        assertPendingApprovalPage("GOT_HEM21_PREPAID_DISBURSEMENT_20251009.csv", "PREFUND_GOT_HEM21_PREPAID_DISBURSEMENT_20251009.jpg", "August 27, 2025"
        );



        getWait(30).until(ExpectedConditions.visibilityOfElementLocated(PENDING));
        String pending = driver.findElement(PENDING).getText().trim();
        Assert.assertEquals(pending, "This payroll is pending approval.", "Detail header mismatch");

        WebElement summary = getWait(20).until(ExpectedConditions.elementToBeClickable(PAYMENT_SUMMARY_BTN));

        summary.click();
        getWait(20).until(ExpectedConditions.visibilityOfElementLocated(PAYMENT_SUMMARY_DASHBOARD));
    }


}

package MakerPage;

import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.annotations.Test;

public class UploadFiles extends MakerPage {

    @Test(priority = 1)
    public void uploadPayroll() {
        String path = "D:\\101Digital\\Payroll Project\\Test Files\\GOT_HEM21_PREPAID_DISBURSEMENT_20250814.csv";
        fileUploadTest(path,"payroll");
    }

    @Test(priority = 2)
    public void uploadPrefund() {
        String path = "D:\\101Digital\\Payroll Project\\Test Files\\PREFUND_GOT_HEM21_PREPAID_DISBURSEMENT_20250814.jpg";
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
        String payroll = "D:\\101Digital\\Payroll Project\\Test Files\\GOT_HEM21_PREPAID_DISBURSEMENT_20250816.csv";
        String prefund = "D:\\101Digital\\Payroll Project\\Test Files\\PREFUND_GOT_HEM21_PREPAID_DISBURSEMENT_20250816.jpg";

        // 1) upload payroll CSV
        fileUploadTest(payroll, "payroll");
        // waitForUploadToastToClear();

        // 2) upload proof of prefund
        fileUploadTest(prefund, "prefund");

        //3)Select date
        openCalendar();
        int day = 16;
        selectDay(day);
        assertDateInputUpdated(day);

        click(SUBMIT_BTN);
        assertPendingApprovalPage("GOT_HEM21_PREPAID_DISBURSEMENT_20250816.csv", "PREFUND_GOT_HEM21_PREPAID_DISBURSEMENT_20250816.jpg", "August 16, 2025"
        );
    }


}

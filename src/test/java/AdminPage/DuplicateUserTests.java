package AdminPage;

import Login.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

public class DuplicateUserTests extends AdminUsersBase {

    // Banner at the top of the Register modal (red warning)
    private static final By DUPLICATE_USER_ALERT =
            By.xpath("//*[(@role='alert' or contains(@class,'alert')) and " +
                    "contains(normalize-space(),'The user with the identifier')]");

    @Test(priority = 1)
    public void duplicate_user_shows_error_banner() {
        String role  = ConfigReader.get("existing.user.role");
        String email = ConfigReader.get("existing.user.email");

        // Open the Register modal and wait until inputs are stable
        clickAndPause(REGISTER_USER_OPEN_BTN);
        wait.until(ExpectedConditions.visibilityOfElementLocated(EMAIL_INPUT));

        // Fill the form (first/last can be anything; the duplicate check is on email)
        type(EMAIL_INPUT, email);
        type(FIRSTNAME_INPUT, "senara");
        type(LASTNAME_INPUT,  "egodage");
        selectRoleOption(ROLE_SELECT, role);

        // Try to register the already–existing user
        clickAndPause(REGISTER_SUBMIT);

        // Verify the red banner appears with the expected message containing the same email
        WebElement alert = wait.until(ExpectedConditions.visibilityOfElementLocated(DUPLICATE_USER_ALERT));
        String alertText = alert.getText().trim();

        Assert.assertTrue(
                alertText.contains("The user with the identifier:") &&
                        alertText.contains(email) &&
                        alertText.contains("already exist"),
                "Duplicate user warning text mismatch. Actual: " + alertText
        );
    }
}

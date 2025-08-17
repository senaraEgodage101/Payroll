package AdminPage;

import org.testng.annotations.Test;

public class CheckerTests extends AdminUsersBase {

    @Test(priority = 1)
    public void checker_can_be_registered_and_shows_success_toast() {
        registerUserAndExpectSuccessToast("Business Checker");
    }

   /* @Test(priority = 2)
    public void checker_limit_of_10_is_enforced() {
        String warningStart = "You have reached the limit of 10 Business Checkers, including both Activated and Activation Pending users. Please block an existing Business Checker before inviting a new one";
        verifyRoleLimitOf10("Business Checker", COUNT_CHECKER, warningStart);
    }*/
}

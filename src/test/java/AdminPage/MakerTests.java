package AdminPage;

import org.testng.annotations.Test;

public class MakerTests extends AdminUsersBase {

    @Test(priority = 1)
    public void maker_can_be_registered_and_shows_success_toast() {
        registerUserAndExpectSuccessToast("Business Maker");
    }

   /* @Test(priority = 2)
    public void maker_limit_of_10_is_enforced() {
        String warningStart = "You have reached the limit of 10 Business Maker, including both Activated and Activation Pending users. Please block an existing Business Maker before inviting a new one.";
        verifyRoleLimitOf10("Business Maker", COUNT_MAKER, warningStart);
    }*/
}

package AdminPage;

import org.testng.annotations.Test;

public class ApproverTests extends AdminUsersBase {

    @Test(priority = 1)
    public void approver_can_be_registered_and_shows_success_toast() {
        registerUserAndExpectSuccessToast("Business Approver");
    }

    /*@Test(priority = 2)
    public void approver_limit_of_10_is_enforced() {
        String warningStart = "You have reached the limit of 10 Business Approvers";
        verifyRoleLimitOf10("Business Approver", COUNT_APPROVER, warningStart);
    }*/
}

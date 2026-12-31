package codecanon;

/**
 * Payment abstraction.
 *
 * ManualMobilePayment works today: the student sends money with bKash / Nagad "Send Money"
 * to the merchant number, then submits the Transaction ID. The admin verifies it on the dashboard.
 *
 * When you have a bKash or Nagad merchant account, add a class that implements this interface
 * and calls the official merchant API (see README) for automatic confirmation.
 */
public interface PaymentGateway {

    String MERCHANT_NUMBER = "01700000000"; // replace with your real bKash/Nagad merchant number

    /** Records a payment attempt. Throws IllegalArgumentException with a readable message if invalid. */
    void submit(Models.Registration reg, String method, String mobile, String trxId);

    final class ManualMobilePayment implements PaymentGateway {
        @Override
        public void submit(Models.Registration reg, String method, String mobile, String trxId) {
            if (!mobile.matches("^01[3-9]\\d{8}$")) {
                throw new IllegalArgumentException("Enter a valid 11-digit mobile number (e.g. 017XXXXXXXX).");
            }
            if (!trxId.matches("[A-Za-z0-9]{6,20}")) {
                throw new IllegalArgumentException("Transaction ID must be 6-20 letters or digits.");
            }
            reg.method = method;
            reg.mobile = mobile;
            reg.trxId = trxId.toUpperCase();
            reg.status = Models.Registration.SUBMITTED;
            DataStore.get().save();
        }
    }
}

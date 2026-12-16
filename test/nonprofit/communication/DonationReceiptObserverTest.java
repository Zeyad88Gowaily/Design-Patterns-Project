package nonprofit.communication;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import nonprofit.model.Donor;
import nonprofit.model.OnlineDonation;

class DonationReceiptObserverTest {
    @Test
    void sendsDonationReceiptUsingDonorSmsPreference() {
        Donor donor = new Donor("Amina", "amina@example.org", "555-0100", "sms");
        DonationReceiptObserver observer = new DonationReceiptObserver();
        observer.update("DONATION_RECEIVED", new OnlineDonation(donor, 10.0));

        assertEquals(1, observer.getSent().size());
        assertTrue(observer.getSent().get(0).contains("[SMS to 555-0100]"));
    }
}

package nonprofit.communication;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import nonprofit.model.Donation;
import nonprofit.observer.Observer;

// Observer that records a receipt message when a donation is received.
public class DonationReceiptObserver implements Observer {
    private final Notifier notifier = new Notifier(NotificationFactory.create("email"));
    private final List<String> sent = new ArrayList<String>();

    @Override
    public void update(String eventType, Object data) {
        if ("DONATION_RECEIVED".equals(eventType)) {
            Donation donation = (Donation) data;
            String channel = donation.getDonor().getNotificationChannel();
            if (channel == null || channel.trim().isEmpty()) {
                channel = "email";
            }
            String recipient;
            if ("sms".equalsIgnoreCase(channel)) {
                recipient = donation.getDonor().getPhone();
            } else {
                recipient = donation.getDonor().getEmail();
            }
            notifier.setStrategy(NotificationFactory.create(channel));
            sent.add(notifier.notify(recipient,
                    "Thank you " + donation.getDonor().getName() + " for your donation of " + donation.getAmount()));
        }
    }

    public List<String> getSent() {
        return Collections.unmodifiableList(sent);
    }
}

package nonprofit.communication;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import nonprofit.model.Donation;
import nonprofit.observer.Observer;

/* Observer: sends a receipt through the donor's chosen channel when a donation is received. */
public class DonationReceiptObserver implements Observer {
    private final Notifier notifier = new Notifier(NotificationFactory.create("email"));
    private final List<String> sent = new ArrayList<String>();

    @Override
    public void update(String eventType, Object data) {
        if ("DONATION_RECEIVED".equals(eventType)) {
            Donation d = (Donation) data;
            String channel = d.getDonor().getNotificationChannel();
            if (channel == null || channel.trim().isEmpty()) {
                channel = "email";
            }
            String recipient = "sms".equalsIgnoreCase(channel)
                    ? d.getDonor().getPhone() : d.getDonor().getEmail();
            notifier.setStrategy(NotificationFactory.create(channel));
            sent.add(notifier.notify(recipient,
                    "Thank you " + d.getDonor().getName() + " for your donation of " + d.getAmount()));
        }
    }

    public List<String> getSent() {
        return Collections.unmodifiableList(sent);
    }
}

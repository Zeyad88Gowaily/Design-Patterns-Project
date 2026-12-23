package nonprofit.facade;

import java.util.ArrayList;
import java.util.List;

import nonprofit.communication.NotificationFactory;
import nonprofit.communication.Notifier;
import nonprofit.model.Beneficiary;
import nonprofit.model.Donor;
import nonprofit.model.Volunteer;
import nonprofit.service.BeneficiaryService;
import nonprofit.service.DonationService;
import nonprofit.service.VolunteerService;

// Facade that resolves recipients and sends messages via Notifier.
public class NotificationFacade {
    public static final String[] CHANNELS = {"email", "sms", "social"};
    public static final String[] AUDIENCES = {"Custom recipient", "All donors", "All volunteers", "All beneficiaries"};

    private final DonationService donations;
    private final VolunteerService volunteers;
    private final BeneficiaryService beneficiaries;
    private final Notifier notifier = new Notifier(NotificationFactory.create("email"));

    public NotificationFacade(DonationService donations, VolunteerService volunteers,
                              BeneficiaryService beneficiaries) {
        this.donations = donations;
        this.volunteers = volunteers;
        this.beneficiaries = beneficiaries;
    }

    public List<String> send(String audience, String customRecipient, String channel, String message) {
        if (message == null || message.trim().isEmpty()) {
            throw new IllegalArgumentException("Message is required.");
        }
        notifier.setStrategy(NotificationFactory.create(channel));

        List<String> log = new ArrayList<String>();
        for (String recipient : resolveRecipients(audience, customRecipient, channel)) {
            if (recipient == null || recipient.trim().isEmpty()) {
                continue;
            }
            log.add(notifier.notify(recipient, message));
        }
        if (log.isEmpty()) {
            throw new IllegalArgumentException("No recipient with a contact detail for the '" + channel + "' channel.");
        }
        return log;
    }

    private List<String> resolveRecipients(String audience, String customRecipient, String channel) {
        List<String> recipients = new ArrayList<String>();
        boolean sms = "sms".equalsIgnoreCase(channel);
        if (AUDIENCES[1].equals(audience)) {
            for (Donor donor : donations.getDonors()) {
                if (sms) {
                    recipients.add(donor.getPhone());
                } else {
                    recipients.add(donor.getEmail());
                }
            }
        } else if (AUDIENCES[2].equals(audience)) {
            for (Volunteer volunteer : volunteers.getAll()) {
                recipients.add(volunteer.getEmail());
            }
        } else if (AUDIENCES[3].equals(audience)) {
            for (Beneficiary beneficiary : beneficiaries.getAll()) {
                recipients.add(beneficiary.getContact());
            }
        } else {
            recipients.add(customRecipient);
        }
        return recipients;
    }
}

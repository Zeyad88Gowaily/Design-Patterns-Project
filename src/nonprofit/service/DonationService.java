package nonprofit.service;

import java.util.ArrayList;
import java.util.List;

import nonprofit.model.*;
import nonprofit.observer.Observer;
import nonprofit.observer.Subject;
import nonprofit.payment.PaymentProcessor;
import nonprofit.payment.StripePaymentAdapter;
import nonprofit.repository.DataStore;

// Service for donors, donations, decorators, observers, and online payments.
public class DonationService implements Subject {
    private DataStore db = DataStore.getInstance();
    private final List<Observer> observers = new ArrayList<Observer>();
    private PaymentProcessor processor;
    private final boolean admin;

    public DonationService() {
        this(new StripePaymentAdapter());
    }

    public DonationService(PaymentProcessor processor) {
        this(processor, false);
    }

    public DonationService(PaymentProcessor processor, boolean admin) {
        this.admin = admin;
        if (processor == null) {
            throw new IllegalArgumentException("A payment processor is required.");
        }
        this.processor = processor;
    }

    public void setPaymentProcessor(PaymentProcessor processor) {
        if (processor == null) {
            throw new IllegalArgumentException("A payment processor is required.");
        }
        this.processor = processor;
    }

    @Override
    public void attach(Observer observer) { observers.add(observer); }

    @Override
    public void detach(Observer observer) { observers.remove(observer); }

    @Override
    public void notifyObservers(String eventType, Object data) {
        for (Observer observer : observers) {
            observer.update(eventType, data);
        }
    }

    public Donor addDonor(String name, String email, String phone) {
        return addDonor(name, email, phone, "email");
    }

    public Donor addDonor(String name, String email, String phone, String notificationChannel) {
        return db.donors().add(new Donor(name, email, phone, notificationChannel));
    }

    public List<Donor> getDonors() { return db.donors().getAll(); }

    public Donor getDonorById(int id) { return db.donors().getById(id); }

    public boolean updateDonor(int id, String name, String email, String phone) {
        Donor donor = db.donors().getById(id);
        if (donor == null) return false;
        if (name != null && !name.isEmpty())   donor.setName(name);
        if (email != null && !email.isEmpty()) donor.setEmail(email);
        if (phone != null && !phone.isEmpty()) donor.setPhone(phone);
        return db.donors().save(donor);
    }

    public boolean updateDonor(int id, String name, String email, String phone, String notificationChannel) {
        Donor donor = db.donors().getById(id);
        if (donor == null) return false;
        if (name != null && !name.isEmpty())   donor.setName(name);
        if (email != null && !email.isEmpty()) donor.setEmail(email);
        if (phone != null && !phone.isEmpty()) donor.setPhone(phone);
        if (notificationChannel != null && !notificationChannel.isEmpty()) donor.setNotificationChannel(notificationChannel);
        return db.donors().save(donor);
    }

    public boolean deleteDonor(int id) { return db.donors().remove(id); }

    public Donation donate(Donor donor, String type, double amount, String detail) {
        return donate(donor, type, amount, detail, false, false, 0);
    }

    // Charge online donations first, save with reference, and refund if save fails.
    public Donation donate(Donor donor, String type, double amount, String detail,
                           boolean giftAid, boolean matching, int recurringMonths) {
        if (amount <= 0 || !Double.isFinite(amount)) {
            throw new IllegalArgumentException("Donation amount must be greater than zero.");
        }
        Donation created = DonationFactory.create(type, donor, amount, detail);
        String transactionId;
        if (created instanceof OnlineDonation) {
            transactionId = processor.charge(donor, amount);
        } else {
            transactionId = null;
        }
        created.setPaymentReference(transactionId);

        Donation donation;
        try {
            donation = db.donations().add(created);
        } catch (RuntimeException ex) {
            if (transactionId != null) {
                try {
                    processor.refund(transactionId);
                } catch (RuntimeException refundEx) {
                    ex.addSuppressed(refundEx);
                }
            }
            throw ex;
        }

        if (giftAid || matching || recurringMonths > 1) {
            applyDecorators(donation, giftAid, matching, recurringMonths);
        }
        notifyObservers("DONATION_RECEIVED", donation);
        return donation;
    }

    public List<String> getDonationTypes() {
        List<String> types = new ArrayList<String>();
        for (LookupItem item : db.lookups().getAll()) {
            if ("DONATION_TYPE".equals(item.getCategory())) types.add(item.getName());
        }
        return types;
    }

    public List<Donation> getDonations() { return db.donations().getAll(); }

    public Donation getDonationById(int id) { return db.donations().getById(id); }

    public boolean deleteDonation(int id) {
        if (!admin) throw new SecurityException("Only admins can delete donations.");
        return db.donations().remove(id);
    }

    // Wrap the donation with selected add-ons and save the final amount.
    public DonationInfo applyDecorators(Donation donation, boolean giftAid,
                                        boolean matching, int recurringMonths) {
        DonationInfo info = donation;
        StringBuilder desc = new StringBuilder();

        if (giftAid) {
            info = new GiftAidDecorator(info);
            desc.append("GiftAid +25%");
        }
        if (matching) {
            info = new MatchingFundDecorator(info);
            if (desc.length() > 0) desc.append(", ");
            desc.append("MatchingFund x2");
        }
        if (recurringMonths > 1) {
            info = new RecurringDecorator(info, recurringMonths);
            if (desc.length() > 0) desc.append(", ");
            desc.append("Recurring " + recurringMonths + " months");
        }

        donation.setAmount(info.getAmount());
        donation.setDecoratorDescription(desc.toString());
        if (!db.donations().save(donation)) {
            throw new IllegalStateException("Could not save the decorated donation.");
        }

        return info;
    }
}

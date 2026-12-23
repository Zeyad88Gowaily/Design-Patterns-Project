package nonprofit.model;

import java.time.LocalDate;

// Base class for donations; implements DonationInfo for decorators.
public abstract class Donation extends Entity implements DonationInfo {
    protected Donor donor;
    protected double amount;
    protected LocalDate date = LocalDate.now();
    protected String decoratorDescription = "";
    private String paymentReference;

    public Donation(Donor donor, double amount) {
        this.donor = donor;
        this.amount = amount;
    }

    public Donor getDonor() { return donor; }
    public void setDonor(Donor donor) { this.donor = donor; }
    @Override
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public LocalDate getDate() { return date; }
    public String getDecoratorDescription() { return decoratorDescription; }
    public void setDecoratorDescription(String desc) { this.decoratorDescription = desc; }
    public String getPaymentReference() { return paymentReference; }
    public void setPaymentReference(String paymentReference) { this.paymentReference = paymentReference; }

    public abstract String getType();

    @Override
    public String describe() {
        return getType() + " $" + String.format("%.2f", amount);
    }

    @Override
    public String toString() {
        String base = "#" + id + " [" + getType() + "] " + amount + " from " + donor.getName() + " on " + date;
        if (decoratorDescription != null && !decoratorDescription.isEmpty()) {
            base += " (" + decoratorDescription + ")";
        }
        if (paymentReference != null) {
            base += " [payment " + paymentReference + "]";
        }
        return base;
    }
}

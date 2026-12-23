package nonprofit.model;

// Donation paid online through a PaymentProcessor.
public class OnlineDonation extends Donation {
    public OnlineDonation(Donor donor, double amount) { super(donor, amount); }
    public String getType() { return "ONLINE"; }
}

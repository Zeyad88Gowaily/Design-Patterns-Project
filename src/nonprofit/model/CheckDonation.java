package nonprofit.model;

// Donation made by check.
public class CheckDonation extends Donation {
    public CheckDonation(Donor donor, double amount) { super(donor, amount); }
    @Override
    public String getType() { return "CHECK"; }
}

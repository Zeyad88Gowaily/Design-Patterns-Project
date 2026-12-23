package nonprofit.model;

// Component interface shared by donations and their decorators.
public interface DonationInfo {
    double getAmount();
    String describe();
}

package nonprofit.model;

// Base Decorator wrapping a DonationInfo object.
public abstract class DonationDecorator implements DonationInfo {
    protected DonationInfo wrapped;

    public DonationDecorator(DonationInfo wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public double getAmount() { return wrapped.getAmount(); }

    @Override
    public String describe() { return wrapped.describe(); }
}

package nonprofit.model;

// Decorator that adds 25% Gift Aid to a donation amount.
public class GiftAidDecorator extends DonationDecorator {

    public GiftAidDecorator(DonationInfo wrapped) {
        super(wrapped);
    }

    @Override
    public double getAmount() {
        return wrapped.getAmount() * 1.25;
    }

    @Override
    public String describe() {
        return wrapped.describe() + " + GiftAid(+25%)";
    }
}

package nonprofit.template;

import java.util.List;

import nonprofit.model.Donation;
import nonprofit.model.Donor;

// Template subclass building a donor's annual tax statement.
public class TaxDocument extends DocumentTemplate {
    private final Donor donor;
    private final List<Donation> donations;

    public TaxDocument(Donor donor, List<Donation> donations) {
        this.donor = donor;
        this.donations = donations;
    }

    @Override
    protected String buildBody() {
        StringBuilder body = new StringBuilder();
        body.append("Tax Statement for: ").append(donor.getName())
                .append(" (").append(donor.getEmail()).append(")\n");
        if (donations.isEmpty()) {
            body.append("No donations recorded.");
        } else {
            for (Donation donation : donations) {
                body.append("- ").append(donation.getDate())
                        .append(" | ").append(donation.getType())
                        .append(" | $").append(String.format("%.2f", donation.getAmount()))
                        .append("\n");
            }
        }
        return body.toString().trim();
    }

    @Override
    protected String buildSummary() {
        double total = 0;
        for (Donation donation : donations) {
            total += donation.getAmount();
        }
        return "Annual Tax-Deductible Total: $" + String.format("%.2f", total);
    }
}

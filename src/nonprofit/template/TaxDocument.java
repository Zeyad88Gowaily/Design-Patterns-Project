package nonprofit.template;

import java.time.Year;
import java.util.ArrayList;
import java.util.List;

import nonprofit.model.Donation;
import nonprofit.model.Donor;

// Template subclass building a donor's annual tax statement.
public class TaxDocument extends DocumentTemplate {
    private final Donor donor;
    private final int year;
    private final List<Donation> donations = new ArrayList<>();

    public TaxDocument(Donor donor, List<Donation> donations) {
        this(donor, donations, Year.now().getValue());
    }

    public TaxDocument(Donor donor, List<Donation> allDonations, int year) {
        if (year < 1000 || year > 9999) throw new IllegalArgumentException("Enter a four-digit year.");
        this.donor = donor;
        this.year = year;
        for (Donation donation : allDonations) {
            Donor owner = donation.getDonor();
            boolean sameDonor = owner == donor || (owner != null && donor.getId() > 0
                    && owner.getId() == donor.getId());
            if (sameDonor && donation.getDate() != null && donation.getDate().getYear() == year) {
                donations.add(donation);
            }
        }
    }

    @Override
    protected String buildBody() {
        StringBuilder body = new StringBuilder();
        body.append("Tax Statement for: ").append(donor.getName())
                .append(" (").append(donor.getEmail()).append(")\nTax year: ").append(year).append("\n");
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

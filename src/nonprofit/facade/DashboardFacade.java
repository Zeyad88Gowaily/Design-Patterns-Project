package nonprofit.facade;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import nonprofit.model.Donation;
import nonprofit.model.Event;
import nonprofit.service.BeneficiaryService;
import nonprofit.service.DonationService;
import nonprofit.service.EventService;
import nonprofit.service.VolunteerService;

// Facade that gathers dashboard stats and lists from four services.
public class DashboardFacade {
    private final DonationService donations;
    private final VolunteerService volunteers;
    private final EventService events;
    private final BeneficiaryService beneficiaries;

    public DashboardFacade(DonationService donations, VolunteerService volunteers,
                           EventService events, BeneficiaryService beneficiaries) {
        this.donations = donations;
        this.volunteers = volunteers;
        this.events = events;
        this.beneficiaries = beneficiaries;
    }

    public Map<String, String> getStats() {
        double total = 0;
        for (Donation donation : donations.getDonations()) {
            total += donation.getAmount();
        }
        Map<String, String> stats = new LinkedHashMap<String, String>();
        stats.put("Donors", String.valueOf(donations.getDonors().size()));
        stats.put("Total donated", String.format("%,.2f", total));
        stats.put("Volunteers", String.valueOf(volunteers.getAll().size()));
        stats.put("Events", String.valueOf(events.getAll().size()));
        stats.put("Beneficiaries", String.valueOf(beneficiaries.getAll().size()));
        return stats;
    }

    public List<Donation> getRecentDonations(int limit) {
        List<Donation> all = new ArrayList<>(donations.getDonations());
        all.sort(Comparator.comparing(Donation::getDate, Comparator.nullsFirst(Comparator.naturalOrder()))
                .thenComparingInt(Donation::getId));
        List<Donation> recent = new ArrayList<Donation>();
        for (int index = all.size() - 1; index >= 0 && recent.size() < limit; index--) {
            recent.add(all.get(index));
        }
        return recent;
    }

    public List<Event> getEvents() {
        return events.getAll();
    }
}

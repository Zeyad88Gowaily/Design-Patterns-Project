package nonprofit.template;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import nonprofit.model.CheckDonation;
import nonprofit.model.Donation;
import nonprofit.model.Donor;
import nonprofit.model.OnlineDonation;
import nonprofit.model.Volunteer;

class DocumentTemplateTest {
    private static class DatedDonation extends CheckDonation {
        DatedDonation(Donor owner, double amount, String day) {
            super(owner, amount);
            date = LocalDate.parse(day);
        }
    }

    @Test
    void statementUsesOnlyTheSelectedDonorAndCalendarYear() {
        Donor donor = new Donor("Ali", "ali@example.org", "");
        Donor reloaded = new Donor("Ali", "ali@example.org", "");
        Donor other = new Donor("Ali", "other@example.org", "");
        donor.setId(7);
        reloaded.setId(7);
        other.setId(8);
        List<Donation> gifts = List.of(
                new DatedDonation(donor, 80, "2024-12-31"),
                new DatedDonation(reloaded, 10, "2025-01-01"),
                new DatedDonation(other, 90, "2025-06-01"),
                new DatedDonation(donor, 25, "2025-12-31"),
                new DatedDonation(donor, 100, "2026-01-01"));
        String doc = new TaxDocument(donor, gifts, 2025).generate();
        assertTrue(doc.contains("Tax year: 2025"));
        assertTrue(doc.contains("2025-01-01"));
        assertTrue(doc.contains("2025-12-31"));
        assertFalse(doc.contains("2024-12-31"));
        assertFalse(doc.contains("2025-06-01"));
        assertFalse(doc.contains("2026-01-01"));
        assertTrue(doc.contains("Total: $35.00"));

        String empty = new TaxDocument(donor, gifts, 2023).generate();
        assertTrue(empty.contains("No donations recorded."));
        assertTrue(empty.contains("Total: $0.00"));
        assertThrows(IllegalArgumentException.class, () -> new TaxDocument(donor, gifts, 0));
    }

    @Test
    void generatesDonationReceiptWithFixedTemplate() {
        Donor donor = new Donor("Amina", "amina@example.org", "555-0100", "email");
        OnlineDonation donation = new OnlineDonation(donor, 100.0);
        donation.setDecoratorDescription("GiftAid +25%");

        String doc = new DonationReceiptDocument(donation).generate();
        assertTrue(doc.startsWith("=== MissionOS Official Document ==="));
        assertTrue(doc.contains("Amina"));
        assertTrue(doc.contains("GiftAid +25%"));
        assertTrue(doc.contains("Total Amount: $100.00"));
        assertTrue(doc.endsWith("Thank you for supporting MissionOS."));
    }

    @Test
    void generatesTaxDocumentSummingAllDonorDonations() {
        Donor donor = new Donor("Omar", "omar@example.org", "555-0200", "email");
        String doc = new TaxDocument(donor, List.of(
                new OnlineDonation(donor, 50.0),
                new CheckDonation(donor, 75.0)
        )).generate();

        assertTrue(doc.startsWith("=== MissionOS Official Document ==="));
        assertTrue(doc.contains("Omar"));
        assertTrue(doc.contains("Annual Tax-Deductible Total: $125.00"));
        assertTrue(doc.endsWith("Thank you for supporting MissionOS."));
    }

    @Test
    void generatesVolunteerCertificateDocument() {
        Volunteer volunteer = new Volunteer("Salma", "salma@example.org");
        volunteer.getSkills().add("First Aid");
        volunteer.addHours(12.5);

        String doc = new VolunteerCertificateDocument(volunteer).generate();
        assertTrue(doc.contains("Salma"));
        assertTrue(doc.contains("First Aid"));
        assertTrue(doc.contains("Total Hours Completed: 12.5"));
    }
}

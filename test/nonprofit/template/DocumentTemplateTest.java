package nonprofit.template;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import nonprofit.model.CheckDonation;
import nonprofit.model.Donor;
import nonprofit.model.OnlineDonation;
import nonprofit.model.Volunteer;

class DocumentTemplateTest {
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

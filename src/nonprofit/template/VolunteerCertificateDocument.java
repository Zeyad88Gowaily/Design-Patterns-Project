package nonprofit.template;

import nonprofit.model.Volunteer;

// Template subclass building a volunteer hours certificate.
public class VolunteerCertificateDocument extends DocumentTemplate {
    private final Volunteer volunteer;

    public VolunteerCertificateDocument(Volunteer volunteer) {
        this.volunteer = volunteer;
    }

    @Override
    protected String buildBody() {
        String skills;
        if (volunteer.getSkills().isEmpty()) {
            skills = "General Support";
        } else {
            skills = String.join(", ", volunteer.getSkills());
        }
        return "Certificate of Appreciation\n"
                + "Presented to: " + volunteer.getName() + "\n"
                + "Skills contributed: " + skills;
    }

    @Override
    protected String buildSummary() {
        return "Total Hours Completed: " + String.format("%.1f", volunteer.getHours());
    }
}

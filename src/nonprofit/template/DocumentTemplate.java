package nonprofit.template;

// Template Method defining the fixed official document layout.
public abstract class DocumentTemplate {
    // Fixed template skeleton: header, body, summary, then footer.
    public final String generate() {
        return buildHeader() + "\n" + buildBody() + "\n" + buildSummary() + "\n" + buildFooter();
    }

    protected String buildHeader() {
        return "=== MissionOS Official Document ===";
    }

    protected abstract String buildBody();

    protected abstract String buildSummary();

    protected String buildFooter() {
        return "Thank you for supporting MissionOS.";
    }
}

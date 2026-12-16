package nonprofit.repository;

import nonprofit.model.*;

/* Singleton: the single access point to all repositories. */
public class DataStore {
    private static DataStore instance;

    private final Repository<Donor> donors;
    private final Repository<Donation> donations;
    private final Repository<Volunteer> volunteers;
    private final Repository<Event> events;
    private final Repository<Beneficiary> beneficiaries;
    private final Repository<LookupItem> lookups;
    private final Repository<Registration> registrations;
    private final Repository<Ticket> tickets;

    private DataStore(SupabaseRestClient supabaseClient) {
        donors = new SupabaseRepository<Donor>(supabaseClient, "donors", Donor.class);
        donations = new DonationRepository(supabaseClient);
        volunteers = new SupabaseRepository<Volunteer>(supabaseClient, "volunteers", Volunteer.class);
        events = new EventRepository(supabaseClient);
        beneficiaries = new SupabaseRepository<Beneficiary>(supabaseClient, "beneficiaries", Beneficiary.class);
        lookups = new SupabaseRepository<LookupItem>(supabaseClient, "lookups", LookupItem.class);
        registrations = new SupabaseRepository<Registration>(supabaseClient, "registrations", Registration.class);
        tickets = new SupabaseRepository<Ticket>(supabaseClient, "tickets", Ticket.class);
    }

    public static synchronized void configure(SupabaseRestClient supabaseClient) {
        if (supabaseClient == null) {
            throw new IllegalArgumentException("A Supabase client is required.");
        }
        if (instance == null) {
            instance = new DataStore(supabaseClient);
        }
    }

    public static synchronized DataStore getInstance() {
        if (instance == null) {
            throw new IllegalStateException("DataStore must be configured with an authenticated Supabase client.");
        }
        return instance;
    }

    public Repository<Donor> donors() { return donors; }
    public Repository<Donation> donations() { return donations; }
    public Repository<Volunteer> volunteers() { return volunteers; }
    public Repository<Event> events() { return events; }
    public Repository<Beneficiary> beneficiaries() { return beneficiaries; }
    public Repository<LookupItem> lookups() { return lookups; }
    public Repository<Registration> registrations() { return registrations; }
    public Repository<Ticket> tickets() { return tickets; }
}

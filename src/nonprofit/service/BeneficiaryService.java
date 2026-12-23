package nonprofit.service;

import java.util.List;

import nonprofit.model.Beneficiary;
import nonprofit.repository.DataStore;

// Service for managing beneficiary records.
public class BeneficiaryService {
    private DataStore db = DataStore.getInstance();

    public Beneficiary add(String name, String contact, String need) {
        return db.beneficiaries().add(new Beneficiary(name, contact, need));
    }

    public List<Beneficiary> getAll() { return db.beneficiaries().getAll(); }

    public Beneficiary getById(int id) { return db.beneficiaries().getById(id); }

    public boolean update(int id, String name, String contact, String need) {
        Beneficiary beneficiary = db.beneficiaries().getById(id);
        if (beneficiary == null) return false;
        if (name != null && !name.isEmpty())       beneficiary.setName(name);
        if (contact != null && !contact.isEmpty()) beneficiary.setContact(contact);
        if (need != null && !need.isEmpty())       beneficiary.setNeed(need);
        return db.beneficiaries().save(beneficiary);
    }

    public boolean delete(int id) { return db.beneficiaries().remove(id); }
}

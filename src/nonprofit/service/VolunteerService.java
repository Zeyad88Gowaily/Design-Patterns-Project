package nonprofit.service;

import java.util.ArrayList;
import java.util.List;

import nonprofit.model.Volunteer;
import nonprofit.repository.DataStore;

// Service for volunteers, skills, availability, hours, and matching.
public class VolunteerService {
    private DataStore db = DataStore.getInstance();

    public Volunteer add(String name, String email, String skill) {
        Volunteer volunteer = new Volunteer(name, email);
        if (skill != null && skill.length() > 0) {
            volunteer.getSkills().add(skill);
        }
        return db.volunteers().add(volunteer);
    }

    public List<Volunteer> getAll()       { return db.volunteers().getAll(); }
    public Volunteer getById(int id)      { return db.volunteers().getById(id); }

    public boolean update(int id, String name, String email) {
        Volunteer volunteer = db.volunteers().getById(id);
        if (volunteer == null) return false;
        if (name != null && name.length() > 0) volunteer.setName(name);
        if (email != null && email.length() > 0) volunteer.setEmail(email);
        return db.volunteers().save(volunteer);
    }

    public boolean delete(int id) { return db.volunteers().remove(id); }

    public boolean addSkill(int volunteerId, String skill) {
        Volunteer volunteer = db.volunteers().getById(volunteerId);
        if (volunteer == null || skill == null || skill.isEmpty()) return false;
        if (!volunteer.getSkills().contains(skill)) {
            volunteer.getSkills().add(skill);
        }
        return db.volunteers().save(volunteer);
    }

    public boolean setAvailability(int volunteerId, List<String> days) {
        Volunteer volunteer = db.volunteers().getById(volunteerId);
        if (volunteer == null) return false;
        volunteer.getAvailability().clear();
        volunteer.getAvailability().addAll(days);
        return db.volunteers().save(volunteer);
    }

    // Add positive hours to the volunteer and save.
    public boolean addHours(int volunteerId, double hours) {
        if (hours <= 0) {
            throw new IllegalArgumentException("Hours must be greater than zero.");
        }
        Volunteer volunteer = db.volunteers().getById(volunteerId);
        if (volunteer == null) {
            return false;
        }
        volunteer.addHours(hours);
        return db.volunteers().save(volunteer);
    }

    public List<Volunteer> matchBySkill(String requiredSkill) {
        List<Volunteer> matched = new ArrayList<Volunteer>();
        for (Volunteer volunteer : db.volunteers().getAll()) {
            for (String skill : volunteer.getSkills()) {
                if (skill.equalsIgnoreCase(requiredSkill)) {
                    matched.add(volunteer);
                    break;
                }
            }
        }
        return matched;
    }

    public List<Volunteer> matchByAvailability(String day) {
        List<Volunteer> matched = new ArrayList<Volunteer>();
        for (Volunteer volunteer : db.volunteers().getAll()) {
            for (String availableDay : volunteer.getAvailability()) {
                if (availableDay.equalsIgnoreCase(day)) {
                    matched.add(volunteer);
                    break;
                }
            }
        }
        return matched;
    }
}

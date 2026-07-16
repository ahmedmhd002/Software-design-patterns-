package data;

import model.Job;
import model.User;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DataManager {
    private static DataManager instance;
    private Map<String, User> users;
    private List<Job> jobs;
    private User currentUser;

    private DataManager() {
        users = new HashMap<>();
        jobs = new ArrayList<>();

        // ===== DEFAULT TEST ACCOUNTS =====
        // Company account: username=c, password=c
        model.Company techCorp = new model.Company("c", "c", "tech@company.com");
        techCorp.setCompanyName("TechCorp Inc.");
        techCorp.setDescription("Leading software development company");
        users.put("c", techCorp);

        // Applicant account: username=a, password=a
        model.Applicant john = new model.Applicant("a", "a", "john@email.com");
        john.setResume("5 years Java experience, BS Computer Science");
        john.setJobPreferences("Remote work, Full-time, Software Developer");
        users.put("a", john);

        // Sample job posted by the company
        Job sampleJob = new Job("Software Developer", "Build amazing applications", "c", "New York",
                "Java, Spring Boot");
        sampleJob.setResponsibilities("Develop features, Code review, Team collaboration");
        sampleJob.setBenefits("Health insurance, Remote work, 401k");
        sampleJob.setHowToApply("Click Apply button below");
        jobs.add(sampleJob);

        // Keep old admin account for backwards compatibility
        users.put("admin", new model.Company("admin", "admin", "admin@company.com"));
    }

    public static synchronized DataManager getInstance() {
        if (instance == null) {
            instance = new DataManager();
        }
        return instance;
    }

    public void registerUser(User user) {
        users.put(user.getUsername(), user);
    }

    /**
     * Checks if a username is already taken.
     * 
     * @param username The username to check
     * @return true if username exists, false otherwise
     */
    public boolean isUsernameTaken(String username) {
        return users.containsKey(username);
    }

    public User login(String username, String password) {
        User user = users.get(username);
        if (user != null && user.getPassword().equals(password)) {
            currentUser = user;
            return user;
        }
        return null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void logout() {
        currentUser = null;
    }

    public List<Job> getJobs() {
        return jobs;
    }

    public List<Job> getJobsByCompany(String companyUsername) {
        List<Job> companyJobs = new ArrayList<>();
        for (Job job : jobs) {
            if (job.getCompanyUsername().equals(companyUsername)) {
                companyJobs.add(job);
            }
        }
        return companyJobs;
    }

    public Job getJobById(String jobId) {
        for (Job job : jobs) {
            if (job.getId().equals(jobId)) {
                return job;
            }
        }
        return null;
    }

    public User getUser(String username) {
        return users.get(username);
    }

    public List<User> getAllApplicants() {
        List<User> applicants = new ArrayList<>();
        for (User user : users.values()) {
            if ("APPLICANT".equals(user.getRole())) {
                applicants.add(user);
            }
        }
        return applicants;
    }

    private List<DataListener> listeners = new ArrayList<>();

    public void addDataListener(DataListener listener) {
        listeners.add(listener);
    }

    public void removeDataListener(DataListener listener) {
        listeners.remove(listener);
    }

    private void notifyListeners() {
        for (DataListener listener : listeners) {
            listener.onDataChanged();
        }
    }

    public void addJob(Job job) {
        jobs.add(job);
        notifyListeners();
    }

    public void updateJob(Job job) {
        // In-memory update is automatic if reference is same, but we notify
        notifyListeners();
    }

    public void updateUser(User user) {
        // In-memory update is automatic with reference, notify UI to refresh
        notifyListeners();
    }

    public void deleteJob(String jobId) {
        jobs.removeIf(job -> job.getId().equals(jobId));
        notifyListeners();
    }

    public List<Job> getActiveJobs() {
        List<Job> activeJobs = new ArrayList<>();
        for (Job job : jobs) {
            if (job.isActive()) {
                activeJobs.add(job);
            }
        }
        return activeJobs;
    }

    public List<Job> getSavedJobsForApplicant(String username) {
        User user = users.get(username);
        if (user instanceof model.Applicant) {
            model.Applicant applicant = (model.Applicant) user;
            List<Job> savedJobs = new ArrayList<>();
            for (String jobId : applicant.getSavedJobIds()) {
                Job job = getJobById(jobId);
                if (job != null) {
                    savedJobs.add(job);
                }
            }
            return savedJobs;
        }
        return new ArrayList<>();
    }
}

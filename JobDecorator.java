package decorator;

import model.Job;
import java.util.List;

/**
 * Abstract decorator class for Job objects.
 * Implements the Decorator Pattern to add behavior to jobs dynamically.
 */
public abstract class JobDecorator extends Job {
    protected Job decoratedJob;

    public JobDecorator(Job job) {
        super(job.getTitle(), job.getDescription(), job.getCompanyUsername(),
                job.getLocation(), job.getQualifications());
        this.decoratedJob = job;
    }

    @Override
    public String getId() {
        return decoratedJob.getId();
    }

    @Override
    public String getTitle() {
        return decoratedJob.getTitle();
    }

    @Override
    public String getDescription() {
        return decoratedJob.getDescription();
    }

    @Override
    public String getCompanyUsername() {
        return decoratedJob.getCompanyUsername();
    }

    @Override
    public String getLocation() {
        return decoratedJob.getLocation();
    }

    @Override
    public String getQualifications() {
        return decoratedJob.getQualifications();
    }

    @Override
    public String getResponsibilities() {
        return decoratedJob.getResponsibilities();
    }

    @Override
    public String getBenefits() {
        return decoratedJob.getBenefits();
    }

    @Override
    public String getHowToApply() {
        return decoratedJob.getHowToApply();
    }

    @Override
    public String getStatus() {
        return decoratedJob.getStatus();
    }

    @Override
    public void setStatus(String status) {
        decoratedJob.setStatus(status);
    }

    @Override
    public boolean isActive() {
        return decoratedJob.isActive();
    }

    @Override
    public List<String> getApplicantUsernames() {
        return decoratedJob.getApplicantUsernames();
    }

    @Override
    public void addApplicant(String username) {
        decoratedJob.addApplicant(username);
    }

    /**
     * Gets the underlying decorated job.
     */
    public Job getDecoratedJob() {
        return decoratedJob;
    }
}

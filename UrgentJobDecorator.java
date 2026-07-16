package decorator;

import model.Job;

public class UrgentJobDecorator extends JobDecorator {

    public UrgentJobDecorator(Job job) {
        super(job);
    }

    @Override
    public String getTitle() {
        return " URGENT: " + decoratedJob.getTitle();
    }

    @Override
    public String getDescription() {
        return "[URGENT HIRING]\n\n" + decoratedJob.getDescription();
    }
}

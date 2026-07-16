package decorator;

import model.Job;

public class FeaturedJobDecorator extends JobDecorator {

    public FeaturedJobDecorator(Job job) {
        super(job);
    }

    @Override
    public String getTitle() {
        return " FEATURED: " + decoratedJob.getTitle();
    }

    @Override
    public String getDescription() {
        return "[FEATURED POSITION]\n\n" + decoratedJob.getDescription();
    }
}

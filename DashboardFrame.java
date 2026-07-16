package ui;

import data.DataListener;
import data.DataManager;
import model.Applicant;
import model.Company;
import model.Job;
import model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class DashboardFrame extends JFrame implements DataListener {
    private User user;
    private JTabbedPane tabbedPane;

    public DashboardFrame(User user) {
        this.user = user;
        setTitle("Job Portal - " + user.getUsername() + " (" + user.getRole() + ")");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BACKGROUND_COLOR);

        DataManager.getInstance().addDataListener(this);

        // Custom Tabbed Pane
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(Theme.SUBHEADER_FONT);
        tabbedPane.setBackground(Theme.BACKGROUND_COLOR);

        if (user instanceof Applicant) {
            initApplicantTabs();
        } else if (user instanceof Company) {
            initCompanyTabs();
        }

        // Header Panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Theme.PRIMARY_COLOR);
        topPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel welcomeLabel = new JLabel("Welcome, " + user.getUsername());
        Theme.styleLabel(welcomeLabel, Theme.HEADER_FONT, Color.WHITE);
        topPanel.add(welcomeLabel, BorderLayout.WEST);

        JButton logoutButton = new JButton("Logout");
        Theme.styleButton(logoutButton, false);
        // Override for header style
        logoutButton.setBackground(new Color(255, 255, 255, 30)); // Semi-transparent
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setBorder(BorderFactory.createLineBorder(Color.WHITE));

        logoutButton.addActionListener(e -> {
            DataManager.getInstance().logout();
            DataManager.getInstance().removeDataListener(this);
            new LoginFrame();
            dispose();
        });
        topPanel.add(logoutButton, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);

        setVisible(true);
    }

    private void initApplicantTabs() {
        tabbedPane.addTab("Search Jobs", createSearchJobsPanel());
        tabbedPane.addTab("Saved Jobs", createSavedJobsPanel());
        tabbedPane.addTab("My Profile", createProfilePanel());
    }

    private void initCompanyTabs() {
        tabbedPane.addTab("Post Job", createPostJobPanel());
        tabbedPane.addTab("My Jobs", createCompanyJobsPanel());
        tabbedPane.addTab("Search Applicants", createSearchApplicantsPanel());
        tabbedPane.addTab("Company Profile", createProfilePanel());
    }

    private DefaultListModel<String> searchJobModel;
    private DefaultListModel<String> companyJobModel;
    private List<Job> filteredJobs; // Store filtered jobs for proper indexing
    private String currentSearchQuery = ""; // Current search filter

    private JPanel createSearchJobsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Search Bar Panel
        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setBackground(Theme.BACKGROUND_COLOR);
        searchPanel.setBorder(new EmptyBorder(0, 0, 15, 0));

        JLabel searchIcon = new JLabel("");
        searchIcon.setFont(Theme.SUBHEADER_FONT);
        searchPanel.add(searchIcon, BorderLayout.WEST);

        JTextField searchField = new JTextField();
        Theme.styleTextField(searchField);
        searchField.setToolTipText("Search jobs by name...");

        // Add placeholder text behavior
        searchField.setText("Search jobs by name...");
        searchField.setForeground(Theme.TEXT_SECONDARY_COLOR);

        searchField.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (searchField.getText().equals("Search jobs by name...")) {
                    searchField.setText("");
                    searchField.setForeground(Theme.TEXT_COLOR);
                }
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (searchField.getText().isEmpty()) {
                    searchField.setText("Search jobs by name...");
                    searchField.setForeground(Theme.TEXT_SECONDARY_COLOR);
                }
            }
        });

        // Real-time search with DocumentListener
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filterJobs(searchField.getText());
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filterJobs(searchField.getText());
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filterJobs(searchField.getText());
            }
        });

        searchPanel.add(searchField, BorderLayout.CENTER);

        searchJobModel = new DefaultListModel<>();
        JList<String> jobList = new JList<>(searchJobModel);
        jobList.setFont(Theme.BODY_FONT);
        jobList.setFixedCellHeight(40);
        jobList.setSelectionBackground(Theme.SECONDARY_COLOR.brighter());
        jobList.setSelectionForeground(Theme.TEXT_COLOR);

        updateJobList();

        jobList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int index = jobList.getSelectedIndex();
                if (index != -1 && filteredJobs != null && index < filteredJobs.size()) {
                    Job job = filteredJobs.get(index);
                    showJobDetails(job);
                }
            }
        });

        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(jobList), BorderLayout.CENTER);
        return panel;
    }

    private void filterJobs(String query) {
        if (query.equals("Search jobs by name...")) {
            query = "";
        }
        currentSearchQuery = query.toLowerCase().trim();
        updateJobList();
    }

    private void updateJobList() {
        if (searchJobModel == null)
            return;
        searchJobModel.clear();

        List<Job> allJobs = DataManager.getInstance().getJobs();
        filteredJobs = new java.util.ArrayList<>();

        for (Job job : allJobs) {
            // Filter by job title (case-insensitive)
            if (currentSearchQuery.isEmpty() ||
                    job.getTitle().toLowerCase().contains(currentSearchQuery)) {
                filteredJobs.add(job);
                String statusIndicator = job.isActive() ? "" : " [NOT ACCEPTING APPLICATIONS]";
                searchJobModel.addElement(
                        " " + job.getTitle() + " | " + job.getCompanyUsername() + " | " + job.getLocation()
                                + statusIndicator);
            }
        }
    }

    private void showJobDetails(Job job) {
        JTextArea detailsArea = new JTextArea();
        StringBuilder details = new StringBuilder();
        details.append("Title: ").append(job.getTitle()).append("\n\n");
        details.append("Company: ").append(job.getCompanyUsername()).append("\n");
        details.append("Location: ").append(job.getLocation()).append("\n");
        details.append("Status: ").append(job.isActive() ? "Accepting Applications" : "Not Accepting Applications")
                .append("\n\n");

        details.append("Description:\n").append(job.getDescription()).append("\n\n");

        if (!job.getResponsibilities().isEmpty()) {
            details.append("Responsibilities:\n").append(job.getResponsibilities()).append("\n\n");
        }

        details.append("Qualifications:\n").append(job.getQualifications()).append("\n\n");

        if (!job.getBenefits().isEmpty()) {
            details.append("Benefits:\n").append(job.getBenefits()).append("\n\n");
        }

        details.append("How to Apply:\n").append(job.getHowToApply());

        detailsArea.setText(details.toString());
        detailsArea.setFont(Theme.BODY_FONT);
        detailsArea.setEditable(false);
        detailsArea.setWrapStyleWord(true);
        detailsArea.setLineWrap(true);
        detailsArea.setColumns(45);
        detailsArea.setRows(20);
        detailsArea.setCaretPosition(0);

        String[] options;
        if (job.isActive()) {
            options = new String[] { "Apply", "Save Job", "Close" };
        } else {
            options = new String[] { "Save Job", "Close" };
        }

        int choice = JOptionPane.showOptionDialog(this, new JScrollPane(detailsArea), "Job Details",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null,
                options, "Close");

        if (user instanceof Applicant) {
            Applicant applicant = (Applicant) user;
            if (job.isActive() && choice == 0) { // Apply
                if (job.getApplicantUsernames().contains(user.getUsername())) {
                    JOptionPane.showMessageDialog(this, "You have already applied to this job.",
                            "Already Applied", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    job.addApplicant(user.getUsername());
                    DataManager.getInstance().updateJob(job);
                    JOptionPane.showMessageDialog(this, "Application submitted successfully!",
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                }
            } else if ((job.isActive() && choice == 1) || (!job.isActive() && choice == 0)) { // Save Job
                if (applicant.getSavedJobIds().contains(job.getId())) {
                    JOptionPane.showMessageDialog(this, "This job is already in your saved list.",
                            "Already Saved", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    applicant.saveJob(job.getId());
                    DataManager.getInstance().updateUser(applicant);
                    JOptionPane.showMessageDialog(this, "Job saved successfully!",
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        }
    }

    private DefaultListModel<String> savedJobModel;

    private JPanel createSavedJobsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel headerLabel = new JLabel("Your Saved Jobs");
        Theme.styleLabel(headerLabel, Theme.SUBHEADER_FONT, Theme.TEXT_COLOR);
        panel.add(headerLabel, BorderLayout.NORTH);

        savedJobModel = new DefaultListModel<>();
        JList<String> savedJobList = new JList<>(savedJobModel);
        savedJobList.setFont(Theme.BODY_FONT);
        savedJobList.setFixedCellHeight(40);
        savedJobList.setSelectionBackground(Theme.SECONDARY_COLOR.brighter());

        updateSavedJobList();

        savedJobList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int index = savedJobList.getSelectedIndex();
                if (index != -1 && user instanceof Applicant) {
                    Applicant applicant = (Applicant) user;
                    List<String> savedIds = applicant.getSavedJobIds();
                    if (index < savedIds.size()) {
                        Job job = DataManager.getInstance().getJobById(savedIds.get(index));
                        if (job != null) {
                            showSavedJobDetails(job);
                        }
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(savedJobList);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void updateSavedJobList() {
        if (savedJobModel == null)
            return;
        savedJobModel.clear();

        if (user instanceof Applicant) {
            Applicant applicant = (Applicant) user;
            for (String jobId : applicant.getSavedJobIds()) {
                Job job = DataManager.getInstance().getJobById(jobId);
                if (job != null) {
                    savedJobModel.addElement(
                            " " + job.getTitle() + " | " + job.getCompanyUsername() + " | " + job.getLocation());
                }
            }
        }
    }

    private void showSavedJobDetails(Job job) {
        JTextArea detailsArea = new JTextArea();
        StringBuilder details = new StringBuilder();
        details.append("Title: ").append(job.getTitle()).append("\n\n");
        details.append("Company: ").append(job.getCompanyUsername()).append("\n");
        details.append("Location: ").append(job.getLocation()).append("\n");
        details.append("Status: ").append(job.isActive() ? "Accepting Applications" : "Not Accepting Applications")
                .append("\n\n");
        details.append("Description:\n").append(job.getDescription()).append("\n\n");
        if (!job.getResponsibilities().isEmpty()) {
            details.append("Responsibilities:\n").append(job.getResponsibilities()).append("\n\n");
        }
        details.append("Qualifications:\n").append(job.getQualifications()).append("\n\n");
        if (!job.getBenefits().isEmpty()) {
            details.append("Benefits:\n").append(job.getBenefits()).append("\n\n");
        }
        details.append("How to Apply:\n").append(job.getHowToApply());

        detailsArea.setText(details.toString());
        detailsArea.setFont(Theme.BODY_FONT);
        detailsArea.setEditable(false);
        detailsArea.setWrapStyleWord(true);
        detailsArea.setLineWrap(true);
        detailsArea.setColumns(45);
        detailsArea.setRows(18);
        detailsArea.setCaretPosition(0);

        String[] options;
        if (job.isActive()) {
            options = new String[] { "Apply", "Remove from Saved", "Close" };
        } else {
            options = new String[] { "Remove from Saved", "Close" };
        }

        int choice = JOptionPane.showOptionDialog(this, new JScrollPane(detailsArea), "Saved Job Details",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, "Close");

        if (user instanceof Applicant) {
            Applicant applicant = (Applicant) user;
            if (job.isActive() && choice == 0) { // Apply
                if (job.getApplicantUsernames().contains(user.getUsername())) {
                    JOptionPane.showMessageDialog(this, "You have already applied to this job.",
                            "Already Applied", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    job.addApplicant(user.getUsername());
                    DataManager.getInstance().updateJob(job);
                    JOptionPane.showMessageDialog(this, "Application submitted successfully!",
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                }
            } else if ((job.isActive() && choice == 1) || (!job.isActive() && choice == 0)) { // Remove from Saved
                applicant.removeSavedJob(job.getId());
                DataManager.getInstance().updateUser(applicant);
                updateSavedJobList();
                JOptionPane.showMessageDialog(this, "Job removed from saved list.",
                        "Removed", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private Component createPostJobPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.BACKGROUND_COLOR);

        JPanel card = Theme.createCardPanel();
        card.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 10, 8, 10);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;

        int row = 0;

        // Title
        c.gridx = 0;
        c.gridy = row;
        JLabel titleLabel = new JLabel("Job Title:");
        Theme.styleLabel(titleLabel, Theme.BODY_FONT, Theme.TEXT_SECONDARY_COLOR);
        card.add(titleLabel, c);
        c.gridx = 1;
        JTextField titleField = new JTextField(20);
        Theme.styleTextField(titleField);
        card.add(titleField, c);

        // Location
        row++;
        c.gridx = 0;
        c.gridy = row;
        JLabel locationLabel = new JLabel("Location:");
        Theme.styleLabel(locationLabel, Theme.BODY_FONT, Theme.TEXT_SECONDARY_COLOR);
        card.add(locationLabel, c);
        c.gridx = 1;
        JTextField locationField = new JTextField(20);
        Theme.styleTextField(locationField);
        card.add(locationField, c);

        // Description
        row++;
        c.gridx = 0;
        c.gridy = row;
        JLabel descLabel = new JLabel("Description:");
        Theme.styleLabel(descLabel, Theme.BODY_FONT, Theme.TEXT_SECONDARY_COLOR);
        card.add(descLabel, c);
        c.gridx = 1;
        JTextArea descArea = new JTextArea(3, 20);
        Theme.styleTextArea(descArea);
        card.add(new JScrollPane(descArea), c);

        // Responsibilities
        row++;
        c.gridx = 0;
        c.gridy = row;
        JLabel respLabel = new JLabel("Responsibilities:");
        Theme.styleLabel(respLabel, Theme.BODY_FONT, Theme.TEXT_SECONDARY_COLOR);
        card.add(respLabel, c);
        c.gridx = 1;
        JTextArea respArea = new JTextArea(3, 20);
        Theme.styleTextArea(respArea);
        card.add(new JScrollPane(respArea), c);

        // Qualifications
        row++;
        c.gridx = 0;
        c.gridy = row;
        JLabel qualLabel = new JLabel("Qualifications:");
        Theme.styleLabel(qualLabel, Theme.BODY_FONT, Theme.TEXT_SECONDARY_COLOR);
        card.add(qualLabel, c);
        c.gridx = 1;
        JTextArea qualArea = new JTextArea(3, 20);
        Theme.styleTextArea(qualArea);
        card.add(new JScrollPane(qualArea), c);

        // Benefits
        row++;
        c.gridx = 0;
        c.gridy = row;
        JLabel benefitsLabel = new JLabel("Benefits:");
        Theme.styleLabel(benefitsLabel, Theme.BODY_FONT, Theme.TEXT_SECONDARY_COLOR);
        card.add(benefitsLabel, c);
        c.gridx = 1;
        JTextArea benefitsArea = new JTextArea(2, 20);
        Theme.styleTextArea(benefitsArea);
        card.add(new JScrollPane(benefitsArea), c);

        // How to Apply
        row++;
        c.gridx = 0;
        c.gridy = row;
        JLabel howLabel = new JLabel("How to Apply:");
        Theme.styleLabel(howLabel, Theme.BODY_FONT, Theme.TEXT_SECONDARY_COLOR);
        card.add(howLabel, c);
        c.gridx = 1;
        JTextArea howArea = new JTextArea(2, 20);
        Theme.styleTextArea(howArea);
        howArea.setText("Submit your application through this portal.");
        card.add(new JScrollPane(howArea), c);

        // Job Type Options (Decorator Pattern)
        row++;
        c.gridx = 0;
        c.gridy = row;
        JLabel typeLabel = new JLabel("Job Type:");
        Theme.styleLabel(typeLabel, Theme.BODY_FONT, Theme.TEXT_SECONDARY_COLOR);
        card.add(typeLabel, c);
        c.gridx = 1;
        JPanel checkboxPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        checkboxPanel.setBackground(Theme.SURFACE_COLOR);
        JCheckBox urgentCheckbox = new JCheckBox(" Urgent");
        urgentCheckbox.setFont(Theme.BODY_FONT);
        urgentCheckbox.setBackground(Theme.SURFACE_COLOR);
        JCheckBox featuredCheckbox = new JCheckBox(" Featured");
        featuredCheckbox.setFont(Theme.BODY_FONT);
        featuredCheckbox.setBackground(Theme.SURFACE_COLOR);
        checkboxPanel.add(urgentCheckbox);
        checkboxPanel.add(featuredCheckbox);
        card.add(checkboxPanel, c);

        // Post Button
        row++;
        c.gridx = 1;
        c.gridy = row;
        c.anchor = GridBagConstraints.EAST;
        c.fill = GridBagConstraints.NONE;
        JButton postButton = new JButton("Post Job");
        Theme.styleButton(postButton, true);

        postButton.addActionListener(e -> {
            String title = titleField.getText().trim();
            String location = locationField.getText().trim();
            String desc = descArea.getText().trim();
            String resp = respArea.getText().trim();
            String qual = qualArea.getText().trim();
            String benefits = benefitsArea.getText().trim();
            String howTo = howArea.getText().trim();

            if (title.isEmpty() || location.isEmpty() || desc.isEmpty() || qual.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in Title, Location, Description, and Qualifications.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Create base job with all fields
            Job newJob = new Job(title, desc, user.getUsername(), location, qual);
            newJob.setResponsibilities(resp);
            newJob.setBenefits(benefits);
            newJob.setHowToApply(howTo.isEmpty() ? "Submit your application through this portal." : howTo);

            // Apply decorators based on checkbox selections (Decorator Pattern)
            if (urgentCheckbox.isSelected()) {
                newJob = new decorator.UrgentJobDecorator(newJob);
            }
            if (featuredCheckbox.isSelected()) {
                newJob = new decorator.FeaturedJobDecorator(newJob);
            }

            DataManager.getInstance().addJob(newJob);
            JOptionPane.showMessageDialog(this, "Job posted successfully!");

            // Clear fields
            titleField.setText("");
            locationField.setText("");
            descArea.setText("");
            respArea.setText("");
            qualArea.setText("");
            benefitsArea.setText("");
            howArea.setText("Submit your application through this portal.");
            urgentCheckbox.setSelected(false);
            featuredCheckbox.setSelected(false);
        });
        card.add(postButton, c);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.anchor = GridBagConstraints.NORTH;
        panel.add(card, gbc);

        return new JScrollPane(panel);
    }

    private List<Job> companyJobsList;

    private JPanel createCompanyJobsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel headerLabel = new JLabel("Your Job Listings");
        Theme.styleLabel(headerLabel, Theme.SUBHEADER_FONT, Theme.TEXT_COLOR);
        panel.add(headerLabel, BorderLayout.NORTH);

        companyJobModel = new DefaultListModel<>();
        JList<String> jobList = new JList<>(companyJobModel);
        jobList.setFont(Theme.BODY_FONT);
        jobList.setFixedCellHeight(45);
        jobList.setSelectionBackground(Theme.SECONDARY_COLOR.brighter());

        updateCompanyJobList();

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttonPanel.setBackground(Theme.BACKGROUND_COLOR);

        JButton viewApplicantsBtn = new JButton("View Applicants");
        Theme.styleButton(viewApplicantsBtn, true);
        JButton editBtn = new JButton("Edit Job");
        Theme.styleButton(editBtn, false);
        JButton pauseBtn = new JButton("Pause/Resume");
        Theme.styleButton(pauseBtn, false);
        JButton deleteBtn = new JButton("Delete Job");
        Theme.styleButton(deleteBtn, false);
        deleteBtn.setBackground(new Color(220, 53, 69));

        buttonPanel.add(viewApplicantsBtn);
        buttonPanel.add(editBtn);
        buttonPanel.add(pauseBtn);
        buttonPanel.add(deleteBtn);

        viewApplicantsBtn.addActionListener(e -> {
            int index = jobList.getSelectedIndex();
            if (index >= 0 && companyJobsList != null && index < companyJobsList.size()) {
                showApplicantsWithProfiles(companyJobsList.get(index));
            } else {
                JOptionPane.showMessageDialog(this, "Please select a job first.", "No Selection",
                        JOptionPane.WARNING_MESSAGE);
            }
        });

        editBtn.addActionListener(e -> {
            int index = jobList.getSelectedIndex();
            if (index >= 0 && companyJobsList != null && index < companyJobsList.size()) {
                showEditJobDialog(companyJobsList.get(index));
            } else {
                JOptionPane.showMessageDialog(this, "Please select a job first.", "No Selection",
                        JOptionPane.WARNING_MESSAGE);
            }
        });

        pauseBtn.addActionListener(e -> {
            int index = jobList.getSelectedIndex();
            if (index >= 0 && companyJobsList != null && index < companyJobsList.size()) {
                Job job = companyJobsList.get(index);
                if (job.isActive()) {
                    job.setStatus("PAUSED");
                    JOptionPane.showMessageDialog(this, "Job paused. It will show as 'Not Accepting Applications'.");
                } else {
                    job.setStatus("ACTIVE");
                    JOptionPane.showMessageDialog(this, "Job resumed. It is now accepting applications.");
                }
                DataManager.getInstance().updateJob(job);
            } else {
                JOptionPane.showMessageDialog(this, "Please select a job first.", "No Selection",
                        JOptionPane.WARNING_MESSAGE);
            }
        });

        deleteBtn.addActionListener(e -> {
            int index = jobList.getSelectedIndex();
            if (index >= 0 && companyJobsList != null && index < companyJobsList.size()) {
                Job job = companyJobsList.get(index);
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Are you sure you want to delete \"" + job.getTitle() + "\"?\nThis action cannot be undone.",
                        "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (confirm == JOptionPane.YES_OPTION) {
                    DataManager.getInstance().deleteJob(job.getId());
                    JOptionPane.showMessageDialog(this, "Job deleted successfully.");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a job first.", "No Selection",
                        JOptionPane.WARNING_MESSAGE);
            }
        });

        panel.add(new JScrollPane(jobList), BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void updateCompanyJobList() {
        if (companyJobModel == null)
            return;
        companyJobModel.clear();
        companyJobsList = DataManager.getInstance().getJobsByCompany(user.getUsername());
        for (Job job : companyJobsList) {
            String status = job.isActive() ? "[ACTIVE]" : "[PAUSED]";
            companyJobModel.addElement(
                    status + " " + job.getTitle() + " (" + job.getApplicantUsernames().size() + " applicants)");
        }
    }

    private void showApplicantsWithProfiles(Job job) {
        if (job.getApplicantUsernames().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No applicants yet for this job.", "No Applicants",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        DefaultListModel<String> applicantModel = new DefaultListModel<>();
        for (String username : job.getApplicantUsernames()) {
            User applicantUser = DataManager.getInstance().getUser(username);
            if (applicantUser instanceof Applicant) {
                applicantModel.addElement(username + " - " + applicantUser.getEmail());
            }
        }

        JList<String> applicantList = new JList<>(applicantModel);
        applicantList.setFont(Theme.BODY_FONT);
        applicantList.setFixedCellHeight(35);

        JPanel dialogPanel = new JPanel(new BorderLayout());
        dialogPanel.add(new JLabel("Click on an applicant to view their full profile:"), BorderLayout.NORTH);
        dialogPanel.add(new JScrollPane(applicantList), BorderLayout.CENTER);
        dialogPanel.setPreferredSize(new Dimension(400, 300));

        applicantList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int index = applicantList.getSelectedIndex();
                if (index >= 0 && index < job.getApplicantUsernames().size()) {
                    String username = job.getApplicantUsernames().get(index);
                    showApplicantProfile(username);
                }
            }
        });

        JOptionPane.showMessageDialog(this, dialogPanel, "Applicants for: " + job.getTitle(),
                JOptionPane.PLAIN_MESSAGE);
    }

    private void showApplicantProfile(String username) {
        User applicantUser = DataManager.getInstance().getUser(username);
        if (!(applicantUser instanceof Applicant))
            return;

        Applicant applicant = (Applicant) applicantUser;
        StringBuilder profile = new StringBuilder();
        profile.append("Username: ").append(applicant.getUsername()).append("\n\n");
        profile.append("Email: ").append(applicant.getEmail()).append("\n\n");
        profile.append("Resume:\n").append(applicant.getResume().isEmpty() ? "(Not provided)" : applicant.getResume())
                .append("\n\n");
        profile.append("Job Preferences:\n")
                .append(applicant.getJobPreferences().isEmpty() ? "(Not specified)" : applicant.getJobPreferences());

        JTextArea profileArea = new JTextArea(profile.toString());
        profileArea.setFont(Theme.BODY_FONT);
        profileArea.setEditable(false);
        profileArea.setWrapStyleWord(true);
        profileArea.setLineWrap(true);
        profileArea.setColumns(40);
        profileArea.setRows(12);

        JOptionPane.showMessageDialog(this, new JScrollPane(profileArea), "Applicant Profile: " + username,
                JOptionPane.PLAIN_MESSAGE);
    }

    private void showEditJobDialog(Job job) {
        JPanel dialogPanel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0;
        c.gridy = 0;
        dialogPanel.add(new JLabel("Title:"), c);
        c.gridx = 1;
        JTextField titleField = new JTextField(job.getTitle(), 25);
        dialogPanel.add(titleField, c);

        c.gridx = 0;
        c.gridy = 1;
        dialogPanel.add(new JLabel("Location:"), c);
        c.gridx = 1;
        JTextField locationField = new JTextField(job.getLocation(), 25);
        dialogPanel.add(locationField, c);

        c.gridx = 0;
        c.gridy = 2;
        dialogPanel.add(new JLabel("Description:"), c);
        c.gridx = 1;
        JTextArea descArea = new JTextArea(job.getDescription(), 3, 25);
        descArea.setLineWrap(true);
        dialogPanel.add(new JScrollPane(descArea), c);

        c.gridx = 0;
        c.gridy = 3;
        dialogPanel.add(new JLabel("Responsibilities:"), c);
        c.gridx = 1;
        JTextArea respArea = new JTextArea(job.getResponsibilities(), 3, 25);
        respArea.setLineWrap(true);
        dialogPanel.add(new JScrollPane(respArea), c);

        c.gridx = 0;
        c.gridy = 4;
        dialogPanel.add(new JLabel("Qualifications:"), c);
        c.gridx = 1;
        JTextArea qualArea = new JTextArea(job.getQualifications(), 3, 25);
        qualArea.setLineWrap(true);
        dialogPanel.add(new JScrollPane(qualArea), c);

        c.gridx = 0;
        c.gridy = 5;
        dialogPanel.add(new JLabel("Benefits:"), c);
        c.gridx = 1;
        JTextArea benefitsArea = new JTextArea(job.getBenefits(), 2, 25);
        benefitsArea.setLineWrap(true);
        dialogPanel.add(new JScrollPane(benefitsArea), c);

        c.gridx = 0;
        c.gridy = 6;
        dialogPanel.add(new JLabel("How to Apply:"), c);
        c.gridx = 1;
        JTextArea howArea = new JTextArea(job.getHowToApply(), 2, 25);
        howArea.setLineWrap(true);
        dialogPanel.add(new JScrollPane(howArea), c);

        int result = JOptionPane.showConfirmDialog(this, new JScrollPane(dialogPanel),
                "Edit Job: " + job.getTitle(), JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            job.setTitle(titleField.getText().trim());
            job.setLocation(locationField.getText().trim());
            job.setDescription(descArea.getText().trim());
            job.setResponsibilities(respArea.getText().trim());
            job.setQualifications(qualArea.getText().trim());
            job.setBenefits(benefitsArea.getText().trim());
            job.setHowToApply(howArea.getText().trim());
            DataManager.getInstance().updateJob(job);
            JOptionPane.showMessageDialog(this, "Job updated successfully!");
        }
    }

    private JPanel createSearchApplicantsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel headerPanel = new JPanel(new BorderLayout(10, 0));
        headerPanel.setBackground(Theme.BACKGROUND_COLOR);
        headerPanel.setBorder(new EmptyBorder(0, 0, 15, 0));

        JLabel headerLabel = new JLabel("Search Applicants Who Applied to Your Jobs");
        Theme.styleLabel(headerLabel, Theme.SUBHEADER_FONT, Theme.TEXT_COLOR);
        headerPanel.add(headerLabel, BorderLayout.NORTH);

        JTextField searchField = new JTextField();
        Theme.styleTextField(searchField);
        searchField.setToolTipText("Search by username or email...");
        headerPanel.add(searchField, BorderLayout.CENTER);

        DefaultListModel<String> applicantSearchModel = new DefaultListModel<>();
        JList<String> applicantList = new JList<>(applicantSearchModel);
        applicantList.setFont(Theme.BODY_FONT);
        applicantList.setFixedCellHeight(40);
        applicantList.setSelectionBackground(Theme.SECONDARY_COLOR.brighter());

        // Get all unique applicants who applied to this company's jobs
        java.util.Set<String> uniqueApplicants = new java.util.HashSet<>();
        for (Job job : DataManager.getInstance().getJobsByCompany(user.getUsername())) {
            uniqueApplicants.addAll(job.getApplicantUsernames());
        }

        java.util.List<String> applicantUsernames = new java.util.ArrayList<>(uniqueApplicants);

        // Populate initial list
        for (String username : applicantUsernames) {
            User applicantUser = DataManager.getInstance().getUser(username);
            if (applicantUser != null) {
                applicantSearchModel.addElement(username + " - " + applicantUser.getEmail());
            }
        }

        // Search filter
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void filterApplicants() {
                String query = searchField.getText().toLowerCase().trim();
                applicantSearchModel.clear();
                for (String username : applicantUsernames) {
                    User applicantUser = DataManager.getInstance().getUser(username);
                    if (applicantUser != null) {
                        String displayText = username + " - " + applicantUser.getEmail();
                        if (query.isEmpty() || displayText.toLowerCase().contains(query)) {
                            applicantSearchModel.addElement(displayText);
                        }
                    }
                }
            }

            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filterApplicants();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filterApplicants();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filterApplicants();
            }
        });

        // Click to view profile
        applicantList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int index = applicantList.getSelectedIndex();
                if (index >= 0) {
                    String selected = applicantSearchModel.getElementAt(index);
                    String username = selected.split(" - ")[0];
                    showApplicantProfile(username);
                }
            }
        });

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(applicantList), BorderLayout.CENTER);

        JLabel instructionLabel = new JLabel("Click on an applicant to view their full profile.");
        instructionLabel.setFont(Theme.BODY_FONT);
        instructionLabel.setBorder(new EmptyBorder(10, 0, 0, 0));
        panel.add(instructionLabel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.BACKGROUND_COLOR);

        JPanel card = Theme.createCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        // Username row
        JPanel usernameRow = createProfileRow("Username:", user.getUsername());
        card.add(usernameRow);
        card.add(Box.createVerticalStrut(15));

        // Email row
        JPanel emailRow = createProfileRow("Email:", user.getEmail());
        card.add(emailRow);
        card.add(Box.createVerticalStrut(15));

        // Role-specific fields
        if (user instanceof Applicant) {
            Applicant applicant = (Applicant) user;
            JPanel resumeRow = createProfileRow("Resume:",
                    applicant.getResume().isEmpty() ? "(Not set)" : applicant.getResume());
            card.add(resumeRow);
            card.add(Box.createVerticalStrut(15));

            JPanel prefsRow = createProfileRow("Job Preferences:",
                    applicant.getJobPreferences().isEmpty() ? "(Not set)" : applicant.getJobPreferences());
            card.add(prefsRow);
            card.add(Box.createVerticalStrut(15));
        } else if (user instanceof Company) {
            Company company = (Company) user;
            JPanel companyNameRow = createProfileRow("Company Name:", company.getCompanyName());
            card.add(companyNameRow);
            card.add(Box.createVerticalStrut(15));

            JPanel descRow = createProfileRow("Description:",
                    company.getDescription().isEmpty() ? "(Not set)" : company.getDescription());
            card.add(descRow);
            card.add(Box.createVerticalStrut(15));
        }

        // Edit Profile Button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(Theme.SURFACE_COLOR);
        JButton editButton = new JButton(" Edit Profile");
        Theme.styleButton(editButton, true);

        editButton.addActionListener(e -> showEditProfileDialog());

        buttonPanel.add(editButton);
        card.add(buttonPanel);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.anchor = GridBagConstraints.NORTH;
        panel.add(card, gbc);

        return panel;
    }

    private JPanel createProfileRow(String label, String value) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setBackground(Theme.SURFACE_COLOR);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        JLabel labelComp = new JLabel(label);
        Theme.styleLabel(labelComp, Theme.BODY_FONT, Theme.TEXT_SECONDARY_COLOR);
        labelComp.setPreferredSize(new Dimension(120, 25));
        row.add(labelComp, BorderLayout.WEST);

        JLabel valueComp = new JLabel(value);
        Theme.styleLabel(valueComp, Theme.SUBHEADER_FONT, Theme.TEXT_COLOR);
        row.add(valueComp, BorderLayout.CENTER);

        return row;
    }

    private void showEditProfileDialog() {
        JPanel dialogPanel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;

        // Email field (common to all users)
        c.gridx = 0;
        c.gridy = 0;
        dialogPanel.add(new JLabel("Email:"), c);
        c.gridx = 1;
        JTextField emailField = new JTextField(user.getEmail(), 20);
        dialogPanel.add(emailField, c);

        // Password field (common to all users)
        c.gridx = 0;
        c.gridy = 1;
        dialogPanel.add(new JLabel("New Password:"), c);
        c.gridx = 1;
        JPasswordField passwordField = new JPasswordField(20);
        dialogPanel.add(passwordField, c);

        c.gridx = 0;
        c.gridy = 2;
        dialogPanel.add(new JLabel("(Leave blank to keep current)"), c);

        JTextField resumeField = null;
        JTextArea jobPrefsArea = null;
        JTextField companyNameField = null;
        JTextArea descriptionArea = null;

        if (user instanceof Applicant) {
            Applicant applicant = (Applicant) user;

            c.gridx = 0;
            c.gridy = 3;
            dialogPanel.add(new JLabel("Resume:"), c);
            c.gridx = 1;
            resumeField = new JTextField(applicant.getResume(), 20);
            dialogPanel.add(resumeField, c);

            c.gridx = 0;
            c.gridy = 4;
            dialogPanel.add(new JLabel("Job Preferences:"), c);
            c.gridx = 1;
            jobPrefsArea = new JTextArea(applicant.getJobPreferences(), 2, 20);
            jobPrefsArea.setLineWrap(true);
            jobPrefsArea.setWrapStyleWord(true);
            dialogPanel.add(new JScrollPane(jobPrefsArea), c);

        } else if (user instanceof Company) {
            Company company = (Company) user;

            c.gridx = 0;
            c.gridy = 3;
            dialogPanel.add(new JLabel("Company Name:"), c);
            c.gridx = 1;
            companyNameField = new JTextField(company.getCompanyName(), 20);
            dialogPanel.add(companyNameField, c);

            c.gridx = 0;
            c.gridy = 4;
            dialogPanel.add(new JLabel("Description:"), c);
            c.gridx = 1;
            descriptionArea = new JTextArea(company.getDescription(), 3, 20);
            descriptionArea.setLineWrap(true);
            descriptionArea.setWrapStyleWord(true);
            dialogPanel.add(new JScrollPane(descriptionArea), c);
        }

        int result = JOptionPane.showConfirmDialog(this, dialogPanel,
                "Edit Profile", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            // Validate email format
            String newEmail = emailField.getText().trim();
            if (!newEmail.isEmpty() && !util.ValidationUtils.isValidEmail(newEmail)) {
                JOptionPane.showMessageDialog(this,
                        "Please enter a valid email address (e.g., user@example.com).",
                        "Invalid Email", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Validate password if provided
            String newPassword = new String(passwordField.getPassword()).trim();
            if (!newPassword.isEmpty() && !util.ValidationUtils.isValidPassword(newPassword)) {
                JOptionPane.showMessageDialog(this,
                        "Password must be at least 4 characters long.",
                        "Invalid Password", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Update email
            if (!newEmail.isEmpty()) {
                user.setEmail(newEmail);
            }

            // Update password if provided
            if (!newPassword.isEmpty()) {
                user.setPassword(newPassword);
            }

            // Update role-specific fields
            if (user instanceof Applicant) {
                if (resumeField != null) {
                    ((Applicant) user).setResume(resumeField.getText().trim());
                }
                if (jobPrefsArea != null) {
                    ((Applicant) user).setJobPreferences(jobPrefsArea.getText().trim());
                }
            } else if (user instanceof Company) {
                if (companyNameField != null) {
                    ((Company) user).setCompanyName(companyNameField.getText().trim());
                }
                if (descriptionArea != null) {
                    ((Company) user).setDescription(descriptionArea.getText().trim());
                }
            }

            // Notify data manager and refresh UIiiii ystaaaaaaaaa
            DataManager.getInstance().updateUser(user);

            // Refresh the profile tab
            refreshProfileTab();

            JOptionPane.showMessageDialog(this, "Profile updated successfully!");
        }
    }

    private void refreshProfileTab() {
        // Find and replace the profile panel in the tabbed pane
        int profileTabIndex = -1;
        String profileTabTitle = (user instanceof Company) ? "Company Profile" : "My Profile";

        for (int i = 0; i < tabbedPane.getTabCount(); i++) {
            if (tabbedPane.getTitleAt(i).equals(profileTabTitle)) {
                profileTabIndex = i;
                break;
            }
        }

        if (profileTabIndex != -1) {
            tabbedPane.setComponentAt(profileTabIndex, createProfilePanel());
        }
    }

    @Override
    public void onDataChanged() {
        SwingUtilities.invokeLater(() -> {
            if (user instanceof Applicant) {
                updateJobList();
                updateSavedJobList();
            } else if (user instanceof Company) {
                updateCompanyJobList();
            }
        });
    }
}

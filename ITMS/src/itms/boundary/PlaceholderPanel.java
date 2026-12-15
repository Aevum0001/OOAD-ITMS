package itms.boundary;

import itms.entity.User;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;

/**
 * Shown for a role whose module has not registered its dashboard yet (see itms.AppModules).
 * Also a live check of the Observer wiring: the counts update when another window changes data.
 */
public class PlaceholderPanel extends BasePanel {

    private static final long serialVersionUID = 1L;

    private final JTextArea counts = new JTextArea();

    public PlaceholderPanel(User user) {
        super();
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        add(new JLabel("<html><b>" + user.getRole().getDisplayName() + " module not integrated yet.</b><br>"
                + "Register its dashboard in itms.AppModules.registerAll().</html>"), BorderLayout.NORTH);
        counts.setEditable(false);
        counts.setFont(new java.awt.Font(java.awt.Font.MONOSPACED, java.awt.Font.PLAIN, 13));
        add(new JScrollPane(counts), BorderLayout.CENTER);
    }

    @Override
    protected void refresh() {
        counts.setText("Shared data currently loaded\n\n"
                + String.format("%-14s %d%n", "Users", store.getUsers().size())
                + String.format("%-14s %d%n", "Companies", store.getCompanies().size())
                + String.format("%-14s %d%n", "Opportunities", store.getOpportunities().size())
                + String.format("%-14s %d%n", "Applications", store.getApplications().size())
                + String.format("%-14s %d%n", "Placements", store.getPlacements().size())
                + String.format("%-14s %d%n", "Weekly reports", store.getReports().size())
                + String.format("%-14s %d%n", "Evaluations", store.getEvaluations().size()));
    }
}

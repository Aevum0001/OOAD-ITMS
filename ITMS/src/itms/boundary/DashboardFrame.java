package itms.boundary;

import itms.entity.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Window for one signed-in sample account. Several can be open at once (e.g. Student and
 * Coordinator side by side) and they stay in sync through the DataStore observers.
 */
public class DashboardFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final transient User user;

    public DashboardFrame(User user) {
        super("ITMS - " + user.getRole().getDisplayName() + " - " + user.getName());
        this.user = user;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        // Polymorphic call: each User subclass describes itself.
        header.add(new JLabel("<html><b>" + escape(user.getName()) + "</b> (" + escape(user.getId()) + ")<br>"
                + escape(user.getProfileSummary()) + "</html>"), BorderLayout.CENTER);
        JButton close = new JButton("Close");
        close.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        header.add(close, BorderLayout.EAST);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(header, BorderLayout.NORTH);
        getContentPane().add(DashboardRegistry.createDashboard(user), BorderLayout.CENTER);
        setSize(960, 620);
        setLocationByPlatform(true);
    }

    public User getUser() {
        return user;
    }

    /** Names come from CSV files; escape them before putting them inside HTML labels. */
    static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}

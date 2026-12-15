package itms.boundary;

import itms.data.CsvDataLoader;
import itms.data.DataChangeEvent;
import itms.data.DataChangeListener;
import itms.data.DataLoadException;
import itms.data.DataStore;
import itms.entity.Role;
import itms.entity.User;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.nio.file.Path;

/**
 * Entry screen: pick a role and a sample account, then open its dashboard.
 * Secure authentication is out of scope (brief: "secure authentication is not required").
 * Stays open so several dashboards can be opened side by side for the demo.
 */
public class RoleSelectionFrame extends JFrame implements DataChangeListener {

    private static final long serialVersionUID = 1L;

    private final transient DataStore store;
    private final transient Path dataDirectory;
    private final JComboBox<Role> roleBox = new JComboBox<Role>(Role.values());
    private final DefaultListModel<User> accountModel = new DefaultListModel<User>();
    private final JList<User> accountList = new JList<User>(accountModel);

    public RoleSelectionFrame(DataStore store, Path dataDirectory) {
        super("ITMS - Select Role");
        this.store = store;
        this.dataDirectory = dataDirectory;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        buildUi();
        reloadAccounts();
        store.addListener(this);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                RoleSelectionFrame.this.store.removeListener(RoleSelectionFrame.this);
            }
        });
        pack();
        setSize(Math.max(getWidth(), 460), Math.max(getHeight(), 420));
        setLocationRelativeTo(null);
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.add(new JLabel("<html><b>Industrial Training Management System</b> (simulated prototype)</html>"),
                BorderLayout.NORTH);
        JPanel rolePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        rolePanel.add(new JLabel("Role:  "));
        rolePanel.add(roleBox);
        top.add(rolePanel, BorderLayout.SOUTH);
        root.add(top, BorderLayout.NORTH);

        accountList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        accountList.setVisibleRowCount(8);
        JScrollPane listScroll = new JScrollPane(accountList);
        listScroll.setBorder(BorderFactory.createTitledBorder("Sample account"));
        root.add(listScroll, BorderLayout.CENTER);

        JButton open = new JButton("Open dashboard");
        JButton reload = new JButton("Reload sample data");
        JPanel buttons = new JPanel(new BorderLayout());
        buttons.add(new JLabel("<html><i>Sample accounts only - no passwords.</i></html>"), BorderLayout.WEST);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        right.add(reload);
        right.add(open);
        buttons.add(right, BorderLayout.EAST);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);
        getRootPane().setDefaultButton(open);

        roleBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                reloadAccounts();
            }
        });
        open.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openSelected();
            }
        });
        reload.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                reloadSampleData();
            }
        });
        accountList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    openSelected();
                }
            }
        });
    }

    private void reloadAccounts() {
        Role role = (Role) roleBox.getSelectedItem();
        accountModel.clear();
        for (User user : store.getUsersByRole(role)) {
            accountModel.addElement(user);
        }
        if (!accountModel.isEmpty()) {
            accountList.setSelectedIndex(0);
        }
    }

    private void openSelected() {
        User user = accountList.getSelectedValue();
        if (user == null) {
            JOptionPane.showMessageDialog(this, "Select an account first.", "ITMS", JOptionPane.WARNING_MESSAGE);
            return;
        }
        new DashboardFrame(user).setVisible(true);
    }

    /** Closes all dashboards (they hold objects from the old data) and reloads the CSV files. */
    private void reloadSampleData() {
        if (JOptionPane.showConfirmDialog(this, "Discard all changes, close open dashboards and reload the sample data?",
                "Reload sample data", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        for (Frame frame : Frame.getFrames()) {
            if (frame instanceof DashboardFrame) {
                frame.dispose();
            }
        }
        try {
            new CsvDataLoader(dataDirectory).loadInto(store);
        } catch (DataLoadException e) {
            JOptionPane.showMessageDialog(this, e.getMessage() + "\n\nFix the file and press Reload again.",
                    "Sample data error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void onDataChanged(DataChangeEvent event) {
        if (event.concerns(User.class)) {
            reloadAccounts();
        }
    }
}

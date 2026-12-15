package itms.boundary;

import itms.data.DataChangeEvent;
import itms.data.DataChangeListener;
import itms.data.DataStore;
import itms.entity.RuleViolationException;

import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Base class for every dashboard/tab panel (boundary layer). Extend it instead of JPanel.
 *
 * <p>Observer wiring is automatic: the panel subscribes to the {@link DataStore} when it is shown
 * and unsubscribes when its window closes, and {@link #refresh()} is called on every relevant
 * data change - so a coordinator approval appears immediately in an open student window.</p>
 *
 * <p>Typical subclass:</p>
 * <pre>
 * public class StudentDashboard extends BasePanel {
 *     private final ApplicationController controller = new ApplicationController();
 *     public StudentDashboard(Student student) { ... build components ... }
 *     protected void refresh() { tableModel.setRows(controller.getApplicationsOf(student)); }
 *     private void onApply() { runAction(() -&gt; controller.apply(student, selectedOpportunity())); }
 * }
 * </pre>
 */
public abstract class BasePanel extends JPanel implements DataChangeListener {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = Logger.getLogger(BasePanel.class.getName());

    protected final transient DataStore store;

    protected BasePanel() {
        this(DataStore.getInstance());
    }

    protected BasePanel(DataStore store) {
        this.store = store;
    }

    /** Reload everything this panel displays from controllers/store. Must be safe to call repeatedly. */
    protected abstract void refresh();

    /** Override to ignore unrelated events, e.g. {@code return event.concerns(Application.class);} */
    protected boolean isInterestedIn(DataChangeEvent event) {
        return true;
    }

    @Override
    public void addNotify() {
        super.addNotify();
        store.addListener(this);
        safeRefresh();
    }

    @Override
    public void removeNotify() {
        store.removeListener(this);
        super.removeNotify();
    }

    @Override
    public final void onDataChanged(final DataChangeEvent event) {
        if (!isInterestedIn(event)) {
            return;
        }
        if (SwingUtilities.isEventDispatchThread()) {
            safeRefresh();
        } else {
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    safeRefresh();
                }
            });
        }
    }

    private void safeRefresh() {
        try {
            refresh();
        } catch (UnsupportedOperationException e) {
            // A controller method this panel uses is still a stub - keep the window usable.
            LOG.log(Level.FINE, "Refresh skipped, not implemented: " + e.getMessage());
        }
    }

    /**
     * Runs a controller action and turns a {@link RuleViolationException} into an error dialog.
     *
     * @return true if the action completed, false if it was rejected
     */
    protected boolean runAction(Runnable action) {
        try {
            action.run();
            return true;
        } catch (RuleViolationException e) {
            showError(e.getMessage());
        } catch (UnsupportedOperationException e) {
            showError("Not implemented yet: " + e.getMessage());
        }
        return false;
    }

    protected void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Not allowed", JOptionPane.ERROR_MESSAGE);
    }

    protected void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "ITMS", JOptionPane.INFORMATION_MESSAGE);
    }

    protected boolean confirm(String question) {
        return JOptionPane.showConfirmDialog(this, question, "Please confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}

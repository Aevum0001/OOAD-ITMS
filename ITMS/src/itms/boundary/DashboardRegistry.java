package itms.boundary;

import itms.entity.Role;
import itms.entity.User;

import javax.swing.JComponent;
import javax.swing.JLabel;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Maps each {@link Role} to the factory that builds its dashboard. Modules plug in here
 * (from itms.AppModules) without the integration code depending on their classes.
 *
 * <pre>DashboardRegistry.register(Role.STUDENT, Student.class, StudentDashboard::new);</pre>
 */
public final class DashboardRegistry {

    private static final Logger LOG = Logger.getLogger(DashboardRegistry.class.getName());
    private static final Map<Role, Function<User, JComponent>> FACTORIES =
            new EnumMap<Role, Function<User, JComponent>>(Role.class);

    private DashboardRegistry() {
    }

    /**
     * @param type    the User subclass that this role always has (checked, so the factory gets the right type)
     * @param factory builds the dashboard for one user, e.g. {@code StudentDashboard::new}
     */
    public static <T extends User> void register(final Role role, final Class<T> type,
                                                 final Function<? super T, ? extends JComponent> factory) {
        if (role == null || type == null || factory == null) {
            throw new IllegalArgumentException("role, type and factory are required");
        }
        FACTORIES.put(role, new Function<User, JComponent>() {
            @Override
            public JComponent apply(User user) {
                if (!type.isInstance(user)) {
                    throw new IllegalArgumentException("Dashboard for " + role + " expects " + type.getSimpleName()
                            + " but got " + user.getClass().getSimpleName());
                }
                return factory.apply(type.cast(user));
            }
        });
    }

    public static boolean isRegistered(Role role) {
        return FACTORIES.containsKey(role);
    }

    /** Builds the dashboard for the user's role; a placeholder if none is registered or the module fails. */
    public static JComponent createDashboard(User user) {
        Function<User, JComponent> factory = FACTORIES.get(user.getRole());
        if (factory == null) {
            return new PlaceholderPanel(user);
        }
        try {
            return factory.apply(user);
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Dashboard for " + user.getRole() + " failed to open", e);
            return new JLabel("<html><b>The " + user.getRole() + " dashboard failed to open:</b><br>"
                    + DashboardFrame.escape(String.valueOf(e)) + "</html>");
        }
    }

    /** For tests. */
    public static void clear() {
        FACTORIES.clear();
    }
}

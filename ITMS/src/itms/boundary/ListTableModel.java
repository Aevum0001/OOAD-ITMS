package itms.boundary;

import javax.swing.JTable;
import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

/**
 * Read-only JTable model over a list of entities, with columns defined by getter functions.
 *
 * <pre>
 * ListTableModel&lt;Application&gt; model = new ListTableModel&lt;Application&gt;()
 *         .addColumn("ID", Application::getId)
 *         .addColumn("Opportunity", a -&gt; a.getOpportunity().getDisplayLabel())
 *         .addColumn("Status", Application::getStatus);
 * JTable table = new JTable(model);
 * model.setRows(controller.getApplicationsOf(student));   // in refresh()
 * Application selected = model.getSelected(table);       // null if nothing selected
 * </pre>
 */
public class ListTableModel<T> extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    private final transient List<String> columnNames = new ArrayList<String>();
    private final transient List<Function<? super T, ?>> getters = new ArrayList<Function<? super T, ?>>();
    private transient List<T> rows = Collections.emptyList();

    public ListTableModel<T> addColumn(String name, Function<? super T, ?> getter) {
        if (name == null || getter == null) {
            throw new IllegalArgumentException("Column name and getter are required");
        }
        columnNames.add(name);
        getters.add(getter);
        fireTableStructureChanged();
        return this;
    }

    public void setRows(List<? extends T> newRows) {
        rows = newRows == null ? Collections.<T>emptyList() : new ArrayList<T>(newRows);
        fireTableDataChanged();
    }

    public List<T> getRows() {
        return Collections.unmodifiableList(rows);
    }

    /** Row object at a MODEL index. */
    public T getRow(int modelRow) {
        return rows.get(modelRow);
    }

    /** Selected row object of the table using this model (handles sorted views), or null. */
    public T getSelected(JTable table) {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        return rows.get(table.convertRowIndexToModel(viewRow));
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.size();
    }

    @Override
    public String getColumnName(int column) {
        return columnNames.get(column);
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Object value = getters.get(columnIndex).apply(rows.get(rowIndex));
        return value == null ? "" : value;
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }
}

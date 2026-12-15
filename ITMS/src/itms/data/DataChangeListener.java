package itms.data;

/**
 * Observer interface. Screens implement this (usually by extending boundary.BasePanel) to
 * refresh themselves when another screen or controller changes shared data.
 */
public interface DataChangeListener {

    /** Called on the thread that made the change (the Swing event thread in this application). */
    void onDataChanged(DataChangeEvent event);
}

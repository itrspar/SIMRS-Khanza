package widget;

import javax.swing.JScrollPane;

/** Scroll pane standar Khanza. Scrollbar tipis diatur oleh TemaKhanza. */
public class ScrollPane extends JScrollPane {
    private static final long serialVersionUID = 2L;

    public ScrollPane() {
        super();
        getVerticalScrollBar().setUnitIncrement(20);
        getHorizontalScrollBar().setUnitIncrement(20);
    }
}

package widget;

/**
 * Kotak isian standar Khanza.
 * Tampilan (huruf, sudut, warna fokus) diatur oleh TemaKhanza. Tetap turunan
 * usu.widget.TextBox agar perilaku lama (batas panjang teks, DrafText) tidak berubah.
 */
public class TextBox extends usu.widget.TextBox {
    private static final long serialVersionUID = 2L;

    // penyaring ' dan \ pada ketikan pengguna (butir 1.2 Security Assessment); setText() dikecualikan
    private final fungsi.SqlGuard sqlGuard = new fungsi.SqlGuard();

    public TextBox() {
        super();
        setHorizontalAlignment(LEFT);
        sqlGuard.pasang(this);
    }

    public TextBox(int columns) {
        this();
        setColumns(columns);
    }

    public TextBox(String text) {
        this();
        setText(text);
    }

    public TextBox(String text, int columns) {
        this();
        setText(text);
        setColumns(columns);
    }

    @Override
    public void setDocument(javax.swing.text.Document doc) {
        super.setDocument(doc);
        if (sqlGuard != null) {
            sqlGuard.pasang(this);
        }
    }

    @Override
    public void setText(String t) {
        if (sqlGuard == null) {
            super.setText(t);
            return;
        }
        sqlGuard.lewati(true);
        try {
            super.setText(t);
        } finally {
            sqlGuard.lewati(false);
        }
    }

    /** Teks petunjuk abu-abu saat kotak masih kosong. */
    public void setPlaceholder(String teks) {
        putClientProperty("JTextField.placeholderText", teks);
    }

    /** Tandai kotak dengan garis merah, misalnya saat wajib diisi tapi masih kosong. */
    public void setError(boolean error) {
        putClientProperty("JComponent.outline", error ? "error" : null);
    }
}

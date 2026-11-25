package widget;

/**
 * Kotak kata sandi standar Khanza. Tampilan (sudut, warna fokus) diatur oleh TemaKhanza.
 *
 * @author usu
 */
public class PasswordBox extends usu.widget.glass.PasswordBox {
    public PasswordBox() {
        super();
    }

    /** Teks petunjuk abu-abu saat kotak masih kosong. */
    public void setPlaceholder(String teks) {
        putClientProperty("JTextField.placeholderText", teks);
    }
}

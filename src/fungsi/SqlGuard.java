package fungsi;

import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import javax.swing.text.DocumentFilter;
import javax.swing.text.JTextComponent;

/**
 * Penyaring input untuk widget.TextBox dan widget.TextArea (Security Assessment
 * Faskes butir 1.2). Membuang karakter ' dan \ dari ketikan atau paste pengguna,
 * sama seperti batasInput, sehingga teks tidak dapat menutup literal string SQL
 * yang disusun dengan penggabungan string.
 * Pengisian program lewat setText() (misalnya data dari database) tidak disaring:
 * komponen memanggil {@link #lewati(boolean)} di sekitar setText.
 */
public class SqlGuard extends DocumentFilter {
    private boolean lewati = false;

    public void lewati(boolean nilai) {
        lewati = nilai;
    }

    /** Pasang filter ke dokumen komponen saat ini (dipanggil juga setelah setDocument). */
    public void pasang(JTextComponent c) {
        Document d = c.getDocument();
        if (d instanceof AbstractDocument) {
            ((AbstractDocument) d).setDocumentFilter(this);
        }
    }

    public static String bersihkan(String s) {
        if (s == null || (s.indexOf('\'') < 0 && s.indexOf('\\') < 0)) {
            return s;
        }
        return s.replace("'", "").replace("\\", "");
    }

    @Override
    public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
        super.insertString(fb, offset, lewati ? string : bersihkan(string), attr);
    }

    @Override
    public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
        super.replace(fb, offset, length, lewati ? text : bersihkan(text), attrs);
    }
}

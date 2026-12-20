package kopma.view;

import javax.swing.table.DefaultTableModel;

/** Model tabel yang selnya tidak dapat diedit langsung. */
public class TabelModel extends DefaultTableModel {
    public TabelModel(String... kolom) {
        super(kolom, 0);
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }
}

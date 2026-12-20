package kopma.dao;

import java.sql.SQLException;
import java.util.List;

/** Kontrak umum akses data (F5). Diimplementasikan PelangganDao, ProdukDao, PenjualanDao. */
public interface Dao<T> {
    void simpan(T obj) throws SQLException;
    void ubah(T obj) throws SQLException;
    void hapus(T obj) throws SQLException;
    List<T> cariSemua() throws SQLException;
}

package kopma.view;

/** Aksi tombol yang boleh melempar exception; ditangani terpusat oleh Pesan.jalankan. */
@FunctionalInterface
public interface Aksi {
    void jalankan() throws Exception;
}

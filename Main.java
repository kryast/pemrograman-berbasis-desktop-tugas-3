import java.util.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.nio.charset.StandardCharsets;

public class Main {
    public static void main(String[] args) {
        RestoranApp app = new RestoranApp();
        app.run();
    }
}

/* Abstract MenuItem */
abstract class MenuItem implements Serializable {
    private String nama;
    private double harga;
    private String kategori;

    public MenuItem(String nama, double harga, String kategori) {
        this.nama = nama;
        this.harga = harga;
        this.kategori = kategori;
    }

    public String getNama() { return nama; }
    public double getHarga() { return harga; }
    public String getKategori() { return kategori; }
    public void setHarga(double harga) { this.harga = harga; }

    public abstract void tampilMenu();
    public abstract String toDataString();
}

/* Makanan */
class Makanan extends MenuItem {
    private String jenisMakanan;

    public Makanan(String nama, double harga, String kategori, String jenisMakanan) {
        super(nama, harga, kategori);
        this.jenisMakanan = jenisMakanan;
    }

    public String getJenisMakanan() { return jenisMakanan; }

    @Override
    public void tampilMenu() {
        System.out.printf("%s (Makanan - %s) : Rp%.0f\n", getNama(), jenisMakanan, getHarga());
    }

    @Override
    public String toDataString() {
        return String.format("MAKANAN|%s|%.0f|%s|%s", escape(getNama()), getHarga(), getKategori(), escape(jenisMakanan));
    }
    private String escape(String s) { return s.replace("|", "/"); }
}

/* Minuman */
class Minuman extends MenuItem {
    private String jenisMinuman;

    public Minuman(String nama, double harga, String kategori, String jenisMinuman) {
        super(nama, harga, kategori);
        this.jenisMinuman = jenisMinuman;
    }

    public String getJenisMinuman() { return jenisMinuman; }

    @Override
    public void tampilMenu() {
        System.out.printf("%s (Minuman - %s) : Rp%.0f\n", getNama(), jenisMinuman, getHarga());
    }

    @Override
    public String toDataString() {
        return String.format("MINUMAN|%s|%.0f|%s|%s", escape(getNama()), getHarga(), getKategori(), escape(jenisMinuman));
    }
    private String escape(String s) { return s.replace("|", "/"); }
}

/* Diskon */
class Diskon extends MenuItem {
    private double diskonPercent;

    public Diskon(String nama, double harga, String kategori, double diskonPercent) {
        super(nama, harga, kategori);
        this.diskonPercent = diskonPercent;
    }

    public double getDiskonPercent() { return diskonPercent; }

    @Override
    public void tampilMenu() {
        System.out.printf("%s (Diskon %.2f%%)\n", getNama(), diskonPercent);
    }

    @Override
    public String toDataString() {
        return String.format("DISKON|%s|%.0f|%s|%.2f", escape(getNama()), getHarga(), getKategori(), diskonPercent);
    }
    private String escape(String s) { return s.replace("|", "/"); }
}

/* Menu manager */
class Menu {
    private ArrayList<MenuItem> items = new ArrayList<>();
    private final String menuFile = "menu.txt";

    public Menu() {}

    public void addItem(MenuItem mi) { items.add(mi); }
    public void removeItem(int index) { items.remove(index); }
    public MenuItem getItem(int index) { return items.get(index); }
    public int size() { return items.size(); }
    public ArrayList<MenuItem> getAll() { return items; }

    public int findIndexByName(String nama) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getNama().equalsIgnoreCase(nama)) return i;
        }
        return -1;
    }

    public void displayMenuGrouped() {
        System.out.println("\n====== DAFTAR MENU RESTORAN ======");
        System.out.println(" (Pilih dengan nomor atau nama)\n");
        System.out.println(">>> Semua Item (nomor global):");
        for (int i = 0; i < items.size(); i++) {
            System.out.print((i+1) + ". ");
            items.get(i).tampilMenu();
        }
        System.out.println("\n>>> (Kelompok per kategori)");
        System.out.println("Makanan:");
        for (int i=0;i<items.size();i++){
            if (items.get(i) instanceof Makanan) {
                System.out.print((i+1)+". ");
                items.get(i).tampilMenu();
            }
        }
        System.out.println("Minuman:");
        for (int i=0;i<items.size();i++){
            if (items.get(i) instanceof Minuman) {
                System.out.print((i+1)+". ");
                items.get(i).tampilMenu();
            }
        }
        
    }

    public void saveToFile() throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(menuFile), StandardCharsets.UTF_8))) {
            for (MenuItem it : items) {
                bw.write(it.toDataString());
                bw.newLine();
            }
        }
    }

    public void loadFromFile() throws IOException {
        File f = new File(menuFile);
        if (!f.exists()) return;
        ArrayList<MenuItem> loaded = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|", 5); 
                if (parts.length < 5) continue;
                String type = parts[0];
                String nama = unescape(parts[1]);
                double harga = 0.0;
                try { harga = Double.parseDouble(parts[2]); } catch (NumberFormatException e) { harga = 0.0; }
                String kategori = parts[3];
                String extra = unescape(parts[4]);
                switch (type) {
                    case "MAKANAN":
                        loaded.add(new Makanan(nama, harga, kategori, extra));
                        break;
                    case "MINUMAN":
                        loaded.add(new Minuman(nama, harga, kategori, extra));
                        break;
                    case "DISKON":
                        double perc = 0.0;
                        try { perc = Double.parseDouble(parts[4]); } catch (Exception ex) { perc = 0.0; }
                        loaded.add(new Diskon(nama, harga, kategori, perc));
                        break;
                    default:
                        
                }
            }
        }
        this.items = loaded;
    }

    private String unescape(String s) { return s.replace("/", "|"); }
}

/* OrderLine & Pesanan */
class OrderLine {
    private MenuItem item;
    private int qty;
    public OrderLine(MenuItem item, int qty) { this.item = item; this.qty = qty; }
    public MenuItem getItem() { return item; }
    public int getQty() { return qty; }
    public void addQty(int q) { this.qty += q; }
    public double lineTotal() { return item.getHarga() * qty; }
}

class Pesanan {
    private ArrayList<OrderLine> lines = new ArrayList<>();
    private final double TAX_PERCENT = 10.0;
    private final double SERVICE_FEE = 20000.0;

    public void add(MenuItem item, int qty) {
        if (item instanceof Diskon) {
            System.out.println(" Promo diterapkan otomatis.");
            return;
        }
        for (OrderLine ol : new ArrayList<>(lines)) {
            if (ol.getItem().getNama().equalsIgnoreCase(item.getNama())) {
                ol.addQty(qty);
                return;
            }
        }
        lines.add(new OrderLine(item, qty));
    }

    public ArrayList<OrderLine> getLines() { return lines; }
    public boolean isEmpty() { return lines.isEmpty(); }

    public double subtotal() {
        double s = 0.0;
        for (OrderLine ol : lines) s += ol.lineTotal();
        return s;
    }

    public double computeDiscountB1G1() {
        double sub = subtotal();
        if (sub <= 50000.0) return 0.0;
        double discount = 0.0;
        for (OrderLine ol : lines) {
            if (ol.getItem() instanceof Minuman) {
                int qty = ol.getQty();
                int freeUnits = qty / 2; // setiap 2 -> 1 free
                discount += freeUnits * ol.getItem().getHarga();
            }
        }
        return discount;
    }

    public double computeDiscountPercent10() {
        double sub = subtotal();
        if (sub <= 100000.0) return 0.0;
        return sub * 0.10;
    }

    public double totalDiscountAmount() {
        double d1 = computeDiscountB1G1();
        double d2 = computeDiscountPercent10();
        return d1 + d2;
    }

    public double taxAmount() {
        double afterDiscount = subtotal() - totalDiscountAmount();
        if (afterDiscount < 0) afterDiscount = 0;
        return afterDiscount * (TAX_PERCENT / 100.0);
    }

    public double serviceFee() { return SERVICE_FEE; }

    public double total() {
        double afterDiscount = subtotal() - totalDiscountAmount();
        if (afterDiscount < 0) afterDiscount = 0;
        double tax = afterDiscount * (TAX_PERCENT / 100.0);
        return afterDiscount + tax + SERVICE_FEE;
    }

    public String generateReceiptText() {
        StringBuilder sb = new StringBuilder();
        sb.append("===== STRUK PESANAN =====\n");
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        sb.append("Tanggal: ").append(sdf.format(new Date())).append("\n\n");
        sb.append(String.format("%-25s %5s %12s\n", "Item", "Qty", "Total"));
        sb.append("----------------------------------------\n");
        for (OrderLine ol : lines) {
            sb.append(String.format("%-25s %3d %12.0f\n", ol.getItem().getNama(), ol.getQty(), ol.lineTotal()));
        }
        sb.append("\n");
        sb.append(String.format("Subtotal: Rp%.0f\n", subtotal()));
        double b1g1 = computeDiscountB1G1();
        if (b1g1 > 0) sb.append(String.format("Diskon B1G1 Minuman: -Rp%.0f\n", b1g1));
        double p10 = computeDiscountPercent10();
        if (p10 > 0) sb.append(String.format("Diskon 10%%: -Rp%.0f\n", p10));
        sb.append(String.format("Pajak (10%%): Rp%.0f\n", taxAmount()));
        sb.append(String.format("Service: Rp%.0f\n", serviceFee()));
        sb.append("----------------------------------------\n");
        sb.append(String.format("TOTAL BAYAR: Rp%.0f\n", total()));
        sb.append("=========================\n");
        return sb.toString();
    }

    public void saveReceiptToFile() throws IOException {
        String receiptText = generateReceiptText();
        String filename = "struk_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".txt";
        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(filename), StandardCharsets.UTF_8))) {
            bw.write(receiptText);
        }
    }
}

class RestoranApp {
    private Scanner sc = new Scanner(System.in);
    private Menu menu = new Menu();

    public RestoranApp() {
        try {
            menu.loadFromFile();
            if (menu.size() == 0) seedDefaultMenu();
        } catch (Exception e) {
            seedDefaultMenu();
        }
    }

    private void seedDefaultMenu() {
        menu.addItem(new Makanan("Nasi Goreng", 15000, "Makanan", "Goreng"));
        menu.addItem(new Makanan("Mie Ayam", 12000, "Makanan", "Kuah"));
        menu.addItem(new Makanan("Ayam Bakar", 20000, "Makanan", "Bakar"));
        menu.addItem(new Makanan("Bakso", 18000, "Makanan", "Kuah"));
        menu.addItem(new Minuman("Es Teh", 5000, "Minuman", "Dingin"));
        menu.addItem(new Minuman("Es Jeruk", 7000, "Minuman", "Dingin"));
        menu.addItem(new Minuman("Es Susu", 8000, "Minuman", "Dingin"));
        menu.addItem(new Minuman("Jus Alpukat", 12000, "Minuman", "Dingin"));
        // promo info (keberadaan item ini hanya sebagai informasi di menu)
        menu.addItem(new Diskon("Promo: Diskon 10% jika subtotal > 100000", 0, "Diskon", 10.0));
        menu.addItem(new Diskon("Promo: Beli 1 Gratis 1 Minuman jika subtotal > 50000", 0, "Diskon", 0.0));
    }

    public void run() {
        while (true) {
            System.out.println("\n===== SISTEM RESTORAN =====");
            System.out.println("1. Tambah item menu");
            System.out.println("2. Tampilkan menu");
            System.out.println("3. Buat pesanan");
            System.out.println("4. Simpan menu ke file");
            System.out.println("5. Muat menu dari file");
            System.out.println("6. Keluar");
            System.out.print("Pilih: ");
            String pilih = sc.nextLine().trim();
            try {
                switch (pilih) {
                    case "1": menuAddFlow(); break;
                    case "2": menu.displayMenuGrouped(); break;
                    case "3": orderFlow(); break;
                    case "4":
                        menu.saveToFile(); System.out.println("Menu disimpan ke file menu.txt"); break;
                    case "5":
                        menu.loadFromFile(); System.out.println("Menu dimuat dari file (menu.txt)"); break;
                    case "6":
                        System.out.println("Keluar, sampai jumpa!"); return;
                    default: System.out.println("Pilihan tidak valid!");
                }
            } catch (Exception e) {
                System.out.println("Terjadi error: " + e.getMessage());
            }
        }
    }

    private void menuAddFlow() {
        System.out.println("\nTambah Item Menu");
        System.out.println("1. Makanan");
        System.out.println("2. Minuman");
        System.out.println("3. Diskon/Promosi (informasi)");
        System.out.print("Pilih jenis: ");
        String t = sc.nextLine().trim();
        System.out.print("Nama: "); String nama = sc.nextLine().trim();
        System.out.print("Harga (angka, 0 jika bukan produk): "); double harga = readDouble();
        String kategori = "Umum"; String jenis = "";
        switch (t) {
            case "1":
                kategori = "Makanan";
                System.out.print("Jenis makanan (mis: Goreng, Kuah): ");
                jenis = sc.nextLine().trim();
                menu.addItem(new Makanan(nama, harga, kategori, jenis));
                System.out.println("Makanan ditambahkan.");
                break;
            case "2":
                kategori = "Minuman";
                System.out.print("Jenis minuman (mis: Dingin, Hangat): ");
                jenis = sc.nextLine().trim();
                menu.addItem(new Minuman(nama, harga, kategori, jenis));
                System.out.println("Minuman ditambahkan.");
                break;
            case "3":
                System.out.print("Persentase diskon (numeric, 0 jika sekadar info): ");
                double p = readDouble();
                menu.addItem(new Diskon(nama, harga, "Diskon", p));
                System.out.println("Diskon/promosi ditambahkan.");
                break;
            default:
                System.out.println("Pilihan jenis tidak valid.");
        }
    }

    private void orderFlow() {
        Pesanan pesanan = new Pesanan();
        while (true) {
            menu.displayMenuGrouped();
            System.out.println("Ketik 'selesai' jika selesai memesan.");
            System.out.print("Masukkan nomor atau nama menu yang ingin dipesan: ");
            String input = sc.nextLine().trim();
            if (input.equalsIgnoreCase("selesai")) break;
            int idx = -1;
            try {
                int num = Integer.parseInt(input);
                if (num >= 1 && num <= menu.size()) idx = num - 1;
                else { System.out.println("Nomor tidak valid."); continue; }
            } catch (NumberFormatException e) {
                idx = menu.findIndexByName(input);
                if (idx == -1) { System.out.println("Menu tidak ditemukan. Coba lagi."); continue; }
            }
            MenuItem mi = menu.getItem(idx);
            if (mi instanceof Diskon) {
                System.out.println("Item ini adalah promosi/informasi, tidak perlu dipesan. Promo akan diberlakukan otomatis jika syarat terpenuhi.");
                continue;
            }
            System.out.print("Jumlah: "); int qty = readInt();
            pesanan.add(mi, qty);
            System.out.println("Ditambahkan: " + mi.getNama() + " x" + qty);
        }

        if (pesanan.isEmpty()) { System.out.println("Tidak ada pesanan."); return; }

        System.out.println("\n" + pesanan.generateReceiptText());
        try { pesanan.saveReceiptToFile(); System.out.println("Struk tersimpan ke file."); }
        catch (IOException e) { System.out.println("Gagal menyimpan struk: " + e.getMessage()); }
    }

    private int readInt() {
        while (true) {
            String s = sc.nextLine().trim();
            try { return Integer.parseInt(s); }
            catch (NumberFormatException e) { System.out.print("Input bukan angka. Masukkan angka: "); }
        }
    }

    private double readDouble() {
        while (true) {
            String s = sc.nextLine().trim();
            try { return Double.parseDouble(s); }
            catch (NumberFormatException e) { System.out.print("Input bukan angka. Masukkan angka: "); }
        }
    }
}

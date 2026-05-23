import java.util.*;

// class untuk nyimpan data satu shipment
class Shipment {
    private int id;
    private String currentStatus;
    private ArrayList<String> history;
    public Shipment(int id) {
        this.id = id;
        this.currentStatus = "CREATED";
        this.history = new ArrayList<>();
        this.history.add("CREATED");}
    public int getId() {
        return id;
    }
    public String getCurrentStatus() {
        return currentStatus;
    }
    public void updateStatus(String newStatus) {
        currentStatus = newStatus;
        history.add(newStatus);
    }
    public void rollbackTo(String previousStatus, String rollbackNote) {
        currentStatus = previousStatus;
        history.add(rollbackNote);
    }

    public void showInfo() {
        System.out.println("ID Shipment    : " + id);
        System.out.println("Status Saat Ini: " + currentStatus);
        System.out.println("History        : " + history);
        System.out.println();
    }
}

// ini class untuk nyimpan perubahan status terakhir
class StatusChange {
    int shipmentId;
    String previousStatus;
    String newStatus;
    public StatusChange(int shipmentId, String previousStatus, String newStatus) {
        this.shipmentId = shipmentId;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;}}

// Class utama untuk sistem tracking
class TrackingSystem {
    private Queue<Shipment> shipmentQueue;
    private Stack<StatusChange> rollbackStack;
    private HashMap<Integer, Shipment> shipmentMap;

    public TrackingSystem() {
        shipmentQueue = new LinkedList<>();
        rollbackStack = new Stack<>();
        shipmentMap = new HashMap<>();
    }

    // method tambahan untuk memasukkan shipment yg baru ke sistem
    public void addShipment(int id) {
        if (shipmentMap.containsKey(id)) {
            System.out.println("Shipment dengan ID " + id + " sudah ada.");
            return;
        }

        Shipment shipment = new Shipment(id);
        shipmentQueue.add(shipment);
        shipmentMap.put(id, shipment);

        System.out.println("Shipment " + id + " berhasil ditambahkan.");
    }

    // nge update status shipment berdasarkan ID
    public void updateStatus(int id, String status) {
        Shipment shipment = shipmentMap.get(id);

        if (shipment == null) {
            System.out.println("Shipment dengan ID " + id + " tidak ditemukan.");
            return;}

        String previousStatus = shipment.getCurrentStatus();
        rollbackStack.push(new StatusChange(id, previousStatus, status));
        shipment.updateStatus(status);
        System.out.println("Status shipment " + id + " berubah dari " + previousStatus + " menjadi " + status + ".");
}

    // rollback perubahan status yg terakhir
    public void rollbackStatus() {
        if (rollbackStack.isEmpty()) {
            System.out.println("Tidak ada status yang bisa di-rollback.");
            return; }
        StatusChange lastChange = rollbackStack.pop();
        Shipment shipment = shipmentMap.get(lastChange.shipmentId);
        if (shipment == null) {
            System.out.println("Shipment untuk rollback tidak ditemukan.");
            return;
        }
        String note = "ROLLBACK: " + lastChange.newStatus + " ke " + lastChange.previousStatus;
        shipment.rollbackTo(lastChange.previousStatus, note);
        System.out.println("Rollback berhasil untuk shipment " + lastChange.shipmentId + ".");
        System.out.println("Status kembali menjadi " + lastChange.previousStatus + ".");
    }


    // memproses shipment berdasarkan urutan kedatangan
    public void processShipment() {
        if (shipmentQueue.isEmpty()) {
            System.out.println("Tidak ada shipment dalam antrean.");
            return;
        }
        Shipment shipment = shipmentQueue.poll();
        System.out.println("Memproses shipment dari antrean: " + shipment.getId());
    }

    // mencari shipment berdasarkan ID, ini pakai HashMap biar cepat
    public Shipment searchShipment(int id) {
        Shipment shipment = shipmentMap.get(id);
        if (shipment == null) {
            System.out.println("Shipment dengan ID " + id + " tidak ditemukan.");
        } else {
            System.out.println("Shipment ditemukan:");
            shipment.showInfo();
        }
        return shipment;
    }

    // menampilkan semua shipment yang ada di sistem
    public void showAllShipments() {
        if (shipmentMap.isEmpty()) {
            System.out.println("Belum ada shipment di sistem.");
            return; }

        System.out.println("Daftar semua shipment:");
        for (Shipment shipment : shipmentMap.values()) {
            shipment.showInfo(); }}}

//Main program
public class ShipmentTrackingSystem {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        TrackingSystem system = new TrackingSystem();

        int pilihan;
        do {
            System.out.println(" Shipment Tracking System");
            System.out.println("1. Tambah shipment");
            System.out.println("2. Proses shipment");
            System.out.println("3. Update status shipment");
            System.out.println("4. Rollback status terakhir");
            System.out.println("5. Cari shipment");
            System.out.println("6. Tampilkan semua shipment");
            System.out.println("0. Keluar");
            System.out.print("Pilih menu: ");
            pilihan = inputInt(input);

            System.out.println();
            switch (pilihan) {
                case 1:
                    System.out.print("Masukkan ID shipment: ");
                    int idBaru = inputInt(input);
                    system.addShipment(idBaru);
                    break;

                case 2:
                    system.processShipment();
                    break;

                case 3:
                    System.out.print("Masukkan ID shipment: ");
                    int idUpdate = inputInt(input);
                    System.out.print("Masukkan status baru: ");
                    String status = input.nextLine();
                    system.updateStatus(idUpdate, status);
                    break;

                case 4:
                    system.rollbackStatus();
                    break;

                case 5:
                    System.out.print("Masukkan ID shipment: ");
                    int idCari = inputInt(input);
                    system.searchShipment(idCari);
                    break;
                case 6:
                    system.showAllShipments();
                    break;

                case 0:
                    System.out.println("Program selesai.");
                    break;
                default:
                    System.out.println("Pilihan tidak valid.");
            }

            System.out.println();
        } while (pilihan != 0);
        input.close();
    }
    ///ini gunannya supaya input angka lebih aman dan tidak langsung error
    private static int inputInt(Scanner input) {
        while (true)
         {
            try {
                int angka = Integer.parseInt(input.nextLine());
                return angka;
            } catch (NumberFormatException e) {
                System.out.print("Input harus berupa angka. Coba lagi: "); }
        } }
}
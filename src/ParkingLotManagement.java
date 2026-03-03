
public class ParkingLotManagement {

    enum SpotStatus { EMPTY, OCCUPIED, DELETED }

    static class ParkingSpot {
        String licensePlate;
        long entryTime;
        SpotStatus status;

        ParkingSpot() {
            this.status = SpotStatus.EMPTY;
        }
    }

    private ParkingSpot[] table;
    private int capacity;
    private int occupiedCount = 0;
    private long totalProbes = 0;
    private int totalOperations = 0;

    public ParkingLotManagement(int capacity) {
        this.capacity = capacity;
        table = new ParkingSpot[capacity];

        for (int i = 0; i < capacity; i++) {
            table[i] = new ParkingSpot();
        }
    }

    // Custom hash function
    private int hash(String licensePlate) {
        return Math.abs(licensePlate.hashCode()) % capacity;
    }

    // Park vehicle using linear probing
    public void parkVehicle(String licensePlate) {

        int index = hash(licensePlate);
        int probes = 0;

        while (table[index].status == SpotStatus.OCCUPIED) {
            index = (index + 1) % capacity;
            probes++;

            if (probes >= capacity) {
                System.out.println("Parking Full!");
                return;
            }
        }

        table[index].licensePlate = licensePlate;
        table[index].entryTime = System.currentTimeMillis();
        table[index].status = SpotStatus.OCCUPIED;

        occupiedCount++;
        totalProbes += probes;
        totalOperations++;

        System.out.println("Vehicle " + licensePlate +
                " parked at spot #" + index +
                " (" + probes + " probes)");
    }

    // Exit vehicle
    public void exitVehicle(String licensePlate) {

        int index = hash(licensePlate);
        int probes = 0;

        while (table[index].status != SpotStatus.EMPTY) {

            if (table[index].status == SpotStatus.OCCUPIED &&
                table[index].licensePlate.equals(licensePlate)) {

                long exitTime = System.currentTimeMillis();
                long durationMillis = exitTime - table[index].entryTime;

                double hours = durationMillis / (1000.0 * 60 * 60);
                double fee = Math.ceil(hours) * 50; // ₹50 per hour

                table[index].status = SpotStatus.DELETED;
                occupiedCount--;

                System.out.println("Vehicle " + licensePlate +
                        " exited from spot #" + index);
                System.out.printf("Duration: %.2f hours, Fee: ₹%.2f\n",
                        hours, fee);
                return;
            }

            index = (index + 1) % capacity;
            probes++;

            if (probes >= capacity) break;
        }

        System.out.println("Vehicle not found.");
    }

    // Find nearest available spot from entrance (index 0)
    public void findNearestAvailableSpot() {

        for (int i = 0; i < capacity; i++) {
            if (table[i].status != SpotStatus.OCCUPIED) {
                System.out.println("Nearest available spot: #" + i);
                return;
            }
        }

        System.out.println("Parking lot full.");
    }

    // Statistics
    public void getStatistics() {

        double occupancy = (occupiedCount * 100.0) / capacity;
        double avgProbes = totalOperations == 0 ? 0 :
                (double) totalProbes / totalOperations;

        System.out.println("\n--- Parking Statistics ---");
        System.out.printf("Occupancy: %.2f%%\n", occupancy);
        System.out.printf("Average Probes: %.2f\n", avgProbes);
        System.out.println("Load Factor: " + (double) occupiedCount / capacity);
    }

    // MAIN METHOD
    public static void main(String[] args) throws InterruptedException {

        ParkingLotManagement parkingLot = new ParkingLotManagement(500);

        parkingLot.parkVehicle("ABC-1234");
        parkingLot.parkVehicle("ABC-1235");
        parkingLot.parkVehicle("XYZ-9999");

        Thread.sleep(2000); // simulate parking time

        parkingLot.exitVehicle("ABC-1234");

        parkingLot.findNearestAvailableSpot();
        parkingLot.getStatistics();
    }
}
import java.util.*;
import java.time.*;

enum VehicleType {
    CAR, BIKE, TRUCK
}

abstract class Vehicle {
    String vehicleNumber;
    VehicleType vehicleType;
    public Vehicle(String vehicleNumber, VehicleType vehicleType) {
        this.vehicleNumber = vehicleNumber;
        this.vehicleType = vehicleType;
    }
}

class Car extends Vehicle {
    public Car(String vehicleNumber) {
        super(vehicleNumber, VehicleType.CAR);
    }
}

class Bike extends Vehicle {
    public Bike(String vehicleNumber) {
        super(vehicleNumber, VehicleType.BIKE);
    }
}

class Truck extends Vehicle {
    public Truck(String vehicleNumber) {
        super(vehicleNumber, VehicleType.TRUCK);
    }
}

class ParkingSlot {
    String slotId;
    VehicleType vehicleType;
    boolean isOccupied;
    Vehicle currentVehicle;

    public ParkingSlot(String slotId, VehicleType vehicleType) {
        this.slotId = slotId;
        this.vehicleType = vehicleType;
        this.isOccupied = false;
        this.currentVehicle = null;
    }
}

class ParkingFloor {
    int floorNumber;
    List<ParkingSlot> slots;

    public ParkingFloor(int floorNumber, List<ParkingSlot> slots) {
        this.floorNumber = floorNumber;
        this.slots = slots;
    }

    public ParkingSlot findAvailableSlot(VehicleType type) {
        for (ParkingSlot slot : slots) {
            if (!slot.isOccupied && slot.vehicleType == type) {
                return slot;
            }
        }
        return null;
    }
}

class Ticket {
    String ticketId;
    Vehicle vehicle;
    ParkingSlot slot;
    LocalDateTime entryTime;
    LocalDateTime exitTime;

    public Ticket(String ticketId, Vehicle vehicle, ParkingSlot slot, LocalDateTime entryTime) {
        this.ticketId = ticketId;
        this.vehicle = vehicle;
        this.slot = slot;
        this.entryTime = entryTime;
        this.exitTime = null;
    }
}

class ParkingLot {
    List<ParkingFloor> floors;
    Map<String, Ticket> activeTickets;
    int ticketCounter = 1;

    public ParkingLot(List<ParkingFloor> floors) {
        this.floors = floors;
        this.activeTickets = new HashMap<>();
    }

    public Ticket parkVehicle(Vehicle vehicle) {
        for (ParkingFloor floor : floors) {
            ParkingSlot slot = floor.findAvailableSlot(vehicle.vehicleType);
            if (slot != null) {
                slot.isOccupied = true;
                slot.currentVehicle = vehicle;
                String ticketId = "TICKET-" + (ticketCounter++);
                Ticket ticket = new Ticket(ticketId, vehicle, slot, LocalDateTime.now());
                activeTickets.put(ticketId, ticket);
                System.out.println("Ticket issued: " + ticketId + ", Floor: " + floor.floorNumber + ", Slot: " + slot.slotId);
                return ticket;
            }
        }
        System.out.println("No available slot for vehicle type: " + vehicle.vehicleType);
        return null;
    }

    public double exitVehicle(String ticketId) {
        Ticket ticket = activeTickets.get(ticketId);
        if (ticket == null) {
            System.out.println("Invalid ticket ID.");
            return 0.0;
        }
        ticket.exitTime = LocalDateTime.now();
        ticket.slot.isOccupied = false;
        ticket.slot.currentVehicle = null;
        activeTickets.remove(ticketId);
        long minutes = Duration.between(ticket.entryTime, ticket.exitTime).toMinutes();
        double fee = calculateFee(ticket.vehicle.vehicleType, minutes);
        System.out.println("Vehicle exited. Fee: $" + fee);
        return fee;
    }

    private double calculateFee(VehicleType type, long minutes) {
        // Simple fee logic: $10/hr for car, $5/hr for bike, $15/hr for truck
        double rate = 0;
        switch (type) {
            case CAR: rate = 10; break;
            case BIKE: rate = 5; break;
            case TRUCK: rate = 15; break;
        }
        return rate * Math.ceil(minutes / 60.0);
    }

    public void displayStatus() {
        System.out.println("------------ParkingLot.displayStatus()------------");
        for (ParkingFloor floor : floors) {
            System.out.print("Floor " + floor.floorNumber + ": ");
            for (ParkingSlot slot : floor.slots) {
                String typeChar = slot.vehicleType.toString().substring(0, 1);
                String occ = slot.isOccupied ? "O" : "E";
                System.out.print("[" + typeChar + ":" + occ + "]");
            }
            System.out.println();
        }
        System.out.println();
    }
}

public class ParkingLotSystem {
    public static void main(String[] args) throws InterruptedException {
        // Setup: 2 floors, each with 1 car, 1 bike, 1 truck slot
        List<ParkingFloor> floors = new ArrayList<>();
        for (int i = 1; i <= 2; i++) {
            List<ParkingSlot> slots = new ArrayList<>();
            slots.add(new ParkingSlot("C" + i, VehicleType.CAR));
            slots.add(new ParkingSlot("B" + i, VehicleType.BIKE));
            slots.add(new ParkingSlot("T" + i, VehicleType.TRUCK));
            floors.add(new ParkingFloor(i, slots));
        }
        ParkingLot lot = new ParkingLot(floors);

        // Dummy calls to simulate usage
        lot.displayStatus();
        Vehicle car1 = new Car("KA-01-HH-1234");
        Ticket t1 = lot.parkVehicle(car1);
        Vehicle bike1 = new Bike("KA-01-HH-9999");
        Ticket t2 = lot.parkVehicle(bike1);
        Vehicle truck1 = new Truck("KA-01-HH-7777");
        Ticket t3 = lot.parkVehicle(truck1);
        lot.displayStatus();

        // Try to park another car (should go to next floor)
        Vehicle car2 = new Car("KA-01-HH-4321");
        Ticket t4 = lot.parkVehicle(car2);
        lot.displayStatus();

        // Exit a vehicle
        Thread.sleep(2000); // Simulate time passing
        lot.exitVehicle(t1.ticketId);
        lot.displayStatus();
    }
} 
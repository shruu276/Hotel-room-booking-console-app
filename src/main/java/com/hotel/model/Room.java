package com.hotel.model;

/**
 * Represents a hotel room entity.
 */
public class Room {
    private final int roomNumber;
    private final RoomType type;
    private RoomStatus status;

    public Room(int roomNumber, RoomType type) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.status = RoomStatus.VACANT; // Default status
    }

    public Room(int roomNumber, RoomType type, RoomStatus status) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.status = status;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public RoomType getType() {
        return type;
    }

    public RoomStatus getStatus() {
        return status;
    }

    public void setStatus(RoomStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Room{" +
                "roomNumber=" + roomNumber +
                ", type=" + type +
                ", status=" + status +
                '}';
    }
}

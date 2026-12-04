package com.example.tutormatch.classroom;

public interface RoomCount {
    Long getRoomId();
    long getTotal();

    static java.util.Map<Long, Long> byRoom(java.util.List<RoomCount> rows) {
        return rows.stream().collect(java.util.stream.Collectors.toMap(RoomCount::getRoomId, RoomCount::getTotal));
    }
}

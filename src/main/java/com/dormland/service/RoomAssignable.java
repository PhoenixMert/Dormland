// src/main/java/com/dormland/service/RoomAssignable.java
package com.dormland.service;

import com.dormland.model.Student;
import com.dormland.model.Room;

public interface RoomAssignable {

    boolean assignRoom(Student student, Room room);

    Room[] getAvailableRooms(com.dormland.model.Preferences prefs);
}

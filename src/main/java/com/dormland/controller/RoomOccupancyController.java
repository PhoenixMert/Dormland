package com.dormland.controller;

import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;
import com.dormland.model.Room;
import java.util.List;
import java.util.stream.Collectors;

public class RoomOccupancyController {
    @FXML
    private ListView<String> roomList;
    @FXML
    private HBox filterGroup;

    private List<Room> allRooms;

    public void initialize() {
        // Example: listen to filter changes
        for (javafx.scene.Node node : filterGroup.getChildren()) {
            if (node instanceof ToggleButton) {
                ((ToggleButton) node).setOnAction(e -> applyFilter(((ToggleButton) node).getText()));
            }
        }
    }

    public void setRooms(List<Room> rooms) {
        this.allRooms = rooms;
        updateRoomList(rooms);
    }

    private void applyFilter(String filter) {
        List<Room> filtered;
        switch (filter) {
            case "Occupied":
                filtered = allRooms.stream().filter(r -> !r.isAvailable()).collect(Collectors.toList());
                break;
            case "Vacant":
                filtered = allRooms.stream().filter(Room::isAvailable).collect(Collectors.toList());
                break;
            case "Unassigned":
                filtered = allRooms.stream().filter(r -> r.getType() == null || r.getType().isEmpty())
                        .collect(Collectors.toList());
                break;
            default:
                filtered = allRooms;
        }
        updateRoomList(filtered);
    }

    private void updateRoomList(List<Room> rooms) {
        roomList.getItems().clear();
        for (Room room : rooms) {
            String display = room.getRoomID() + " | Floor: " + room.getFloor() + " | Occupants: "
                    + room.getOccupants().size();
            roomList.getItems().add(display);
        }
    }
}
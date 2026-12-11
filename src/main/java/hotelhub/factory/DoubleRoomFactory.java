package hotelhub.factory;

import hotelhub.model.DoubleRoom;
import hotelhub.model.Room;
import hotelhub.model.RoomStatus;

public class DoubleRoomFactory implements RoomFactory {

    @Override
    public String typeKey() {
        return "DOUBLE";
    }

    @Override
    public Room create(String number, RoomStatus status) {
        return new DoubleRoom(number, status);
    }
}

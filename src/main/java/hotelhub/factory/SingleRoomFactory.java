package hotelhub.factory;

import hotelhub.model.Room;
import hotelhub.model.RoomStatus;
import hotelhub.model.SingleRoom;

public class SingleRoomFactory implements RoomFactory {

    @Override
    public String typeKey() {
        return "SINGLE";
    }

    @Override
    public Room create(String number, RoomStatus status) {
        return new SingleRoom(number, status);
    }
}

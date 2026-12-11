package hotelhub.factory;

import hotelhub.model.Room;
import hotelhub.model.RoomStatus;
import hotelhub.model.SuiteRoom;

public class SuiteRoomFactory implements RoomFactory {

    @Override
    public String typeKey() {
        return "SUITE";
    }

    @Override
    public Room create(String number, RoomStatus status) {
        return new SuiteRoom(number, status);
    }
}

package hotelhub.factory;

import hotelhub.model.Room;
import hotelhub.model.RoomStatus;

/** «Creator» of the Factory Method: one implementation per room type. */
public interface RoomFactory {

    /** The TYPE key used in rooms.txt, e.g. "SINGLE". */
    String typeKey();

    Room create(String number, RoomStatus status);
}

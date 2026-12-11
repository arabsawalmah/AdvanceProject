package hotelhub.factory;

import java.util.HashMap;
import java.util.Map;

/** Maps a TYPE key to its factory. New room types are registered in Main; the loader never changes. */
public class RoomFactoryRegistry {

    private final Map<String, RoomFactory> factories = new HashMap<>();

    public void register(RoomFactory f) {
        factories.put(f.typeKey().toUpperCase(), f);
    }

    public RoomFactory get(String typeKey) {
        RoomFactory f = factories.get(typeKey.toUpperCase());
        if (f == null) {
            throw new IllegalArgumentException("Unknown room type '" + typeKey
                    + "'. Known types: " + factories.keySet());
        }
        return f;
    }
}

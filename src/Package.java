public class Package {
    private final String id;
    private final String origin;
    private final String destination;
    private final Priority priority;
    private final long timestamp;

    public Package(String id, String origin, String destination, Priority priority) {
        this(id, origin, destination, priority, System.nanoTime());
    }

    public Package(String id, String origin, String destination, Priority priority, long timestamp) {
        this.id = id;
        this.origin = origin;
        this.destination = destination;
        this.priority = priority;
        this.timestamp = timestamp;
    }

    public String getId() {
        return id;
    }

    public String getOrigin() {
        return origin;
    }

    public String getDestination() {
        return destination;
    }

    public Priority getPriority() {
        return priority;
    }

    public long getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return id + " [" + priority + "] " + origin + " -> " + destination;
    }
}
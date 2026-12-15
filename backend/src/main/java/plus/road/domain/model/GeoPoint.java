package plus.road.domain.model;

public record GeoPoint(double latitude, double longitude) {
    public GeoPoint {
        Measures.range(latitude, -90, 90, "latitude");
        Measures.range(longitude, -180, 180, "longitude");
    }

    public double distanceKm(GeoPoint other) {
        double lat1 = Math.toRadians(latitude), lat2 = Math.toRadians(other.latitude);
        double sinLat = Math.sin((lat2 - lat1) / 2);
        double sinLon = Math.sin(Math.toRadians(other.longitude - longitude) / 2);
        double a = sinLat * sinLat + Math.cos(lat1) * Math.cos(lat2) * sinLon * sinLon;
        return 12742 * Math.asin(Math.sqrt(Math.clamp(a, 0, 1)));
    }

    public double bearingTo(GeoPoint other) {
        double delta = Math.toRadians(other.longitude - longitude);
        double start = Math.toRadians(latitude), end = Math.toRadians(other.latitude);
        double y = Math.sin(delta) * Math.cos(end);
        double x = Math.cos(start) * Math.sin(end) - Math.sin(start) * Math.cos(end) * Math.cos(delta);
        return (Math.toDegrees(Math.atan2(y, x)) + 360) % 360;
    }
}

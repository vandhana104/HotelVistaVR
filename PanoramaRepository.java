package com.hotelvista;

import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;
import java.util.Map;

/**
 * Provides 360-degree equirectangular panorama resources for each hotel and room type.
 */
public final class PanoramaRepository {

    public static final class PanoramaInfo {
        private final String resourcePath;
        private final String caption;

        public PanoramaInfo(String resourcePath, String caption) {
            this.resourcePath = resourcePath;
            this.caption = caption;
        }

        public String getResourcePath() {
            return resourcePath;
        }

        public String getCaption() {
            return caption;
        }
    }

    private static final PanoramaInfo DEFAULT_PANORAMA = new PanoramaInfo(
        "/panoramas/hotel_room.jpg",
        "360° Equirectangular Room Panorama (CC0 Sample)"
    );

    private static final Map<String, PanoramaInfo> ROOM_PANORAMAS = Map.ofEntries(
        Map.entry(key("Grand Palace Hotel", "Standard Room"),
            new PanoramaInfo("/panoramas/hotel_room.jpg",
                "Grand Palace Hotel — Standard Room 360° View")),
        Map.entry(key("Grand Palace Hotel", "Deluxe Room"),
            new PanoramaInfo("/panoramas/lythwood_room.jpg",
                "Grand Palace Hotel — Deluxe Room 360° View")),
        Map.entry(key("Grand Palace Hotel", "Luxury Suite"),
            new PanoramaInfo("/panoramas/lythwood_lounge.jpg",
                "Grand Palace Hotel — Luxury Suite 360° View")),

        Map.entry(key("Royal Paradise Resort", "Standard Room"),
            new PanoramaInfo("/panoramas/wooden_lounge.jpg",
                "Royal Paradise Resort — Standard Room 360° View")),
        Map.entry(key("Royal Paradise Resort", "Deluxe Room"),
            new PanoramaInfo("/panoramas/relax_inn_seaview_suite.jpg",
                "Royal Paradise Resort — Seaview Deluxe Room 360° View")),
        Map.entry(key("Royal Paradise Resort", "Luxury Suite"),
            new PanoramaInfo("/panoramas/anniversary_lounge.jpg",
                "Royal Paradise Resort — Luxury Suite 360° View")),

        Map.entry(key("Skyline Grand", "Standard Room"),
            new PanoramaInfo("/panoramas/hotel_room.jpg",
                "Skyline Grand — Standard Room 360° View")),
        Map.entry(key("Skyline Grand", "Deluxe Room"),
            new PanoramaInfo("/panoramas/anniversary_lounge.jpg",
                "Skyline Grand — Deluxe Room 360° View")),
        Map.entry(key("Skyline Grand", "Luxury Suite"),
            new PanoramaInfo("/panoramas/relax_inn_seaview_suite.jpg",
                "Skyline Grand — Luxury Suite 360° View"))
    );

    private static final Map<String, PanoramaInfo> ROOM_TYPE_DEFAULTS = Map.of(
        "standard room", new PanoramaInfo("/panoramas/hotel_room.jpg", "Standard Room 360° View"),
        "deluxe room", new PanoramaInfo("/panoramas/relax_inn_seaview_suite.jpg", "Deluxe Room 360° View"),
        "luxury suite", new PanoramaInfo("/panoramas/lythwood_lounge.jpg", "Luxury Suite 360° View")
    );

    private PanoramaRepository() {
    }

    private static String key(String hotelName, String roomType) {
        String h = hotelName == null ? "" : hotelName.trim().toLowerCase();
        String r = roomType == null ? "" : roomType.trim().toLowerCase();
        return h + "|" + r;
    }

    /**
     * Resolves the panorama metadata for the selected hotel and room type.
     */
    public static PanoramaInfo getPanorama(String hotelName, String roomType) {
        PanoramaInfo exact = ROOM_PANORAMAS.get(key(hotelName, roomType));
        if (exact != null) {
            return exact;
        }
        String normalizedRoom = roomType == null ? "" : roomType.trim().toLowerCase();
        return ROOM_TYPE_DEFAULTS.getOrDefault(normalizedRoom, DEFAULT_PANORAMA);
    }

    /**
     * Loads a bundled JPEG panorama from the classpath as a base64 data URI
     * so WebView's HTML5 Canvas can read pixel data without cross-origin restrictions.
     *
     * @return data URI string, or null if the resource is missing or unreadable
     */
    public static String loadImageAsDataUri(String resourcePath) {
        if (resourcePath == null || resourcePath.isBlank()) {
            return null;
        }
        try (InputStream in = PanoramaRepository.class.getResourceAsStream(resourcePath)) {
            if (in == null) {
                return null;
            }
            byte[] bytes = in.readAllBytes();
            if (bytes.length == 0) {
                return null;
            }
            String mime = resourcePath.toLowerCase().endsWith(".png") ? "image/png" : "image/jpeg";
            return "data:" + mime + ";base64," + Base64.getEncoder().encodeToString(bytes);
        } catch (IOException e) {
            System.err.println("Failed to read panorama resource " + resourcePath + ": " + e.getMessage());
            return null;
        }
    }
}
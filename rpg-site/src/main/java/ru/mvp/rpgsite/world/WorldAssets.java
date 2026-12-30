package ru.mvp.rpgsite.world;

public final class WorldAssets {

    private WorldAssets() {
    }

    public static String keyFromUrl(String imageUrl) {
        if (imageUrl == null || imageUrl.isBlank()) {
            return null;
        }
        String path = imageUrl;
        int query = path.indexOf('?');
        if (query >= 0) {
            path = path.substring(0, query);
        }
        String[] prefixes = {
                "/cards/images/card/",
                "/cards/images/",
                "/api/v1/world/assets/file/"
        };
        for (String prefix : prefixes) {
            if (path.startsWith(prefix)) {
                return path.substring(prefix.length());
            }
        }
        if (path.startsWith("/img/")) {
            return path.substring(1);
        }
        return path.startsWith("/") ? path.substring(1) : path;
    }
}

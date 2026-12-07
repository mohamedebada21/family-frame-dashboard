package com.familyframe.dashboard;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;

/** The camera viewer navigates only to Wyze's HTTPS sites. */
public final class CameraPolicy {
    private CameraPolicy() {}

    public static boolean permits(String value) {
        try {
            URI uri = new URI(value);
            if (!"https".equals(uri.getScheme()) || uri.getUserInfo() != null
                    || (uri.getPort() != -1 && uri.getPort() != 443)) return false;
            if (uri.getHost() == null) return false;
            String host = uri.getHost().toLowerCase(Locale.ROOT);
            return (host.equals("wyze.com") || host.endsWith(".wyze.com")
                    || host.equals("wyzecam.com") || host.endsWith(".wyzecam.com"));
        } catch (URISyntaxException | NullPointerException error) {
            return false;
        }
    }
}

import com.familyframe.dashboard.CameraPolicy;

public final class CameraPolicyTest {
    public static void main(String[] args) {
        String[] accepted = {
            "https://my.wyze.com/live", "https://MY.WYZE.COM/live", "https://auth.wyze.com/oauth/authorize?code=example",
            "https://my.wyze.com:443/live#camera", "https://app.wyzecam.com/"
        };
        String[] rejected = {
            "http://my.wyze.com/live", "https://notwyze.com/live",
            "https://wyze.com.attacker.test/live", "https://wyze.com@attacker.test/",
            "https://user:password@my.wyze.com/live", "https://my.wyze.com:8443/live",
            "https://familyframe.local/", "http://127.0.0.1:8768/",
            "file:///sdcard/secret.json", "javascript:alert(1)", "intent://launch", null
        };
        for (String url : accepted) {
            if (!CameraPolicy.permits(url)) throw new AssertionError("Expected Wyze navigation " + url);
        }
        for (String url : rejected) {
            if (CameraPolicy.permits(url)) throw new AssertionError("Unexpected navigation allowed " + url);
        }
        System.out.println("Passed Wyze navigation, authentication host and local URL restrictions");
    }
}

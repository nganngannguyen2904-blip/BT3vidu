package vn.iotstar.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
public class BrowserLauncher {

    private static final String OPENED_KEY = "app.browser.opened";

    private final Environment environment;

    @Value("${app.auto-open-browser:true}")
    private boolean autoOpen;

    public BrowserLauncher(Environment environment) {
        this.environment = environment;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void openBrowser() {
        if (!autoOpen || "true".equals(System.getProperty(OPENED_KEY))) {
            return;
        }
        System.setProperty(OPENED_KEY, "true");
        String port = environment.getProperty("local.server.port",
                environment.getProperty("server.port", "8081"));
        String url = "http://localhost:" + port;
        try {
            String os = System.getProperty("os.name", "").toLowerCase();
            if (os.contains("win")) {
                new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", url).start();
            } else if (os.contains("mac")) {
                new ProcessBuilder("open", url).start();
            } else {
                new ProcessBuilder("xdg-open", url).start();
            }
        } catch (Exception ignored) {
        }
    }
}

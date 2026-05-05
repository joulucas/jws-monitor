package com.joubert.jwsmonitor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.context.WebServerInitializedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

@SpringBootApplication
public class JwsMonitorApplication {

    public static void main(String[] args) {
        SpringApplication.run(JwsMonitorApplication.class, args);
    }

    @Component
    static class StartupLogger implements ApplicationListener<WebServerInitializedEvent> {

        private static final Logger log = LoggerFactory.getLogger(StartupLogger.class);

        @Override
        public void onApplicationEvent(WebServerInitializedEvent event) {
            int port = event.getWebServer().getPort();
            log.info("=======================================================");
            log.info("  Dashboard: http://localhost:{}/dashboard", port);
            log.info("=======================================================");
        }
    }
}

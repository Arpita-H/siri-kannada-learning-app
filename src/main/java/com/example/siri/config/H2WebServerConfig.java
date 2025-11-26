package com.example.siri.config;

import org.h2.tools.Server;
import jakarta.annotation.PreDestroy;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;

import java.sql.SQLException;

/**
 * Start an H2 web console server on port 8082 when the Spring app starts.
 * Access it at http://localhost:8082
 *
 * Note: this runs inside the same JVM, so the in-memory database
 * jdbc:h2:mem:siri_db will be visible to the web console.
 */
@Configuration
public class H2WebServerConfig {

    private Server webServer;
    private Server tcpServer;

    @PostConstruct
    public void start() {
        try {
            // Web console on port 8082
            webServer = Server.createWebServer("-web", "-webAllowOthers", "-webPort", "8082").start();
            // Optional: TCP server so that external tools can connect (not required normally)
            tcpServer = Server.createTcpServer("-tcp", "-tcpAllowOthers", "-tcpPort", "9092").start();
            System.out.println("H2 Web server started and available at http://localhost:8082");
        } catch (SQLException e) {
            throw new RuntimeException("Failed to start H2 web server", e);
        }
    }

    @PreDestroy
    public void stop() {
        if (webServer != null) {
            webServer.stop();
            System.out.println("H2 Web server stopped");
        }
        if (tcpServer != null) {
            tcpServer.stop();
            System.out.println("H2 TCP server stopped");
        }
    }
}

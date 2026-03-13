package com.docorganizer;

import com.docorganizer.config.ConfigurationManager;
import com.docorganizer.services.FileWatcherService;

public class Main {
    public static void main(String[] args) {
        System.out.println("DocOrganizer starting...");

        ConfigurationManager cfg = ConfigurationManager.load();
        FileWatcherService watcher = new FileWatcherService(cfg);
        watcher.start();

        // Keep main thread alive
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutting down DocOrganizer...");
            watcher.stop();
        }));
    }
}

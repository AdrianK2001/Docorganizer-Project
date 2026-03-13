package com.docorganizer.services;

import com.docorganizer.config.ConfigurationManager;
import com.docorganizer.logic.Categorizer;
import com.docorganizer.logic.FileOrganizer;

import java.nio.file.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FileWatcherService {
    private final ConfigurationManager cfg;
    private WatchService watchService;
    private volatile boolean running = false;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public FileWatcherService(ConfigurationManager cfg) {
        this.cfg = cfg;
    }

    public void start() {
        executor.submit(() -> {
            try {
                Path watchPath = Paths.get(cfg.watchDirectory).toAbsolutePath();
                if (!Files.exists(watchPath)) Files.createDirectories(watchPath);

                watchService = FileSystems.getDefault().newWatchService();
                watchPath.register(watchService, StandardWatchEventKinds.ENTRY_CREATE);

                System.out.println("Watching folder: " + watchPath);
                running = true;

                while (running) {
                    WatchKey key = watchService.take();

                    for (WatchEvent<?> event : key.pollEvents()) {
                        WatchEvent.Kind<?> kind = event.kind();
                        if (kind == StandardWatchEventKinds.OVERFLOW) continue;

                        Path filename = (Path) event.context();
                        Path fullPath = watchPath.resolve(filename);

                        // small delay to allow file to finish writing
                        Thread.sleep(300);

                        System.out.println("Detected new file: " + fullPath);

                        if (Files.isDirectory(fullPath)) continue;

                        // Only handle pdfs
                        if (fullPath.toString().toLowerCase().endsWith(".pdf")) {
                            handlePdf(fullPath);
                        } else {
                            System.out.println("Ignoring non-PDF: " + fullPath);
                        }
                    }

                    boolean valid = key.reset();
                    if (!valid) break;
                }

            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
    public void stop() {
        running = false;
        try {
            if (watchService != null) watchService.close();
        } catch (Exception e) { }
        executor.shutdownNow();
    }

    private void handlePdf(Path fullPath) {
        try {
            String text = PdfParser.extractText(fullPath.toFile());
            String vendor = Categorizer.extractVendor(text, fullPath.getFileName().toString());
            String type = Categorizer.categorize(text, fullPath.getFileName().toString());
            String date = Categorizer.extractDate(text);

            FileOrganizer.moveAndRename(fullPath, cfg, date, vendor, type);

            System.out.println("Processed: " + fullPath + " -> " + type + " / " + vendor + " / " + date);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

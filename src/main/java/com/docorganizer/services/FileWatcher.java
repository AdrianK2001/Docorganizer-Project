package com.docorganizer.services;


import java.nio.file.*;


public class FileWatcher {
    private Path watchPath;


    public FileWatcher(Path path) {
        this.watchPath = path;
    }


    public void startWatching() {
        try {
            WatchService watchService = FileSystems.getDefault().newWatchService();
            watchPath.register(watchService, StandardWatchEventKinds.ENTRY_CREATE);


            System.out.println("Watching folder: " + watchPath);


            while (true) {
                WatchKey key = watchService.take();


                for (WatchEvent<?> event : key.pollEvents()) {
                    WatchEvent.Kind<?> kind = event.kind();
                    Path fileName = (Path) event.context();
                    System.out.println("New file detected: " + fileName + " | Event: " + kind);
// TODO: Trigger pipeline (parse → categorize → rename → move)
                }


                boolean valid = key.reset();
                if (!valid) break;
            }


        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

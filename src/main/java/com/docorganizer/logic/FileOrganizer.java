package com.docorganizer.logic;
import java.nio.file.*;


import com.docorganizer.config.ConfigurationManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class FileOrganizer {

    public static void moveAndRename(Path source, ConfigurationManager cfg, String date, String vendor, String type) throws IOException {
        Path base = Paths.get(cfg.outputBaseDirectory).toAbsolutePath();
        if (!Files.exists(base)) Files.createDirectories(base);

        Path categoryDir = base.resolve(type);
        if (!Files.exists(categoryDir)) Files.createDirectories(categoryDir);

        String safeVendor = vendor == null?"Unknown":vendor.replaceAll("[^A-Za-z0-9]","_");
        String safeType = type == null?"Unknown":type.replaceAll("[^A-Za-z0-9]","_");

        String filename = date + "_" + safeVendor + "_" + safeType + ".pdf";
        Path target = categoryDir.resolve(filename);

        int counter = 1;
        while (Files.exists(target)) {
            target = categoryDir.resolve(date + "_" + safeVendor + "_" + safeType + "("+counter+").pdf");
            counter++;
        }

        Files.move(source, target);
    }
}

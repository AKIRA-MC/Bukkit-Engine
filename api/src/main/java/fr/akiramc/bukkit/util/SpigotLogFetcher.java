package fr.akiramc.bukkit.util;

import java.io.*;
import java.util.zip.GZIPInputStream;

public class SpigotLogFetcher {

    public static StringBuilder fetchLog(File logFolder) {
        if (!logFolder.exists() || !logFolder.isDirectory()) {
            return new StringBuilder().append("The log folder does not exist or is not a directory.");
        }

        StringBuilder builder = new StringBuilder();

        for (File file : logFolder.listFiles()) {
            if (!file.isFile()) {
                continue;
            }

            if (file.getName().endsWith(".log")) {
                try {
                    readLogFile(file, builder);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            } else if (file.getName().endsWith(".gz")) {
                try {
                    readLogFromGzip(file, builder);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

        return builder;
    }

    private static void readLogFile(File logFile, StringBuilder allLogs) throws IOException {
        allLogs.append("== Fichier log : ").append(logFile.getName()).append(" ==\n");
        try (BufferedReader reader = new BufferedReader(new FileReader(logFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                allLogs.append(line).append("\n");
            }
        }
    }

    private static void readLogFromGzip(File gzipFile, StringBuilder allLogs) throws IOException {
        allLogs.append("== Fichier gzip : ").append(gzipFile.getName()).append(" ==\n");

        try (GZIPInputStream gzipInput = new GZIPInputStream(new FileInputStream(gzipFile));
             BufferedReader reader = new BufferedReader(new InputStreamReader(gzipInput))) {
            String line;
            while ((line = reader.readLine()) != null) {
                allLogs.append(line).append("\n");
            }
        }
    }
}

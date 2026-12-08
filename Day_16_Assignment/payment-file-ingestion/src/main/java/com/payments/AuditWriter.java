package com.payments;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Custom AutoCloseable audit writer used inside try-with-resources (Task 2).
 * Prints a message on close() so you can clearly see reverse-order resource closing!
 */
public class AuditWriter implements AutoCloseable {
    private final BufferedWriter writer;

    public AuditWriter(Path outputPath) throws IOException {
        this.writer = Files.newBufferedWriter(outputPath);
    }

    public void log(String message) throws IOException {
        writer.write(message);
        writer.newLine();
    }

    @Override
    public void close() throws IOException {
        writer.close();
        System.out.println("[Resource Closed] AuditWriter closed FIRST (reverse declaration order).");
    }
}

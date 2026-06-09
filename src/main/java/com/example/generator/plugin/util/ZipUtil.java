package com.example.generator.plugin.util;

import java.io.ByteArrayInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class ZipUtil {

    public void extract(
            byte[] zipBytes,
            Path targetDirectory)
            throws Exception {

        Files.createDirectories(
                targetDirectory);

        try (
                InputStream inputStream = new ByteArrayInputStream(
                        zipBytes);

                ZipInputStream zipInputStream = new ZipInputStream(
                        inputStream)) {

            ZipEntry entry;

            while ((entry = zipInputStream.getNextEntry()) != null) {

                Path outputPath = targetDirectory.resolve(
                        entry.getName());

                if (entry.isDirectory()) {

                    Files.createDirectories(
                            outputPath);

                } else {

                    Files.createDirectories(
                            outputPath.getParent());

                    try (
                            FileOutputStream fos = new FileOutputStream(
                                    outputPath.toFile())) {

                        zipInputStream.transferTo(
                                fos);
                    }
                }

                zipInputStream.closeEntry();
            }
        }
    }
}
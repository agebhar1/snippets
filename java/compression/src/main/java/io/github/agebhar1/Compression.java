package io.github.agebhar1;

import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream;
import org.apache.commons.compress.archivers.tar.TarArchiveOutputStream;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipArchiveInputStream;
import org.apache.commons.compress.archivers.zip.ZipArchiveOutputStream;
import org.apache.commons.compress.compressors.gzip.GzipCompressorInputStream;
import org.apache.commons.compress.compressors.gzip.GzipCompressorOutputStream;

import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import static java.nio.file.FileSystems.newFileSystem;
import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;
import static java.nio.file.StandardOpenOption.CREATE;

public class Compression {

    private static final Map<String, String> env = Map.of("create", "true");

    // https://www.baeldung.com/java-compress-and-uncompress#append-new-files-to-zip-file
    public static void addToZip1(Path zip, String filename, byte[] data) throws IOException {
        try (var fs = newFileSystem(URI.create("jar:" + zip.toUri()), env)) {
            var file = fs.getPath(filename);
            Files.write(file, data, CREATE);
        }
    }

    public static void addToZip2a(Path zip, String filename, byte[] data) throws IOException {
        var tmp = Files.createTempFile(UUID.randomUUID().toString(), ".zip");
        try (var os = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(tmp.toFile())))) {
            // copy existing
            if (Files.exists(zip)) {
                var buffer = new byte[1024];
                try (var is = new ZipInputStream(new FileInputStream(zip.toFile()))) {
                    for (var entry = is.getNextEntry(); entry != null; entry = is.getNextEntry()) {
                        os.putNextEntry(entry);
                        int len;
                        while ((len = is.read(buffer)) > 0) {
                            os.write(buffer, 0, len);
                        }
                        os.closeEntry();
                        is.closeEntry();
                    }
                }
            }
            // add new entry
            var entry = new ZipEntry(filename);
            os.putNextEntry(entry);
            os.write(data);
            os.closeEntry();
        }
        Files.move(tmp, zip, REPLACE_EXISTING);
    }

    public static void addToZip2b(Path zip, String filename, byte[] data) throws IOException {
        var tmp = Files.createTempFile(UUID.randomUUID().toString(), ".zip");
        try (var os = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(tmp.toFile())))) {
            // copy existing
            if (Files.exists(zip)) {
                try (var f = new ZipFile(zip.toFile())) {
                    var entries = f.entries();
                    while (entries.hasMoreElements()) {
                        var entry = entries.nextElement();
                        os.putNextEntry(entry);
                        os.write(f.getInputStream(entry).readAllBytes());
                        os.closeEntry();
                    }
                }
            }
            // add new entry
            var entry = new ZipEntry(filename);
            os.putNextEntry(entry);
            os.write(data);
            os.closeEntry();
        }
        Files.move(tmp, zip, REPLACE_EXISTING);
    }

    public static byte[] addToZip2c(byte[] zip, String filename, byte[] data) throws IOException {
        var bos = new ByteArrayOutputStream();
        try (var os = new ZipOutputStream(bos)) {
            // copy existing
            if (zip != null) {
                var buffer = new byte[1024];
                try (var is = new ZipInputStream(new ByteArrayInputStream(zip))) {
                    for (var entry = is.getNextEntry(); entry != null; entry = is.getNextEntry()) {
                        os.putNextEntry(entry);
                        int len;
                        while ((len = is.read(buffer)) > 0) {
                            os.write(buffer, 0, len);
                        }
                        os.closeEntry();
                        is.closeEntry();
                    }
                }

            }
            // add new entry
            var entry = new ZipEntry(filename);
            os.putNextEntry(entry);
            os.write(data);
            os.closeEntry();
        }
        return bos.toByteArray();
    }

    public static byte[] addToZip3a(byte[] zip, String filename, byte[] data) throws IOException {
        var bos = new ByteArrayOutputStream();
        try (var os = new ZipArchiveOutputStream(bos)) {
            // copy existing
            if (zip != null) {
                var buffer = new byte[1024];
                try (var is = new ZipArchiveInputStream(new ByteArrayInputStream(zip))) {
                    for (var entry = is.getNextEntry(); entry != null; entry = is.getNextEntry()) {
                        os.putArchiveEntry(entry);
                        int len;
                        while ((len = is.read(buffer)) > 0) {
                            os.write(buffer, 0, len);
                        }
                        os.closeArchiveEntry();
                    }
                }

            }
            // add new entry
            var entry = new ZipArchiveEntry(filename);
            os.putArchiveEntry(entry);
            os.write(data);
            os.closeArchiveEntry();
            os.close();
        }
        return bos.toByteArray();
    }

    public static byte[] addToTarGz(byte[] gz, String filename, byte[] data) throws IOException {
        var bos = new ByteArrayOutputStream();
        try (var os = new TarArchiveOutputStream(new GzipCompressorOutputStream(bos))) {
            // copy existing
            if (gz != null) {
                try (var is = new TarArchiveInputStream(new GzipCompressorInputStream(new ByteArrayInputStream(gz)))) {
                    for (var entry = is.getNextEntry(); entry != null; entry = is.getNextEntry()) {
                        os.putArchiveEntry(entry);
                        int len;
                        while ((len = is.read(data)) > 0) {
                            os.write(data, 0, len);
                        }
                        os.closeArchiveEntry();
                    }
                }
            }
            // add new entry
            var entry = new TarArchiveEntry(filename);
            entry.setSize(data.length);
            os.putArchiveEntry(entry);
            os.write(data);
            os.closeArchiveEntry();
        }
        return bos.toByteArray();
    }

}

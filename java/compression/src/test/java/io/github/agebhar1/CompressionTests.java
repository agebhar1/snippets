package io.github.agebhar1;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

public class CompressionTests {

    private final static byte[] data = new byte[1024];

    @Test
    void addToZip1(@TempDir Path tempDir) throws IOException {
        var path = tempDir.resolve(UUID.randomUUID() + ".zip");

        Compression.addToZip1(path, "01.txt", data);
        Compression.addToZip1(path, "02.txt", data);

        assertThat(path)
                .exists()
                .binaryContent().startsWith(new byte[]{0x50, 0x4b, 0x03, 0x04}); // PK.. = ZIP Magic Number
    }

    @Test
    void addToZip2a(@TempDir Path tempDir) throws IOException {
        var path = tempDir.resolve(UUID.randomUUID() + ".zip");

        Compression.addToZip2a(path, "01.txt", data);
        Compression.addToZip2a(path, "02.txt", data);

        assertThat(path)
                .exists()
                .binaryContent().startsWith(new byte[]{0x50, 0x4b, 0x03, 0x04}); // PK.. = ZIP Magic Number
    }

    @Test
    void addToZip2b(@TempDir Path tempDir) throws IOException {
        var path = tempDir.resolve(UUID.randomUUID() + ".zip");

        Compression.addToZip2b(path, "01.txt", data);
        Compression.addToZip2b(path, "02.txt", data);

        assertThat(path)
                .exists()
                .binaryContent().startsWith(new byte[]{0x50, 0x4b, 0x03, 0x04}); // PK.. = ZIP Magic Number
    }

    @Test
    void addToZip2c() throws IOException {
        byte[] zip = null;

        zip = Compression.addToZip2c(zip, "01.txt", data);
        zip = Compression.addToZip2c(zip, "02.txt", data);

        assertThat(zip)
                .startsWith(new byte[]{0x50, 0x4b, 0x03, 0x04});  // PK.. = ZIP Magic Number
    }

    @Test
    void addToZip3a() throws IOException {
        byte[] zip = null;

        zip = Compression.addToZip3a(zip, "01.txt", data);
        zip = Compression.addToZip3a(zip, "02.txt", data);

        assertThat(zip)
                .startsWith(new byte[]{0x50, 0x4b, 0x03, 0x04});  // PK.. = ZIP Magic Number
    }

    @Test
    void addToTarGz() throws IOException {
        byte[] gz = null;

        gz = Compression.addToTarGz(gz, "01.txt", data);
        gz = Compression.addToTarGz(gz, "02.txt", data);

        assertThat(gz)
                .startsWith(new byte[]{0x1f, (byte) 0x8b}); // GZIP Magic Number
    }

    @Test
    void appendThenZip() throws IOException {
        byte[] stream = null;

        stream = Compression.append(stream, "01.txt", data);
        stream = Compression.append(stream, "02.txt", data);

        var zip = Compression.toZip(stream);

        assertThat(zip)
                .startsWith(new byte[]{0x50, 0x4b, 0x03, 0x04});  // PK.. = ZIP Magic Number
    }

}

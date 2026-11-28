package io.github.agebhar1;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.infra.Blackhole;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import static org.openjdk.jmh.annotations.Mode.AverageTime;

@BenchmarkMode(AverageTime)
@State(Scope.Benchmark)
public class CompressionBenchmark {

    private static final int count = 2 * 1024;

    private static final byte[] data = new byte[1024]; // 1Kib
    private static Path tmpDir;

    @Setup
    public void setup() throws IOException {
        tmpDir = Files.createTempDirectory("jmh");
        tmpDir.toFile().deleteOnExit();
    }

    @Benchmark
    public void addToZip1() throws IOException {
        var zip = tmpDir.resolve(UUID.randomUUID() + ".zip");
        for (var i = 0; i < count; i++) {
            Compression.addToZip1(zip, String.format("%04d.txt", i), data);
        }
    }

    @Benchmark
    public void addToZip2a() throws IOException {
        var zip = tmpDir.resolve(UUID.randomUUID() + ".zip");
        for (var i = 0; i < count; i++) {
            Compression.addToZip2a(zip, String.format("%04d.txt", i), data);
        }
    }

    @Benchmark
    public void addToZip2b() throws IOException {
        var zip = tmpDir.resolve(UUID.randomUUID() + ".zip");
        for (var i = 0; i < count; i++) {
            Compression.addToZip2b(zip, String.format("%04d.txt", i), data);
        }
    }

    @Benchmark
    public void addToZip2c(Blackhole bh) throws IOException {
        byte[] zip = null;
        for (var i = 0; i < count; i++) {
            zip = Compression.addToZip2c(zip, String.format("%04d.txt", i), data);
        }
        bh.consume(zip);
    }

    @Benchmark
    public void addToZip3a(Blackhole bh) throws IOException {
        byte[] zip = null;
        for (var i = 0; i < count; i++) {
            zip = Compression.addToZip3a(zip, String.format("%04d.txt", i), data);
        }
        bh.consume(zip);
    }

    @Benchmark
    public void addToTarGz(Blackhole bh) throws IOException {
        byte[] gz = null;
        for (var i = 0; i < count; i++) {
            gz = Compression.addToTarGz(gz, String.format("%04d.txt", i), data);
        }
        bh.consume(gz);
    }

    @Benchmark
    public void appendThenZip(Blackhole bh) throws IOException {
        byte[] stream = null;
        for (var i = 0; i < count; i++) {
            stream = Compression.append(stream, String.format("%04d.txt", i), data);
        }
        var zip = Compression.toZip(stream);
        // Files.write(Path.of("compressed.zip"), zip);
        bh.consume(zip);
    }

}
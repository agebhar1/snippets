Add 2048 x 1KiB (zero'ed) file to ZIP file.

```shell
mvn clean verify
java -jar target/benchmarks.jar -f 1 -wi 3 -i 5 -w 1 -r 1
```

```text
Benchmark                           Mode  Cnt   Score   Error  Units
CompressionBenchmark.addToTarGz     avgt    5  18,651 ± 0,049   s/op
CompressionBenchmark.addToZip1      avgt    5   8,664 ± 0,142   s/op
CompressionBenchmark.addToZip2a     avgt    5  17,291 ± 0,076   s/op
CompressionBenchmark.addToZip2b     avgt    5  25,695 ± 0,337   s/op
CompressionBenchmark.addToZip2c     avgt    5  14,078 ± 0,310   s/op
CompressionBenchmark.addToZip3a     avgt    5  16,926 ± 0,288   s/op
CompressionBenchmark.appendThenZip  avgt    5   0,040 ± 0,001   s/op
```

```text
$ strace zip compressed.zip pom.xml
[...]
write(1, "updating: pom.xml", 17updating: pom.xml)       = 17
openat(AT_FDCWD, "compressed.zip", O_RDONLY) = 4
fstat(4, {st_mode=S_IFREG|0664, st_size=1273, ...}) = 0
lseek(4, 0, SEEK_SET)                   = 0
read(4, "PK\3\4\24\0\0\0\10\0\240\221}]\245\0s\17U\4\0\0\321\26\0\0\7\0\34\0po"..., 4096) = 1273
newfstatat(AT_FDCWD, "pom.xml", {st_mode=S_IFREG|0664, st_size=5841, ...}, 0) = 0
newfstatat(AT_FDCWD, "/etc/localtime", {st_mode=S_IFREG|0644, st_size=2298, ...}, 0) = 0
newfstatat(AT_FDCWD, "pom.xml", {st_mode=S_IFREG|0664, st_size=5841, ...}, 0) = 0
openat(AT_FDCWD, "pom.xml", O_RDONLY)   = 5
read(5, "<?xml version=\"1.0\" encoding=\"UT"..., 65536) = 5841
read(5, "", 59695)                      = 0
close(5)                                = 0
write(3, "PK\3\4\24\0\10\0\10\0\240\221}]\0\0\0\0\0\0\0\0\321\26\0\0\7\0\34\0po"..., 1174) = 1174
lseek(3, 0, SEEK_SET)                   = 0
write(3, "PK\3\4\24\0\0\0\10\0\240\221}]\245\0s\17U\4\0\0\321\26\0\0\7\0\34\0po"..., 65) = 65
lseek(3, 1174, SEEK_SET)                = 1174
write(1, " (deflated 81%)\n", 16 (deflated 81%)
)       = 16
write(3, "PK\1\2\36\3\24\0\0\0\10\0\240\221}]\245\0s\17U\4\0\0\321\26\0\0\7\0\30\0"..., 99) = 99
close(3)                                = 0
close(4)                                = 0
newfstatat(AT_FDCWD, "compressed.zip", {st_mode=S_IFREG|0664, st_size=1273, ...}, AT_SYMLINK_NOFOLLOW) = 0
unlink("compressed.zip")                = 0
rename("ziI7TxxZ", "compressed.zip")    = 0
chmod("compressed.zip", 0100664)        = 0
exit_group(0)                           = ?
+++ exited with 0 +++
```

```text
Command being timed: "./run-zip.sh"
Elapsed (wall clock) time (h:mm:ss or m:ss): 0:06.01

Command being timed: "./run-tar-gz.sh"
Elapsed (wall clock) time (h:mm:ss or m:ss): 0:30.35

Command being timed: "./run-gz-tar.sh"
Elapsed (wall clock) time (h:mm:ss or m:ss): 0:06.22

compressed.gz.tar  2,1M    
compressed.tar.gz   18K  
compressed.zip     311K
```

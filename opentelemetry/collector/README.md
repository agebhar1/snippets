# OpenTelemetry Collector / Contrib

```shell
docker compose up --detach
./otelcol-contrib --config etc/otel/collector.yml
```

```shell
tail -f collector-debug.log
```

```shell
echo "Hello OTEL" >> simple.log
```

## Extension

* [Memory Limiter](https://github.com/open-telemetry/opentelemetry-collector/blob/main/extension/memorylimiterextension/README.md)
* [zPages](https://github.com/open-telemetry/opentelemetry-collector/blob/main/extension/zpagesextension/README.md)

## Receiver

* [No-op](https://github.com/open-telemetry/opentelemetry-collector/tree/main/receiver/nopreceiver)
* [File Log](https://github.com/open-telemetry/opentelemetry-collector-contrib/tree/main/receiver/filelogreceiver)

## Exporter

* [No-op](https://github.com/open-telemetry/opentelemetry-collector/tree/main/exporter/nopexporter)
* [Debug](https://github.com/open-telemetry/opentelemetry-collector/blob/main/exporter/debugexporter/README.md)
* [OTLP HTTP](https://github.com/open-telemetry/opentelemetry-collector/tree/main/exporter/otlphttpexporter)

## Operators

## Debug Log Pipeline

```yaml
receivers:
  file_log:
    include: [ simple.log ]

exporters:
  debug:
    verbosity: detailed
    use_internal_logger: false
    output_paths: [ collector-debug.log ]

service:
  pipelines:
    logs:
      receivers: [ file_log ]
      processors: [ ]
      exporters: [ debug ]
```

```bash
echo "Hello OTEL" >> simple.log
```

```text
Logs    {"resource logs": 1, "log records": 1}
ResourceLog #0
Resource SchemaURL: 
ScopeLogs #0
ScopeLogs SchemaURL: 
InstrumentationScope github.com/open-telemetry/opentelemetry-collector-contrib/receiver/filelogreceiver 0.166.0
LogRecord #0
ObservedTimestamp: 2026-12-06 14:24:59.794798083 +0000 UTC
Timestamp: 1970-01-01 00:00:00 +0000 UTC
SeverityText: 
SeverityNumber: Unspecified(0)
Body: Str(Hello OTEL)
Attributes:
     -> log.file.name: Str(simple.log)
Trace ID: 
Span ID: 
Flags: 0
```

## Links

* https://opentelemetry.io/docs/collector/
* https://grafana.com/docs/loki/latest/send-data/otel/
* https://last9.io/blog/opentelemetry-docker-logs/
* https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/examples/fault-tolerant-logs-collection/README.md
* https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/pkg/stanza/docs/operators/README.md#what-operators-are-available
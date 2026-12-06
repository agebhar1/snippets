# OpenTelemetry Collector / Contrib

```shell
docker compose up --detach
mkdir -p storage/{compaction,exporters,receivers}
./otelcol-contrib components
./otelcol-contrib --config etc/otel/collector.yml print-config # --mode=unredacted
./otelcol-contrib --config etc/otel/collector.yml validate
./otelcol-contrib --config etc/otel/collector.yml
```

```shell
tail -f collector-debug.log
```

```shell
echo "$(date --rfc-3339=ns) Hello OTEL" >> simple.log
```

## Receiver

See at [opentelemetry.io](https://opentelemetry.io/docs/collector/configuration/#receivers).

* [Apache Web Server Receiver](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/receiver/apachereceiver)
* [File Log](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/receiver/filelogreceiver/README.md)
    * [Fault-tolerant log collection example](https://github.com/open-telemetry/opentelemetry-collector-contrib/tree/main/examples/fault-tolerant-logs-collection)
    * [Log Rotation](https://github.com/open-telemetry/opentelemetry-collector-contrib/tree/main/receiver/filelogreceiver#log-rotation)
        * https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/pkg/stanza/fileconsumer/file_other.go#L59 -
          renamed file read until end and closed
    * [Archiving](https://github.com/open-telemetry/opentelemetry-collector-contrib/tree/main/receiver/filelogreceiver#archiving)
* [Journald](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/receiver/journaldreceiver/README.md)
  (requires the journalctl binary)
* [NGINX Receiver](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/receiver/nginxreceiver)
* [Named Pipe Receiver](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/receiver/namedpipereceiver/README.md)
* [No-op](https://github.com/open-telemetry/opentelemetry-collector/blob/main/receiver/nopreceiver/README.md)
* …

### Operators

[What is an operator?](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/pkg/stanza/docs/operators/README.md)

> An operator is the most basic unit of log processing in Stanza. Each operator fulfills a single responsibility, such
> as reading lines from a file, or parsing JSON from a field. Operators are then chained together in a pipeline to
> achieve
> a desired result.

#### Parsers

* [regex_parser](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/pkg/stanza/docs/operators/regex_parser.md)
* [time_parser](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/pkg/stanza/docs/operators/time_parser.md)
* [key_value_parser](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/pkg/stanza/docs/operators/key_value_parser.md)
* …

#### Outputs

* [file_output](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/pkg/stanza/docs/operators/file_output.md) -
  will write log entries to a file. By default, they will be written as JSON-formatted lines, but if a Format is
  provided, that format will be used as a template to render each log line
* [stdout](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/pkg/stanza/docs/operators/stdout.md) -
  will write entries to stdout in JSON format. This is particularly useful for debugging a config file or running
  one-time batch processing jobs

#### General purpose

* [add](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/pkg/stanza/docs/operators/add.md) -
  adds a value to an entry's `body`, `attributes`, or `resource`
* [copy](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/pkg/stanza/docs/operators/copy.md) -
  copies a value from one field to another.
* [filter](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/pkg/stanza/docs/operators/filter.md) -
  filters incoming entries that match an expression
* [flatten](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/pkg/stanza/docs/operators/flatten.md) -
  flattens a field by moving its children up to the same level as the field. The operator only flattens a single level
  deep
* [move](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/pkg/stanza/docs/operators/move.md) -
  moves (or renames) a field from one location to another
* [noop](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/pkg/stanza/docs/operators/noop.md) -
  makes no changes to an entry. It is sometimes useful as a terminal node in non-linear pipelines
* [recombine](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/pkg/stanza/docs/operators/recombine.md) -
  combines consecutive logs into single logs based on simple expression rules
* [regex_replace](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/pkg/stanza/docs/operators/regex_replace.md) -
  parses the string-typed `field` selected by field with the given user-defined or well-known regular expression.
  Optionally, it replaces the matched string
* [remove](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/pkg/stanza/docs/operators/remove.md) -
  removes a field from a record
* [retain](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/pkg/stanza/docs/operators/retain.md) -
  keeps the specified list of fields, and removes the rest
* [router](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/pkg/stanza/docs/operators/router.md) -
  allows logs to be routed dynamically based on their content.

  The operator is configured with a list of routes, where each route has an associated expression. An entry sent to the
  router operator is forwarded to the first route in the list whose associated expression returns `true`.

  An entry that does not match any of the routes is dropped and not processed further.
* [sanitize_utf8](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/pkg/stanza/docs/operators/sanitize_utf8.md) -
  used to replace invalid UTF-8 characters in a specified field of a log entry. This is useful for ensuring that log
  data is properly encoded and can be processed by downstream systems.

  Invalid UTF-8 byte sequences will be replaced with \uFFFD (�).
* [unquote](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/pkg/stanza/docs/operators/unquote.md) -
  unquotes a string
* [assign_keys](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/pkg/stanza/docs/operators/assign_keys.md) -
  from the configuration to an input list. the output is a map containing these key-value pairs

## Exporter

* [No-op](https://github.com/open-telemetry/opentelemetry-collector/blob/main/exporter/nopexporter/README.md)
* [Debug](https://github.com/open-telemetry/opentelemetry-collector/blob/main/exporter/debugexporter/README.md)
* [OTLP HTTP](https://github.com/open-telemetry/opentelemetry-collector/blob/main/exporter/otlphttpexporter/README.md)
    * [Exporter Helper](https://github.com/open-telemetry/opentelemetry-collector/blob/main/exporter/exporterhelper/README.md)
* …

## Exporters

See at [opentelemetry.io](https://opentelemetry.io/docs/collector/configuration/#exporters).

## Processors

See at [opentelemtry.io](https://opentelemetry.io/docs/collector/configuration/#processors).

[OpenTelemetry Transformation Language](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/pkg/ottl/README.md)
(OTTL)

* [Filter](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/processor/filterprocessor/README.md)
  (uses OTTL)
* [Lookup](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/processor/lookupprocessor/README.md)
  (uses OTTL)
* [Transform](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/processor/transformprocessor/README.md)
  (uses OTTL)

### Custom Processor

https://pkg.go.dev/go.opentelemetry.io/collector/processor/processorhelper

## Connectors

See at [opentelemtry.io](https://opentelemetry.io/docs/collector/configuration/#connectors)
or [GitHub](https://github.com/open-telemetry/opentelemetry-collector/blob/main/connector/README.md)

* [Forward](https://github.com/open-telemetry/opentelemetry-collector/blob/main/connector/forwardconnector/README.md)
  (traces → traces, metrics → metrics, logs → logs)
* [Count](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/connector/countconnector/README.md)
  (traces → metrics, metrics → metrics, logs → metrics)
* [Routing](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/connector/routingconnector/README.md)
  (traces → traces, metrics → metrics, logs → logs)
* [Service Graph](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/connector/servicegraphconnector/README.md)
  (traces → metrics)
* [Signal to Metrics](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/connector/signaltometricsconnector/README.md)
  (traces → metrics, metrics → metrics, logs → metrics)
* [Slow SQL Connector](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/connector/slowsqlconnector/README.md)
  (traces → logs)

## Extension

* [File Storage](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/extension/storage/filestorage/README.md)
* [Memory Limiter](https://github.com/open-telemetry/opentelemetry-collector/blob/main/extension/memorylimiterextension/README.md)
* [zPages](https://github.com/open-telemetry/opentelemetry-collector/blob/main/extension/zpagesextension/README.md)
* …

## Custom Collector

* see [Build a custom Collector with OpenTelemetry Collector Builder](https://opentelemetry.io/docs/collector/extend/ocb/)
* OpenTelemetry Collector Builder
  (`ocb`) [sources](https://github.com/open-telemetry/opentelemetry-collector/tree/main/cmd/builder)
* OpenTelemetry Collector
  Contrib [builder-config.yaml](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/cmd/otelcontribcol/builder-config.yaml)

```shell
curl --proto '=https' --tlsv1.2 -fL -o ocb https://github.com/open-telemetry/opentelemetry-collector-releases/releases/download/cmd%2Fbuilder%2Fv0.167.0/ocb_0.167.0_linux_amd64
curl -L -O https://raw.githubusercontent.com/open-telemetry/opentelemetry-collector-releases/refs/heads/main/distributions/otelcol-contrib/manifest.yaml
```

```bash
cat > otelcol-builder.yaml <<EOF
dist:
  name: otelcol-custom
  description: Local OpenTelemetry Collector binary
  output_path: ./dist

extensions:
  - gomod: go.opentelemetry.io/collector/extension/zpagesextension v0.167.0
  - gomod: github.com/open-telemetry/opentelemetry-collector-contrib/extension/cgroupruntimeextension v0.167.0
  - gomod: github.com/open-telemetry/opentelemetry-collector-contrib/extension/healthcheckextension v0.167.0
  - gomod: github.com/open-telemetry/opentelemetry-collector-contrib/extension/storage/filestorage v0.167.0

exporters:
  - gomod: go.opentelemetry.io/collector/exporter/debugexporter v0.167.0
  - gomod: go.opentelemetry.io/collector/exporter/nopexporter v0.167.0
  - gomod: go.opentelemetry.io/collector/exporter/otlphttpexporter v0.167.0

receivers:
  - gomod: go.opentelemetry.io/collector/receiver/nopreceiver v0.167.0
  - gomod: go.opentelemetry.io/collector/receiver/otlpreceiver v1.73.0
  - gomod: github.com/open-telemetry/opentelemetry-collector-contrib/receiver/filelogreceiver v0.167.0

processors:
  - gomod: go.opentelemetry.io/collector/processor/batchprocessor v0.167.0
  - gomod: go.opentelemetry.io/collector/processor/queuebatchprocessor v0.167.0
  - gomod: go.opentelemetry.io/collector/processor/memorylimiterprocessor v0.167.0
  - gomod: github.com/agebhar1/snippets/opentelemetry/collector/custom/processor/nopprocessor v0.0.0

providers:
  - gomod: go.opentelemetry.io/collector/confmap/provider/envprovider v1.73.0
  - gomod: go.opentelemetry.io/collector/confmap/provider/fileprovider v1.73.0
  - gomod: go.opentelemetry.io/collector/confmap/provider/httpprovider v1.73.0
  - gomod: go.opentelemetry.io/collector/confmap/provider/httpsprovider v1.73.0
  - gomod: go.opentelemetry.io/collector/confmap/provider/yamlprovider v1.73.0

replaces:
  github.com/agebhar1/snippets/opentelemetry/collector/custom/processor/nopprocessor => ../custom/processor/nopprocessor
EOF

./ocb --config=otelcol-builder.yaml
# 2026-12-14T17:01:59.774+0100    INFO    internal/command.go:97  OpenTelemetry Collector Builder {"version": "v0.167.0+dirty"}
# 2026-12-14T17:01:59.774+0100    INFO    internal/command.go:102 Using config file       {"path": "otelcol-builder.yaml"}
# 2026-12-14T17:01:59.778+0100    INFO    builder/config.go:320   Using go        {"go-executable": "/opt/google/go/bin/go"}
# 2026-12-14T17:01:59.790+0100    INFO    builder/main.go:118     Sources created {"path": "./dist"}
# 2026-12-14T17:01:59.905+0100    INFO    builder/main.go:239     Getting go modules
# 2026-12-14T17:02:00.137+0100    INFO    builder/main.go:129     Compiling
# 2026-12-14T17:02:01.828+0100    INFO    builder/main.go:161     Compiled        {"binary": "./dist/otelcol-custom"}
```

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

```shell
echo "$(date --rfc-3339=ns) Hello OTEL" >> simple.log
# 2026-12-13 10:24:17.015667547+01:00 Hello OTEL
```

```text
Logs    {"resource logs": 1, "log records": 1}
ResourceLog #0
Resource SchemaURL: 
ScopeLogs #0
ScopeLogs SchemaURL: 
InstrumentationScope github.com/open-telemetry/opentelemetry-collector-contrib/receiver/filelogreceiver 0.167.0
LogRecord #0
ObservedTimestamp: 2026-12-13 09:24:17.04528347 +0000 UTC
Timestamp: 2026-12-13 09:24:17.015667547 +0000 UTC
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
* https://opentelemetry.io/docs/collector/internal-telemetry/
* https://opentelemetry.io/docs/collector/extend/custom-component/
* https://github.com/open-telemetry/opentelemetry-collector/blob/main/processor/README.md#creating-custom-processors
* https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/examples/fault-tolerant-logs-collection/README.md
* https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/pkg/stanza/docs/operators/README.md#what-operators-are-available
* https://github.com/dash0hq/otelbin
* https://github.com/elastic/ottl-playground
* https://grafana.com/docs/loki/latest/send-data/otel/
* https://last9.io/blog/opentelemetry-docker-logs/
* https://grafana.com/grafana/dashboards/15983-opentelemetry-collector/
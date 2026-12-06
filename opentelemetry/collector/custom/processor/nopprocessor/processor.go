package nopprocessor

import (
	"context"

	"go.opentelemetry.io/collector/component"
	"go.opentelemetry.io/collector/pdata/plog"
	"go.uber.org/zap"
)

type nopProcessor struct {
	host   component.Host
	config Config
	logger *zap.Logger
}

func newNopProcessor(config *Config, logger *zap.Logger) *nopProcessor {
	return &nopProcessor{
		config: *config,
		logger: logger,
	}
}

func (p *nopProcessor) processLogs(_ context.Context, logs plog.Logs) (plog.Logs, error) {
	resourceLogs := logs.ResourceLogs()
	for i := 0; i < resourceLogs.Len(); i++ {
		scopeLogs := resourceLogs.At(i).ScopeLogs()
		for j := 0; j < scopeLogs.Len(); j++ {
			logRecords := scopeLogs.At(j).LogRecords()
			for k := 0; k < logRecords.Len(); k++ {
				record := logRecords.At(k)
				p.logger.Log(p.config.LogLevel, "read log record",
					zap.Time("record.timestamp", record.Timestamp().AsTime()),
					zap.String("record.severity.text", record.SeverityText()),
					zap.Any("record.severity.number", record.SeverityNumber()),
					zap.String("record.body", record.Body().AsString()),
					zap.Any("record.attributes", record.Attributes().AsRaw()))
			}
		}
	}
	return logs, nil
}

func (p *nopProcessor) Start(ctx context.Context, host component.Host) error {
	p.host = host
	return nil
}

func (p *nopProcessor) Shutdown(context.Context) error {
	return nil
}

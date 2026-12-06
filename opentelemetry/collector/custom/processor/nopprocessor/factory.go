package nopprocessor

import (
	"context"
	"fmt"

	"go.opentelemetry.io/collector/component"
	"go.opentelemetry.io/collector/consumer"
	"go.opentelemetry.io/collector/processor"
	"go.opentelemetry.io/collector/processor/processorhelper"
)

const (
	stability = component.StabilityLevelDevelopment
)

var (
	TypeStr               = component.MustNewType("nop")
	processorCapabilities = consumer.Capabilities{MutatesData: false}
)

func NewFactory() processor.Factory {
	return processor.NewFactory(
		TypeStr,
		createDefaultConfig,
		processor.WithLogs(createLogsProcessor, stability),
	)
}

func createLogsProcessor(ctx context.Context, set processor.Settings, cfg component.Config, next consumer.Logs) (processor.Logs, error) {
	processorConfig, ok := cfg.(*Config)
	if !ok {
		return nil, fmt.Errorf("configuration parsing error")
	}

	logProcessor := newNopProcessor(processorConfig, set.Logger)

	return processorhelper.NewLogs(
		ctx,
		set,
		cfg,
		next,
		logProcessor.processLogs,
		processorhelper.WithCapabilities(processorCapabilities),
		processorhelper.WithStart(logProcessor.Start),
		processorhelper.WithShutdown(logProcessor.Shutdown))
}

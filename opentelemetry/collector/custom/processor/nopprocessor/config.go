package nopprocessor

import (
	"go.opentelemetry.io/collector/component"
	"go.uber.org/zap/zapcore"
)

type Config struct {
	LogLevel zapcore.Level `mapstructure:"log_level"`
}

func createDefaultConfig() component.Config {
	return &Config{
		LogLevel: zapcore.DebugLevel,
	}
}

func (cfg *Config) Validate() error {
	return nil
}

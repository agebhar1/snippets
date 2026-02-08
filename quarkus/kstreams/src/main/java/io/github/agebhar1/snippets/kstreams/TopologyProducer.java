package io.github.agebhar1.snippets.kstreams;

import io.github.agebhar1.snippets.kstreams.processor.Aggregator;
import io.github.agebhar1.snippets.kstreams.processor.Sender;
import io.quarkus.kafka.client.serialization.ObjectMapperDeserializer;
import io.quarkus.kafka.client.serialization.ObjectMapperSerializer;
import io.quarkus.kafka.streams.runtime.KafkaStreamsRuntimeConfig;
import io.quarkus.kafka.streams.runtime.KafkaStreamsSupport;
import io.smallrye.reactive.messaging.kafka.KafkaClientService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.apache.kafka.streams.Topology;
import org.apache.kafka.streams.errors.StreamsUncaughtExceptionHandler;
import org.apache.kafka.streams.processor.api.ContextualProcessor;
import org.apache.kafka.streams.processor.api.Record;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;

import static org.apache.kafka.streams.errors.StreamsUncaughtExceptionHandler.StreamThreadExceptionResponse.REPLACE_THREAD;

@ApplicationScoped
public class TopologyProducer {

    private static final Logger logger = LoggerFactory.getLogger(TopologyProducer.class);

    private final boolean punctuationEnabled;

    static public class PingList extends ArrayList<Ping> {
        public PingList() {
            super();
        }
    }

    public TopologyProducer(@ConfigProperty(name = "app.punctuation.enabled") boolean punctuationEnabled, KafkaStreamsSupport kafkaStreamsSupport, KafkaStreamsRuntimeConfig runtimeConfig) {
        this.punctuationEnabled = punctuationEnabled;

        // https://quarkus.io/version/3.40/guides/kafka/#kafka-bare-clients
        // io/quarkus/kafka/streams/runtime/KafkaStreamsProducer.java#getStreamsProperties
        System.out.println(kafkaStreamsSupport);
        System.out.println(runtimeConfig);


//        var copy = config.entrySet().stream()
//                .filter(entry -> AdminClientConfig.configNames().contains(entry.getKey()))
//                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
//        try (var admin = Admin.create(copy)) {
//            admin.describeTopics(List.of());
//        }
    }

    // https://github.com/quarkusio/quarkus/pull/18379/changes
    @Produces
    public StreamsUncaughtExceptionHandler getUncaughtExceptionHandler() {
        return exception -> REPLACE_THREAD;
    }

    @Produces
    public Topology topology() {

        return new Topology()
                .addSource("source1", new StringDeserializer(), new ObjectMapperDeserializer<>(Ping.class), "ping")
                .addProcessor("repartition", () -> new ContextualProcessor<String, Ping, String, Ping>() {
                    @Override
                    public void process(Record<String, Ping> record) {
                        logger.info("Repartition: {} {}", record.key(), record.value());
                        context().forward(new Record<>(record.key(), record.value(), record.timestamp()));
                    }
                }, "source1")
                .addSink("sink1", "pong", new StringSerializer(), new ObjectMapperSerializer<Ping>(), "repartition")

                .addSource("source2", new StringDeserializer(), new ObjectMapperDeserializer<>(Ping.class), "pong")
                .addProcessor("aggregate", Aggregator.supply(punctuationEnabled), "source2")
                .addProcessor("send", Sender::new, "aggregate");
        // .addStateStore(storeBuilder, "aggregate")
    }

}

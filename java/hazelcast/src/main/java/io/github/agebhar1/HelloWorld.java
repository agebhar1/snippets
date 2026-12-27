package io.github.agebhar1;

import com.hazelcast.config.Config;
import com.hazelcast.core.Hazelcast;

import java.time.Instant;
import java.util.Timer;
import java.util.TimerTask;

public class HelloWorld {

    public static void main(String[] args) {

        var config = new Config();
        config.setClusterName("hello-world");

        var hz = Hazelcast.newHazelcastInstance(config);
        System.out.printf("Local member: %s%n", hz.getCluster().getLocalMember());


        var topic = hz.getTopic("topic");
        topic.addMessageListener(message -> {
            var member = message.getPublishingMember();
            if (member != null && !member.localMember()) {
                System.out.printf("Message received: %s send by member %s%n", message.getMessageObject(), member);
            }
        });

        new Timer().scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                topic.publish(Instant.now());
            }

        }, 0, 1000);

        // hz.shutdown();
    }

}

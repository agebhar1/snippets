package io.github.agebhar1;

import org.jgroups.JChannel;
import org.jgroups.Message;
import org.jgroups.Receiver;
import org.jgroups.View;
import org.jgroups.util.Util;

public class Main {

    protected static class ReceiverImpl implements Receiver {

        private final String name;

        public ReceiverImpl(String name) {
            this.name = name;
        }

        @Override
        public void receive(Message message) {
            System.out.printf("-- [%s] message from %s: %s%n", name, message.getSrc(), message.getObject());
        }

        @Override
        public void viewAccepted(View view) {
            System.out.printf("-- [%s] new view:  %s%n", name, view);
        }

    }

    public static void main(String[] args) throws Exception {

        var name = args[0];
        var channel = new JChannel("src/main/resources/jgroups.xml")
                .name(name)
                .setReceiver(new ReceiverImpl(name))
                .setDiscardOwnMessages(true)
                .connect("demo-cluster");

        var counter = 1;
        while (true) {
            channel.send(null, "message-" + counter++);
            Util.sleep(3000);
        }

    }

}

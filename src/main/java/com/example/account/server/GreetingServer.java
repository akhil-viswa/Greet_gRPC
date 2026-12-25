package com.example.account.server;

import com.example.account.server.service.GreetingServiceImpl;
import io.grpc.Server;
import io.grpc.ServerBuilder;

import java.io.IOException;

public class GreetingServer {

    public static void main(String[] args) throws InterruptedException, IOException {
        int port = 5051;
        Server server = ServerBuilder
                .forPort(port)
                .addService(new GreetingServiceImpl())
                .build();
        server.start();

        Runtime.getRuntime().addShutdownHook(new Thread(()->{
            server.shutdown();
        }));
        server.awaitTermination();
    }

}

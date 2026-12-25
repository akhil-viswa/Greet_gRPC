
package com.example.account.client;

import com.proto.GreetingServiceGrpc;
import com.proto.Request;
import com.proto.Response;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.StreamObserver;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class GreetingClient {

    public static void main(String[] args) {

        if (args.length == 0) {
            return;
        }

        ManagedChannel channel = ManagedChannelBuilder
                .forAddress("localhost", 5051)
                .usePlaintext()
                .build();

        try {

            GreetingServiceGrpc.GreetingServiceBlockingStub stub =
                    GreetingServiceGrpc.newBlockingStub(channel);

            switch (args[0]) {
                case "greet" -> greet(stub);
                case "greetMany" -> greetMany(stub);
                case "longGreet" -> longGreet(channel);
                case "greatAll" -> greatAll(channel);
                default -> System.out.println("Invalid operation");
            }
        } finally {
            channel.shutdown();
            try {
                if (!channel.awaitTermination(5, TimeUnit.SECONDS)) {
                    channel.shutdownNow();
                }
            } catch (InterruptedException e) {
                channel.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }

    // 1. Unary RPC
    public static void greet(
            GreetingServiceGrpc.GreetingServiceBlockingStub stub) {
        try {

            Response response = stub.greet(
                    Request.newBuilder()
                            .setName("Akhil")
                            .build()
            );
            System.out.println(response.getResponse());

        } catch (StatusRuntimeException e) {
            System.err.println("gRPC Error: " + e.getStatus());
        }
    }

    // 2. Server-side Streaming RPC
    public static void greetMany(
            GreetingServiceGrpc.GreetingServiceBlockingStub stub) {
        try {
            stub.greetMany(
                    Request.newBuilder()
                            .setName("Akhil")
                            .build()
            ).forEachRemaining(
                    response -> System.out.println(response.getResponse())
            );

        } catch (StatusRuntimeException e) {
            System.err.println("gRPC Error: " + e.getStatus());
        }
    }

    // 3. Client-side Streaming RPC
    public static void longGreet(ManagedChannel channel) {

        GreetingServiceGrpc.GreetingServiceStub stub = GreetingServiceGrpc.newStub(channel);
        List<String> names = List.of(
                "Akhil",
                "Angle",
                "Anger"
        );
        CountDownLatch count = new CountDownLatch(1);
        // Response observer: Receives server response
        StreamObserver<Response> responseObserver =
                new StreamObserver<>() {
                    @Override
                    public void onNext(Response value) {
                        System.out.println(value.getResponse());
                    }
                    @Override
                    public void onError(Throwable t) {
                        System.err.println("gRPC Error: " + t);
                        count.countDown();
                    }
                    @Override
                    public void onCompleted() {
                        System.out.println("Server completed response");
                        count.countDown();
                    }
                };
        // Request observer: Sends requests to server
        StreamObserver<Request> requestObserver = stub.greetLong(responseObserver);

        try {

            for (String name : names) {

                Request request = Request.newBuilder()
                        .setName(name)
                        .build();

                requestObserver.onNext(request);
            }

            // Tell server that no more requests will be sent
            requestObserver.onCompleted();

            // Wait until server responds
            if (!count.await(5, TimeUnit.SECONDS)) {
                System.err.println("Server response timed out");
            }

        } catch (Exception e) {

            requestObserver.onError(e);
            System.err.println("Client Error: " + e);
        }
    }


    public static void greatAll(ManagedChannel channel) {

        GreetingServiceGrpc.GreetingServiceStub stub =  GreetingServiceGrpc.newStub(channel);
        List<String> names = List.of("Akhil", "Apple");
        CountDownLatch latch = new CountDownLatch(1);

        // Receives responses from server
        StreamObserver<Response> responseObserver =
                new StreamObserver<Response>() {
                    @Override
                    public void onNext(Response value) {
                        System.out.println(value.getResponse());
                    }
                    @Override
                    public void onError(Throwable t) {
                        System.err.println("gRPC Error: " + t);
                        latch.countDown();
                    }
                    @Override
                    public void onCompleted() {
                        System.out.println("Server completed streaming");
                        latch.countDown();
                    }
                };
        // Sends requests to server
        StreamObserver<Request> requestObserver = stub.greetStream(responseObserver);

        try {
            for (String name : names) {
                requestObserver.onNext(
                        Request.newBuilder()
                                .setName(name)
                                .build()
                );
            }
            // Notify server that client has finished sending
            requestObserver.onCompleted();
            // Wait for server to finish responding
            latch.await(3,TimeUnit.SECONDS);
        } catch (Exception e) {

            requestObserver.onError(e);
            System.err.println("Client Error: " + e);
        }
    }

}

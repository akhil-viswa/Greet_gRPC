package com.example.account.server.service;

import com.proto.GreetingServiceGrpc;
import com.proto.Request;
import com.proto.Response;
import io.grpc.stub.StreamObserver;

public class GreetingServiceImpl extends GreetingServiceGrpc.GreetingServiceImplBase {

    @Override
    public void greet(Request request, StreamObserver<Response> observer){
        Response response = Response.newBuilder().setResponse("Hello "+request.getName()).build();
        observer.onNext(response);
        observer.onCompleted();
    }

    @Override
    public  void greetMany(Request request,StreamObserver<Response> responseObserver) {
        Response response =  Response.newBuilder().setResponse("Hello "+request.getName()).build();
        for(int i = 0 ; i < 10 ;i++){
            responseObserver.onNext(response);
        }
        responseObserver.onCompleted();
    }


    @Override
    public StreamObserver<Request> greetLong(StreamObserver<Response> responseObserver) {
        StringBuilder sb = new StringBuilder();
        return new StreamObserver<Request>() {
            @Override
            public void onNext(Request value) {

                sb.append("Hello ");
                sb.append(value.getName());
                sb.append(" ");
            }
            @Override
            public void onError(Throwable t) {
                responseObserver.onError(t);
            }
            @Override
            public void onCompleted() {
                responseObserver.onNext(
                        Response.newBuilder()
                                .setResponse(sb.toString())
                                .build()
                );
                responseObserver.onCompleted();
            }
        };
    }


    @Override
    public  StreamObserver<Request> greetStream(StreamObserver<Response> responseObserver){

        return new StreamObserver<Request>() {
            @Override
            public void onNext(Request value) {
                responseObserver.onNext(Response.newBuilder().setResponse("Hello"+value.getName()).build());
            }

            @Override
            public void onError(Throwable t) {
                responseObserver.onNext(Response.newBuilder().setResponse(t.getMessage()).build());
            }

            @Override
            public void onCompleted() {
                responseObserver.onCompleted();
            }
        };
    }
}

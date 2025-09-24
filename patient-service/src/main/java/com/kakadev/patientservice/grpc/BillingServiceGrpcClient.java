package com.kakadev.patientservice.grpc;

import billing.BillingRequest;
import billing.BillingResponse;
import billing.BillingServiceGrpc;
import io.grpc.ManagedChannelBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class BillingServiceGrpcClient {
    private final BillingServiceGrpc.BillingServiceBlockingStub billingServiceBlockingStub;

    // localhost:9001/BillingService/CreatePatientAccount
    // aws.grpc:123123/BillingService/CreatePatientAccount
    public BillingServiceGrpcClient(
            @Value("${billing.service.address:localhost}") String billingServiceAddress,
            @Value("${billing.service.grpc.port:9001}") int billingServicePort
    ) {
        log.info("Connecting to Billing Service gRPC at {}:{}", billingServiceAddress, billingServicePort);
        var channel = ManagedChannelBuilder
                .forAddress(billingServiceAddress, billingServicePort)
                .usePlaintext()
                .build();
        billingServiceBlockingStub = BillingServiceGrpc.newBlockingStub(channel);
    }

    public BillingResponse createPatientAccount(String patientId, String name, String email) {
        BillingRequest request = BillingRequest.newBuilder()
                .setPatientId(patientId)
                .setName(name)
                .setEmail(email)
                .build();
        log.info("Sending CreatePatientAccount request to Billing Service for patientId: {}", patientId);
        BillingResponse response = billingServiceBlockingStub.createBillingAccount(request);
        log.info("Received CreatePatientAccount response from Billing Service for patientId: {}", patientId);
        return response;
    }
}

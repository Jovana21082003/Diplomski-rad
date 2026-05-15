package rs.ac.uns.ftn.springsecurityexample.service;

import rs.ac.uns.ftn.springsecurityexample.dto.CancelOperationRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.CreateOperationRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.OperationAdvancePaymentRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.OperationResponse;

import java.util.List;

public interface OperationManagementService {
    OperationResponse create(CreateOperationRequest request);
    OperationResponse confirmAdvancePayment(Long operationId, OperationAdvancePaymentRequest request);
    OperationResponse confirmOperation(Long operationId);
    OperationResponse cancel(Long operationId, CancelOperationRequest request);
    List<OperationResponse> findAllForUser(String username);
    OperationResponse findById(Long operationId);
}

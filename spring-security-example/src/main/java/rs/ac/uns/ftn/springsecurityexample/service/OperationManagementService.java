package rs.ac.uns.ftn.springsecurityexample.service;

import rs.ac.uns.ftn.springsecurityexample.dto.CancelOperationRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.CreateOperationReportRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.CreateOperationRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.OperationAdvancePaymentRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.OperationResponse;
import rs.ac.uns.ftn.springsecurityexample.dto.PatientResponse;

import java.util.List;

public interface OperationManagementService {
    OperationResponse create(CreateOperationRequest request);
    OperationResponse confirmAdvancePayment(Long operationId, OperationAdvancePaymentRequest request);
    OperationResponse confirmOperation(Long operationId);
    OperationResponse cancel(Long operationId, CancelOperationRequest request);
    List<OperationResponse> findAllForUser(String username);
    OperationResponse findById(Long operationId, String username);
    PatientResponse addReport(Long operationId, CreateOperationReportRequest request, String username);
}

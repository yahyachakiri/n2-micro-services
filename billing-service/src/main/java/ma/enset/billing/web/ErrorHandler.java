package ma.enset.billing.web;

import feign.FeignException;
import ma.enset.billing.service.BillNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ErrorHandler {

    @ExceptionHandler
    public ProblemDetail billNotFound(BillNotFoundException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler
    public ProblemDetail customerOrProductNotFound(FeignException.NotFound e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Client ou produit introuvable");
    }

    @ExceptionHandler
    public ProblemDetail serviceUnavailable(FeignException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
                "customer-service ou inventory-service ne répond pas");
    }
}

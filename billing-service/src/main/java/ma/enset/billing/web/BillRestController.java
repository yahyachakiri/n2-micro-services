package ma.enset.billing.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.enset.billing.dto.BillDetails;
import ma.enset.billing.dto.BillRequest;
import ma.enset.billing.dto.BillSummary;
import ma.enset.billing.service.BillingService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/bills")
@RequiredArgsConstructor
public class BillRestController {

    private final BillingService service;

    @GetMapping
    public List<BillSummary> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public BillDetails get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BillDetails create(@Valid @RequestBody BillRequest request) {
        return service.create(request);
    }
}

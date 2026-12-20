package com.example.InvoiceVerify.controller;

import com.example.InvoiceVerify.model.Invoice;
import com.example.InvoiceVerify.repo.InvoiceRepository;
import com.example.InvoiceVerify.service.AiExtractionService;
import com.example.InvoiceVerify.service.InvoiceValidator;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {
    private final AiExtractionService aiService;
    private final InvoiceValidator validator;
    private final InvoiceRepository repository;

    public InvoiceController(AiExtractionService aiService,
                             InvoiceValidator validator,
                             InvoiceRepository repository) {
        this.aiService = aiService;
        this.validator = validator;
        this.repository = repository;
    }

    @PostMapping("/upload")
    public ResponseEntity<?> upload(@RequestParam("file")MultipartFile file){
        try{
            String type = file.getContentType();
            boolean ok = type != null
                    && (type.equals("application/pdf") || type.startsWith("image/"));
            if (!ok) {
                return ResponseEntity.badRequest().body("Please upload a PDF or an image");
            }

            Invoice invoice = aiService.extract(file.getBytes(), type);

            List<String> problems = validator.validate(invoice);
            boolean duplicate = false;

            String vendor = invoice.getVendorName();
            String number = invoice.getInvoiceNumber();

            if (vendor != null && number != null
                    && repository.existsByVendorNameIgnoreCaseAndInvoiceNumberIgnoreCase(vendor, number)) {
                problems.add("DUPLICATE: this vendor and invoice number were already uploaded");
                duplicate = true;
            } else if (vendor != null && invoice.getTotal() != null && invoice.getInvoiceDate() != null
                    && repository.existsByVendorNameIgnoreCaseAndTotalAndInvoiceDate(
                    vendor, invoice.getTotal(), invoice.getInvoiceDate())) {
                problems.add("Possible duplicate: same vendor, total and date as an earlier invoice");
            }

            invoice.setProblems(problems);

            if (duplicate) {
                invoice.setStatus("DO_NOT_PAY");
            } else if (problems.isEmpty()) {
                invoice.setStatus("SAFE");
            } else {
                invoice.setStatus("REVIEW");
            }

            repository.save(invoice);

            return ResponseEntity.ok(invoice);

        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body("Could not read invoice: " + e.getMessage());
        }
        }

    @PostMapping("/{id}/approve")
    public ResponseEntity<?> approve(@PathVariable Long id) {
        return decide(id, "APPROVED");
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<?> reject(@PathVariable Long id) {
        return decide(id, "REJECTED");
    }

    private ResponseEntity<?> decide(Long id, String newStatus) {
        Invoice invoice = repository.findById(id).orElse(null);
        if (invoice == null) {
            return ResponseEntity.notFound().build();
        }
        if ("DO_NOT_PAY".equals(invoice.getStatus()) && newStatus.equals("APPROVED")) {
            return ResponseEntity.badRequest().body("A duplicate invoice cannot be approved");
        }
        invoice.setStatus(newStatus);
        repository.save(invoice);
        return ResponseEntity.ok(invoice);
    }
}


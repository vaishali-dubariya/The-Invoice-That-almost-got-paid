package com.example.InvoiceVerify.repo;

import com.example.InvoiceVerify.model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceRepository extends JpaRepository<Invoice,Long> {
    boolean existsByVendorNameIgnoreCaseAndInvoiceNumberIgnoreCase(
            String vendorName, String invoiceNumber);

    boolean existsByVendorNameIgnoreCaseAndTotalAndInvoiceDate(
            String vendorName, Double total, String invoiceDate);
}

package com.jaehjunior.finance_ledger_service.service;

import com.jaehjunior.finance_ledger_service.entity.Invoice;
import com.jaehjunior.finance_ledger_service.entity.Payment;
import com.jaehjunior.finance_ledger_service.exception.ResourceNotFoundException;
import com.jaehjunior.finance_ledger_service.repository.PaymentRepository;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.HtmlUtils;

import java.io.ByteArrayOutputStream;
import java.math.RoundingMode;

@Service
public class PaymentReceiptService {

    private final PaymentRepository paymentRepository;

    public PaymentReceiptService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Transactional(readOnly = true)
    public byte[] generateReceipt(Long paymentId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payment not found with ID: " + paymentId
                ));

        Invoice invoice = payment.getInvoice();

        String amount = payment.getAmount()
                .setScale(2, RoundingMode.HALF_UP)
                .toPlainString();

        String html = """
                <!DOCTYPE html>
                <html xmlns="http://www.w3.org/1999/xhtml">
                <head>
                    <meta charset="UTF-8" />
                    <style>
                        @page {
                            size: A4;
                            margin: 25mm;
                        }
                        body {
                            font-family: sans-serif;
                            color: #172b4d;
                            font-size: 12pt;
                        }
                        h1 {
                            color: #163b65;
                            font-size: 24pt;
                        }
                        .subtitle {
                            color: #555555;
                            margin-bottom: 24px;
                        }
                        table {
                            width: 100%%;
                            border-collapse: collapse;
                        }
                        td {
                            border-bottom: 1px solid #dddddd;
                            padding: 12px 8px;
                        }
                        .label {
                            font-weight: bold;
                            width: 40%%;
                        }
                        .footer {
                            margin-top: 30px;
                            color: #666666;
                            font-size: 10pt;
                        }
                    </style>
                </head>
                <body>
                    <h1>School Fee Payment Receipt</h1>
                    <p class="subtitle">Finance Ledger Service</p>
                    <table>
                        <tr><td class="label">Payment reference</td><td>%s</td></tr>
                        <tr><td class="label">Student name</td><td>%s</td></tr>
                        <tr><td class="label">Invoice number</td><td>%s</td></tr>
                        <tr><td class="label">Amount paid</td><td>NGN %s</td></tr>
                        <tr><td class="label">Payment date</td><td>%s</td></tr>
                        <tr><td class="label">Payment method</td><td>%s</td></tr>
                    </table>
                    <p class="footer">This is a computer-generated payment receipt.</p>
                </body>
                </html>
                """.formatted(
                escape(payment.getPaymentReference()),
                escape(invoice.getCustomerName()),
                escape(invoice.getInvoiceNumber()),
                amount,
                payment.getPaymentDate(),
                payment.getPaymentMethod()
        );

        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.withHtmlContent(html, null);
            builder.toStream(output);
            builder.run();
            return output.toByteArray();
        } catch (Exception ex) {
            throw new IllegalStateException(
                    "Could not generate payment receipt.", ex
            );
        }
    }

    private String escape(String value) {
        return HtmlUtils.htmlEscape(value == null ? "" : value);
    }
}
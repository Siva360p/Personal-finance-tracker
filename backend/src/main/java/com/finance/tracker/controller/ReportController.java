package com.finance.tracker.controller;

import com.finance.tracker.dto.MonthlyReport;
import com.finance.tracker.service.PdfReportService;
import com.finance.tracker.service.ReportService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final ReportService reportService;
    private final PdfReportService pdfReportService;

    public ReportController(ReportService reportService, PdfReportService pdfReportService) {
        this.reportService = reportService;
        this.pdfReportService = pdfReportService;
    }

    @GetMapping("/monthly")
    public MonthlyReport monthly(@RequestParam int year, @RequestParam int month) {
        return reportService.monthlyReport(year, month);
    }

    @GetMapping("/monthly/pdf")
    public ResponseEntity<byte[]> monthlyPdf(@RequestParam int year, @RequestParam int month) {
        byte[] pdf = pdfReportService.buildMonthlyPdf(reportService.monthlyReport(year, month));
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename("finance-report-" + year + "-" + month + ".pdf")
                        .build()
                        .toString())
                .body(pdf);
    }
}

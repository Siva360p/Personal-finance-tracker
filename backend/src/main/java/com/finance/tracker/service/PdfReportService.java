package com.finance.tracker.service;

import com.finance.tracker.dto.BudgetAlert;
import com.finance.tracker.dto.CategoryTotal;
import com.finance.tracker.dto.MonthlyReport;
import com.finance.tracker.model.Transaction;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Month;

@Service
public class PdfReportService {
    public byte[] buildMonthlyPdf(MonthlyReport report) {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            Document document = new Document();
            PdfWriter.getInstance(document, outputStream);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13);

            document.add(new Paragraph("Personal Finance Monthly Report", titleFont));
            document.add(new Paragraph(Month.of(report.month()) + " " + report.year()));
            document.add(new Paragraph(" "));

            document.add(summaryTable(report));
            document.add(new Paragraph(" "));

            document.add(new Paragraph("Expense Categories", sectionFont));
            document.add(categoryTable(report.expenseByCategory()));
            document.add(new Paragraph(" "));

            document.add(new Paragraph("Budget Alerts", sectionFont));
            document.add(alertTable(report));
            document.add(new Paragraph(" "));

            document.add(new Paragraph("Transactions", sectionFont));
            document.add(transactionTable(report));

            document.close();
            return outputStream.toByteArray();
        } catch (DocumentException exception) {
            throw new IllegalStateException("Unable to generate PDF report", exception);
        }
    }

    private PdfPTable summaryTable(MonthlyReport report) {
        PdfPTable table = table(2);
        addHeader(table, "Metric");
        addHeader(table, "Amount");
        addRow(table, "Total income", money(report.totalIncome()));
        addRow(table, "Total expense", money(report.totalExpense()));
        addRow(table, "Net savings", money(report.netSavings()));
        return table;
    }

    private PdfPTable categoryTable(Iterable<CategoryTotal> totals) {
        PdfPTable table = table(2);
        addHeader(table, "Category");
        addHeader(table, "Total");
        totals.forEach(total -> addRow(table, total.category(), money(total.total())));
        return table;
    }

    private PdfPTable alertTable(MonthlyReport report) {
        PdfPTable table = table(5);
        addHeader(table, "Category");
        addHeader(table, "Limit");
        addHeader(table, "Spent");
        addHeader(table, "Remaining");
        addHeader(table, "Usage");
        for (BudgetAlert alert : report.budgetAlerts()) {
            addRow(table, alert.category(), money(alert.limitAmount()), money(alert.spentAmount()),
                    money(alert.remainingAmount()), alert.usagePercent() + "%");
        }
        return table;
    }

    private PdfPTable transactionTable(MonthlyReport report) {
        PdfPTable table = table(5);
        addHeader(table, "Date");
        addHeader(table, "Type");
        addHeader(table, "Category");
        addHeader(table, "Amount");
        addHeader(table, "Description");
        for (Transaction transaction : report.transactions()) {
            addRow(table,
                    transaction.getTransactionDate().toString(),
                    transaction.getType().name(),
                    transaction.getCategory(),
                    money(transaction.getAmount()),
                    transaction.getDescription() == null ? "" : transaction.getDescription());
        }
        return table;
    }

    private PdfPTable table(int columns) {
        PdfPTable table = new PdfPTable(columns);
        table.setWidthPercentage(100);
        return table;
    }

    private void addHeader(PdfPTable table, String value) {
        PdfPCell cell = new PdfPCell(new Phrase(value));
        cell.setBackgroundColor(new Color(230, 236, 245));
        cell.setPadding(6);
        table.addCell(cell);
    }

    private void addRow(PdfPTable table, String... values) {
        for (String value : values) {
            PdfPCell cell = new PdfPCell(new Phrase(value));
            cell.setPadding(5);
            table.addCell(cell);
        }
    }

    private String money(BigDecimal value) {
        return "$" + value.setScale(2, RoundingMode.HALF_UP);
    }
}

package com.cloudledger.service;

import com.cloudledger.dto.Dto.BudgetStatus;
import com.cloudledger.dto.Dto.Summary;
import com.cloudledger.entity.MonthlyReport;
import com.cloudledger.entity.Transaction;
import com.cloudledger.entity.User;
import com.cloudledger.exception.ApiException;
import com.cloudledger.repository.ReportRepository;
import com.cloudledger.repository.TransactionRepository;
import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

@Service
public class ReportService {
    private final DashboardService dashboard;
    private final BudgetService budgets;
    private final TransactionRepository txns;
    private final ReportRepository reports;
    private final EmailService email;

    public ReportService(DashboardService dashboard, BudgetService budgets, TransactionRepository txns,
                         ReportRepository reports, EmailService email) {
        this.dashboard = dashboard;
        this.budgets = budgets;
        this.txns = txns;
        this.reports = reports;
        this.email = email;
    }

    @Transactional(readOnly = true)
    public byte[] pdf(User u, YearMonth m) {
        try {
            Summary s = dashboard.summary(u, m);
            Font title = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
            Font bold = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document doc = new Document(PageSize.A4, 40, 40, 40, 40);
            PdfWriter.getInstance(doc, out);
            doc.open();
            doc.add(new Paragraph("CloudLedger - Monthly Financial Report", title));
            doc.add(new Paragraph("Month: " + m + "     User: " + u.getFullName() + " (" + u.getEmail() + ")"));
            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Summary", bold));
            PdfPTable t1 = new PdfPTable(2);
            row(t1, "Total income", "Rs. " + s.income());
            row(t1, "Total expense", "Rs. " + s.expense());
            row(t1, "Net savings", "Rs. " + s.savings());
            row(t1, "Savings rate", s.savingsRate() + " %");
            doc.add(t1);
            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Category-wise spending", bold));
            PdfPTable t2 = new PdfPTable(2);
            row(t2, "Category", "Amount (Rs.)");
            for (Map<String, Object> c : dashboard.byCategory(u, m)) {
                row(t2, String.valueOf(c.get("category")), String.valueOf(c.get("amount")));
            }
            doc.add(t2);
            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Budget status", bold));
            PdfPTable t3 = new PdfPTable(4);
            t3.addCell("Category");
            t3.addCell("Limit");
            t3.addCell("Spent");
            t3.addCell("Used %");
            for (BudgetStatus b : budgets.status(u, m)) {
                t3.addCell(b.category());
                t3.addCell(b.limit().toString());
                t3.addCell(b.spent().toString());
                t3.addCell(b.percent() + (b.percent() >= 100 ? " (EXCEEDED)" : ""));
            }
            doc.add(t3);
            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not create the PDF report.");
        }
    }

    @Transactional(readOnly = true)
    public byte[] excel(User u, YearMonth m) {
        try (XSSFWorkbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Summary s = dashboard.summary(u, m);
            Sheet sum = wb.createSheet("Summary");
            String[][] rows = {{"Month", m.toString()}, {"Total income", s.income().toString()},
                    {"Total expense", s.expense().toString()}, {"Net savings", s.savings().toString()},
                    {"Savings rate %", String.valueOf(s.savingsRate())}};
            for (int i = 0; i < rows.length; i++) {
                Row r = sum.createRow(i);
                r.createCell(0).setCellValue(rows[i][0]);
                r.createCell(1).setCellValue(rows[i][1]);
            }
            Sheet sh = wb.createSheet("Transactions");
            Row h = sh.createRow(0);
            String[] head = {"Date", "Type", "Category", "Amount", "Description"};
            for (int i = 0; i < head.length; i++) {
                h.createCell(i).setCellValue(head[i]);
            }
            List<Transaction> list = txns.findByUserIdAndTxnDateBetweenOrderByTxnDateDescIdDesc(
                    u.getId(), m.atDay(1), m.atEndOfMonth());
            int n = 1;
            for (Transaction t : list) {
                Row r = sh.createRow(n++);
                r.createCell(0).setCellValue(t.getTxnDate().toString());
                r.createCell(1).setCellValue(t.getType());
                r.createCell(2).setCellValue(t.getCategory().getName());
                r.createCell(3).setCellValue(t.getAmount().doubleValue());
                r.createCell(4).setCellValue(t.getDescription() == null ? "" : t.getDescription());
            }
            wb.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not create the Excel report.");
        }
    }

    /** Builds both files, e-mails them and stores a record in monthly_reports. */
    @Transactional
    public boolean generateAndEmail(User u, YearMonth m) {
        Summary s = dashboard.summary(u, m);
        boolean sent = email.sendWithAttachments(u.getEmail(), "CloudLedger report for " + m,
                "Hello " + u.getFullName() + ", your monthly report for " + m + " is attached.",
                Map.of("CloudLedger-" + m + ".pdf", pdf(u, m), "CloudLedger-" + m + ".xlsx", excel(u, m)));
        MonthlyReport r = new MonthlyReport();
        r.setUser(u);
        r.setMonthYear(m.toString());
        r.setTotalIncome(s.income());
        r.setTotalExpense(s.expense());
        r.setSavingsRate(s.savingsRate());
        r.setEmailed(sent);
        reports.save(r);
        return sent;
    }

    private static void row(PdfPTable t, String a, String b) {
        t.addCell(a);
        t.addCell(b);
    }
}

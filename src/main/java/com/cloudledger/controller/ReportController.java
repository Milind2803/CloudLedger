package com.cloudledger.controller;

import com.cloudledger.entity.User;
import com.cloudledger.security.CurrentUser;
import com.cloudledger.service.ReportService;
import com.cloudledger.util.DateUtil;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final ReportService service;
    private final CurrentUser current;

    public ReportController(ReportService service, CurrentUser current) {
        this.service = service;
        this.current = current;
    }

    @GetMapping("/{month}/pdf")
    public ResponseEntity<byte[]> pdf(@PathVariable String month) {
        YearMonth m = DateUtil.month(month);
        User u = current.get();
        return file(service.pdf(u, m), "CloudLedger-" + m + ".pdf", MediaType.APPLICATION_PDF);
    }

    @GetMapping("/{month}/excel")
    public ResponseEntity<byte[]> excel(@PathVariable String month) {
        YearMonth m = DateUtil.month(month);
        User u = current.get();
        return file(service.excel(u, m), "CloudLedger-" + m + ".xlsx",
                MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
    }

    @PostMapping("/{month}/email")
    public Map<String, Object> email(@PathVariable String month) {
        boolean sent = service.generateAndEmail(current.get(), DateUtil.month(month));
        return Map.of("emailed", sent,
                "message", sent ? "Report sent to your e-mail." : "Report saved, but e-mail is disabled or failed.");
    }

    private ResponseEntity<byte[]> file(byte[] data, String name, MediaType type) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + name + "\"")
                .contentType(type).body(data);
    }
}

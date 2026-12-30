package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Controllers;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.AdminContentReportDetailsDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.ContentReportDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.PageResponse;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.ReportDecisionDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.ReportStatus;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service.ContentReportService;

@RestController
@RequestMapping("/api/admin/content-reports")
public class AdminContentReportController {
    private static final int MAX_PAGE_SIZE = 100;

    private final ContentReportService reportService;

    public AdminContentReportController(ContentReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping
    public PageResponse<ContentReportDTO> list(
            @RequestParam(required = false) ReportStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), MAX_PAGE_SIZE));

        return reportService.listAll(status, pageable);
    }

    @GetMapping("/{reportId}")
    public AdminContentReportDetailsDTO getDetails(
            @PathVariable Long reportId) {
        return reportService.getAdminDetails(reportId);
    }

    @PatchMapping("/{reportId}/decision")
    public ContentReportDTO decide(
            @PathVariable Long reportId,
            @Valid @RequestBody ReportDecisionDTO request,
            Authentication authentication) {
        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Login is required to decide reports.");
        }

        return reportService.decide(
                authentication.getName(),
                reportId,
                request);
    }
}
package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Controllers;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.ContentReportCreateDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.ContentReportDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.PageResponse;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service.ContentReportService;

@RestController
@RequestMapping("/api/content-reports")
public class ContentReportController {
    private static final int MAX_PAGE_SIZE = 100;

    private final ContentReportService reportService;

    public ContentReportController(ContentReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping
    public ResponseEntity<ContentReportDTO> create(
            @Valid @RequestBody ContentReportCreateDTO request,
            Authentication authentication) {
        ContentReportDTO report = reportService.create(
                authenticatedUsername(authentication), request);

        return ResponseEntity.status(HttpStatus.CREATED).body(report);
    }

    @GetMapping
    public PageResponse<ContentReportDTO> listOwn(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {
        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), MAX_PAGE_SIZE));

        return reportService.listOwn(
                authenticatedUsername(authentication), pageable);
    }

    @PostMapping("/{reportId}/withdraw")
    public ContentReportDTO withdraw(
            @PathVariable Long reportId,
            Authentication authentication) {
        return reportService.withdraw(
                authenticatedUsername(authentication), reportId);
    }

    private String authenticatedUsername(Authentication authentication) {
        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Login is required to report content.");
        }

        return authentication.getName();
    }
}
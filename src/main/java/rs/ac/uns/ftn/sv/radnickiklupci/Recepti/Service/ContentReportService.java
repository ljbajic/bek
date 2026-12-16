package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.ContentReportCreateDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.ContentReportDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.PageResponse;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Account;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.ContentReport;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.NotificationType;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.ReportStatus;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.ReportTargetType;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.AccountRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.ContentReportRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.RecipeRepository;

@Service
public class ContentReportService {
    private final ContentReportRepository reportRepository;
    private final AccountRepository accountRepository;
    private final RecipeRepository recipeRepository;
    private final UserNotificationService notificationService;

    public ContentReportService(
            ContentReportRepository reportRepository,
            AccountRepository accountRepository,
            RecipeRepository recipeRepository,
            UserNotificationService notificationService) {
        this.reportRepository = reportRepository;
        this.accountRepository = accountRepository;
        this.recipeRepository = recipeRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public ContentReportDTO create(
            String reporterUsername,
            ContentReportCreateDTO request) {
        validateTarget(request.targetType(), request.targetId());

        Account reporter = findAccount(reporterUsername);

        ContentReport report = new ContentReport();
        report.setTargetType(request.targetType());
        report.setTargetId(request.targetId());
        report.setReason(request.reason().trim());
        report.setReporter(reporter);
        report.setStatus(ReportStatus.NEW);

        ContentReport savedReport = reportRepository.save(report);

        notificationService.notifyAdmins(
                NotificationType.CONTENT_REPORT_CREATED,
                "New content report",
                reporter.getUsername() + " reported " + savedReport.getTargetType()
                        + " #" + savedReport.getTargetId() + ".",
                "CONTENT_REPORT",
                savedReport.getId());

        return ContentReportDTO.from(savedReport);
    }

    @Transactional(readOnly = true)
    public PageResponse<ContentReportDTO> listOwn(
            String username,
            Pageable pageable) {
        Page<ContentReportDTO> reports = reportRepository
                .findByReporter_UsernameOrderByCreatedAtDesc(username, pageable)
                .map(ContentReportDTO::from);

        return PageResponse.from(reports);
    }

    @Transactional
    public ContentReportDTO withdraw(String username, Long reportId) {
        ContentReport report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Report was not found."));

        if (!report.getReporter().getUsername().equals(username)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Report was not found.");
        }

        if (report.getStatus() != ReportStatus.NEW) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only new reports can be withdrawn.");
        }

        report.setStatus(ReportStatus.WITHDRAWN);
        return ContentReportDTO.from(reportRepository.save(report));
    }

    @Transactional(readOnly = true)
    public PageResponse<ContentReportDTO> listAll(
            ReportStatus status,
            Pageable pageable) {
        Page<ContentReport> reports = status == null
                ? reportRepository.findAll(pageable)
                : reportRepository.findByStatusOrderByCreatedAtDesc(
                        status, pageable);

        return PageResponse.from(reports.map(ContentReportDTO::from));
    }

    @Transactional
    public ContentReportDTO decide(
            Long reportId,
            ReportStatus decision) {
        if (decision != ReportStatus.ACCEPTED
                && decision != ReportStatus.REJECTED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Decision must be ACCEPTED or REJECTED.");
        }

        ContentReport report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Report was not found."));

        if (report.getStatus() != ReportStatus.NEW) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only new reports can be decided.");
        }

        report.setStatus(decision);
        ContentReport savedReport = reportRepository.save(report);

        String statusText = decision == ReportStatus.ACCEPTED
                ? "accepted"
                : "rejected";

        notificationService.notifyUser(
                report.getReporter(),
                NotificationType.REPORT_STATUS_CHANGED,
                "Report status updated",
                "Your report #" + report.getId() + " was " + statusText + ".",
                "CONTENT_REPORT",
                report.getId());

        return ContentReportDTO.from(savedReport);
    }

    private void validateTarget(ReportTargetType targetType, Long targetId) {
        if (targetType == ReportTargetType.RECIPE
                && !recipeRepository.existsById(targetId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Recipe was not found.");
        }
    }

    private Account findAccount(String username) {
        return accountRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authenticated account was not found."));
    }
}
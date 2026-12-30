package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.AdminContentReportDetailsDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.ContentReportCreateDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.ContentReportDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.PageResponse;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.ReportDecisionDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Account;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.ContentReport;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.NotificationType;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.ReportStatus;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.ReportTargetType;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Recipe;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.AccountRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.ContentReportRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.RecipeRepository;

@Service
public class ContentReportService {
    private final ContentReportRepository reportRepository;
    private final AccountRepository accountRepository;
    private final RecipeRepository recipeRepository;
    private final RecipeService recipeService;
    private final UserService userService;
    private final UserNotificationService notificationService;

    public ContentReportService(
            ContentReportRepository reportRepository,
            AccountRepository accountRepository,
            RecipeRepository recipeRepository,
            RecipeService recipeService,
            UserService userService,
            UserNotificationService notificationService) {
        this.reportRepository = reportRepository;
        this.accountRepository = accountRepository;
        this.recipeRepository = recipeRepository;
        this.recipeService = recipeService;
        this.userService = userService;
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
                reporter.getUsername() + " reported "
                        + savedReport.getTargetType()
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
        ContentReport report = findReport(reportId);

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
                        status,
                        pageable);

        return PageResponse.from(reports.map(ContentReportDTO::from));
    }

    @Transactional(readOnly = true)
    public AdminContentReportDetailsDTO getAdminDetails(Long reportId) {
        ContentReport report = findReport(reportId);
        String targetUsername = null;
        String targetTitle = null;

        if (report.getTargetType() == ReportTargetType.PHOTO) {
            targetUsername = accountRepository.findById(report.getTargetId())
                    .map(Account::getUsername)
                    .orElse(null);
        } else if (report.getTargetType() == ReportTargetType.RECIPE) {
            targetTitle = recipeRepository.findById(report.getTargetId())
                    .map(Recipe::getTitle)
                    .orElse(null);
        }

        return AdminContentReportDetailsDTO.from(
                report,
                targetUsername,
                targetTitle);
    }

    @Transactional
    public ContentReportDTO decide(
            String adminUsername,
            Long reportId,
            ReportDecisionDTO request) {
        ReportStatus decision = request.status();

        if (decision != ReportStatus.ACCEPTED
                && decision != ReportStatus.REJECTED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Decision must be ACCEPTED or REJECTED.");
        }

        String decisionReason = request.decisionReason() == null
                ? null
                : request.decisionReason().trim();

        if (decision == ReportStatus.REJECTED
                && (decisionReason == null || decisionReason.isBlank())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A reason is required when rejecting a report.");
        }

        ContentReport report = findReport(reportId);

        if (report.getStatus() != ReportStatus.NEW) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only new reports can be decided.");
        }

        Account admin = findAccount(adminUsername);

        if (decision == ReportStatus.ACCEPTED) {
            removeReportedContent(report);
            report.setDecisionReason(null);
        } else {
            report.setDecisionReason(decisionReason);
        }

        report.setStatus(decision);
        report.setResolvedBy(admin);
        report.setResolvedAt(LocalDateTime.now());

        ContentReport savedReport = reportRepository.save(report);
        notifyReporter(savedReport);

        return ContentReportDTO.from(savedReport);
    }

    private void removeReportedContent(ContentReport report) {
        switch (report.getTargetType()) {
            case RECIPE ->
                    recipeService.deleteForModeration(report.getTargetId());
            case PHOTO ->
                    userService.removeProfilePictureByAccountId(
                            report.getTargetId());
            case COMMENT -> throw new ResponseStatusException(
                    HttpStatus.NOT_IMPLEMENTED,
                    "Comment moderation is not implemented yet.");
        }
    }

    private void notifyReporter(ContentReport report) {
        boolean accepted = report.getStatus() == ReportStatus.ACCEPTED;
        String title = accepted
                ? "Report accepted"
                : "Report rejected";

        String message = accepted
                ? "Your report #" + report.getId()
                        + " was accepted. The reported content was removed."
                : "Your report #" + report.getId()
                        + " was rejected. Reason: "
                        + report.getDecisionReason();

        notificationService.notifyUser(
                report.getReporter(),
                NotificationType.REPORT_STATUS_CHANGED,
                title,
                message,
                "CONTENT_REPORT",
                report.getId());
    }

    private void validateTarget(ReportTargetType targetType, Long targetId) {
        switch (targetType) {
            case RECIPE -> {
                if (!recipeRepository.existsById(targetId)) {
                    throw new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Recipe was not found.");
                }
            }
            case PHOTO -> {
                if (!accountRepository.existsById(targetId)) {
                    throw new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "User was not found.");
                }
            }
            case COMMENT -> throw new ResponseStatusException(
                    HttpStatus.NOT_IMPLEMENTED,
                    "Comment reports are not supported yet.");
        }
    }

    private ContentReport findReport(Long reportId) {
        return reportRepository.findById(reportId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Report was not found."));
    }

    private Account findAccount(String username) {
        return accountRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authenticated account was not found."));
    }
}
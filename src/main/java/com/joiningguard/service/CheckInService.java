package com.joiningguard.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.joiningguard.entity.CheckIn;
import com.joiningguard.entity.Placement;
import com.joiningguard.repository.CheckInRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class CheckInService {
    private final CheckInRepository repository;
    private final RiskAnalysisService riskAnalysis;

    public void createPlan(Placement p) {
        if (!p.isConsentGiven()) return;
        long days = ChronoUnit.DAYS.between(p.getOfferDate(), p.getJoiningDate());
        add(p, "RESIGNATION", p.getOfferDate().plusDays(3));
        add(p, "NOTICE_PERIOD", p.getOfferDate().plusDays(days / 2));
        add(p, "PRE_JOINING", p.getJoiningDate().minusDays(7));
    }

    private void add(Placement p, String stage, LocalDate date) {
        if (date.isBefore(LocalDate.now()) || !date.isBefore(p.getJoiningDate())) return;
        CheckIn checkIn = new CheckIn();
        checkIn.setPlacement(p);
        checkIn.setStage(stage);
        checkIn.setScheduledDate(date);
        repository.save(checkIn);
    }

    public List<CheckIn> findByPlacement(Long placementId) {
        return repository.findByPlacementIdOrderByScheduledDate(placementId);
    }

    @Transactional
    public int sendDue(LocalDate date) {
        List<CheckIn> due = repository
                .findByStatusAndScheduledDateLessThanEqual(CheckIn.Status.PENDING, date);
        for (CheckIn c : due) {
            c.setStatus(CheckIn.Status.SENT); // mock send
            log.info("Mock check-in {} sent: {}", c.getId(), c.getStage());
        }
        return due.size();
    }

    @Scheduled(cron = "0 0 9 * * *")
    @Transactional
    public void sendDaily() {
        sendDue(LocalDate.now());
    }

    @Transactional
    public CheckIn reply(Long id, String text) {
        CheckIn c = repository.findById(id).orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND, "Check-in not found"));
            if (c.getStatus() != CheckIn.Status.SENT) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Check-in is not awaiting a reply");
            }
            RiskRules.Result result = riskAnalysis.assess(text);
            c.setReplyText(text);
            c.setRiskLevel(result.level());
            c.setRiskReason(result.reason());
            c.setStatus(CheckIn.Status.REPLIED);
            return c;
    }

    public record Alert(Long placementId, String candidate, String level, String reason, String reply) {}

    public void cancelOpen(Long placementId) {
        repository.findByPlacementIdAndStatusIn(placementId,
                List.of(CheckIn.Status.PENDING, CheckIn.Status.SENT))
                .forEach(c -> c.setStatus(CheckIn.Status.CANCELLED));
    }

    @Transactional(readOnly = true)
    public List<Alert> alerts() {
        return repository.findByRiskLevelInAndPlacementStatus(
                List.of("ATTENTION", "URGENT"), Placement.Status.OFFER_ACCEPTED)
                .stream()
                .map(c -> new Alert(c.getPlacement().getId(), c.getPlacement().getCandidateName(),
                        c.getRiskLevel(), c.getRiskReason(), c.getReplyText()))
                .toList();
    }
}
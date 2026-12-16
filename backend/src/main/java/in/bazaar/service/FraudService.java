package in.bazaar.service;

import in.bazaar.domain.FraudEvent;
import in.bazaar.domain.FraudScore;
import in.bazaar.repo.FraudEventRepository;
import in.bazaar.repo.FraudScoreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class FraudService {
    private final FraudEventRepository fraudEventRepository;
    private final FraudScoreRepository fraudScoreRepository;

    public FraudService(FraudEventRepository fraudEventRepository, FraudScoreRepository fraudScoreRepository) {
        this.fraudEventRepository = fraudEventRepository;
        this.fraudScoreRepository = fraudScoreRepository;
    }

    public FraudScore assessRisk(String subjectType, Long subjectId, Map<String, Object> signals) {
        int score = 0;
        List<String> signalList = new java.util.ArrayList<>();

        Integer duplicateImages = ((Number) signals.getOrDefault("duplicateImageMatchCount", 0)).intValue();
        if (duplicateImages > 0) {
            score += Math.min(25, 10 * duplicateImages);
            signalList.add("duplicate_or_reused_images");
        }

        Integer violations = ((Number) signals.getOrDefault("recentPolicyViolations", 0)).intValue();
        if (violations > 0) {
            score += Math.min(30, 15 * violations);
            signalList.add("recent_policy_violations");
        }

        Integer reports = ((Number) signals.getOrDefault("independentReports", 0)).intValue();
        if (reports > 0) {
            score += Math.min(30, 10 * reports);
            signalList.add("independent_user_reports");
        }

        Double askingPrice = signals.get("askingPriceInr") != null ? ((Number) signals.get("askingPriceInr")).doubleValue() : null;
        Double medianPrice = signals.get("categoryMedianAskingPriceInr") != null ? ((Number) signals.get("categoryMedianAskingPriceInr")).doubleValue() : null;
        if (askingPrice != null && medianPrice != null && medianPrice > 0) {
            double ratio = askingPrice / medianPrice;
            if (ratio < 0.35) {
                score += 15;
                signalList.add("price_far_below_category_median");
            }
        }

        score = Math.min(score, 100);
        String level = score < 25 ? "LOW" : score < 50 ? "MEDIUM" : "HIGH";

        FraudScore fs = fraudScoreRepository.findBySubjectTypeAndSubjectId(subjectType, subjectId);
        if (fs == null) {
            fs = new FraudScore();
            fs.subjectType = subjectType;
            fs.subjectId = subjectId;
        }
        fs.score = BigDecimal.valueOf(score);
        fs.riskLevel = level;
        fs.calculatedAt = Instant.now();
        fraudScoreRepository.save(fs);

        FraudEvent event = new FraudEvent();
        event.subjectType = subjectType;
        event.subjectId = subjectId;
        event.signalType = "composite_assessment";
        event.score = BigDecimal.valueOf(score);
        event.evidenceJson = new com.fasterxml.jackson.databind.ObjectMapper().valueToTree(signals).toString();
        event.createdAt = Instant.now();
        fraudEventRepository.save(event);

        return fs;
    }

    public FraudScore getFraudScore(String subjectType, Long subjectId) {
        return fraudScoreRepository.findBySubjectTypeAndSubjectId(subjectType, subjectId);
    }

    public List<FraudEvent> getFraudEvents(String subjectType, Long subjectId) {
        return fraudEventRepository.findBySubjectTypeAndSubjectIdOrderByCreatedAtDesc(subjectType, subjectId);
    }
}
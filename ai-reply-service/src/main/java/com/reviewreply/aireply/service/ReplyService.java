package com.reviewreply.aireply.service;

import com.reviewreply.aireply.client.BusinessServiceClient;
import com.reviewreply.aireply.client.ReviewServiceClient;
import com.reviewreply.aireply.client.dto.BusinessDetailsDto;
import com.reviewreply.aireply.client.dto.ReviewDetailsDto;
import com.reviewreply.aireply.dto.AdjustToneRequest;
import com.reviewreply.aireply.dto.AutoReplyRequest;
import com.reviewreply.aireply.dto.EditReplyRequest;
import com.reviewreply.aireply.dto.GenerateReplyRequest;
import com.reviewreply.aireply.dto.ReplyResponse;
import com.reviewreply.aireply.dto.ReplyStatsResponse;
import com.reviewreply.aireply.dto.SaveReplyRequest;
import com.reviewreply.aireply.entity.Reply;
import com.reviewreply.aireply.repository.ReplyRepository;
import com.reviewreply.common.dto.PageResponse;
import com.reviewreply.common.enums.BrandTone;
import com.reviewreply.common.enums.ReplyStatus;
import com.reviewreply.common.exception.BusinessException;
import com.reviewreply.common.exception.ResourceNotFoundException;
import com.reviewreply.common.util.PageMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReplyService {

    private final ReplyRepository replyRepository;
    private final BusinessServiceClient businessServiceClient;
    private final ReviewServiceClient reviewServiceClient;
    private final PromptBuilderService promptBuilderService;
    private final AiReplyGenerator aiReplyGenerator;

    public ReplyService(ReplyRepository replyRepository,
                        BusinessServiceClient businessServiceClient,
                        ReviewServiceClient reviewServiceClient,
                        PromptBuilderService promptBuilderService,
                        AiReplyGenerator aiReplyGenerator) {
        this.replyRepository = replyRepository;
        this.businessServiceClient = businessServiceClient;
        this.reviewServiceClient = reviewServiceClient;
        this.promptBuilderService = promptBuilderService;
        this.aiReplyGenerator = aiReplyGenerator;
    }

    @Transactional
    public ReplyResponse generateReply(GenerateReplyRequest request, String username) {
        ReviewDetailsDto review = reviewServiceClient.getReviewById(request.getReviewId());
        BusinessDetailsDto business = businessServiceClient.getBusinessById(review.getBusinessId());
        BrandTone tone = resolveTone(request.getTone(), business.getBrandTone());
        String language = resolveLanguage(request.getLanguage());

        String prompt = buildPrompt(business, review, tone, language);
        String replyText = aiReplyGenerator.generateReply(prompt);

        Reply reply = new Reply();
        reply.setReviewId(review.getId());
        reply.setBusinessId(review.getBusinessId());
        reply.setReplyText(replyText);
        reply.setStatus(ReplyStatus.GENERATED);
        reply.setTone(tone);
        reply.setLanguage(language);
        reply.setAutoReply(false);
        reply.setGeneratedBy(username);

        return ReplyResponse.fromEntity(replyRepository.save(reply));
    }

    @Transactional
    public ReplyResponse regenerateReply(Long replyId, String username) {
        Reply existing = findReplyOrThrow(replyId);
        ReviewDetailsDto review = reviewServiceClient.getReviewById(existing.getReviewId());
        BusinessDetailsDto business = businessServiceClient.getBusinessById(existing.getBusinessId());

        String prompt = buildPrompt(business, review, existing.getTone(), existing.getLanguage());
        String replyText = aiReplyGenerator.generateReply(prompt);

        existing.setReplyText(replyText);
        existing.setStatus(ReplyStatus.GENERATED);
        existing.setGeneratedBy(username);
        existing.setApprovedBy(null);

        return ReplyResponse.fromEntity(replyRepository.save(existing));
    }

    @Transactional
    public ReplyResponse adjustTone(Long replyId, AdjustToneRequest request, String username) {
        Reply existing = findReplyOrThrow(replyId);
        ReviewDetailsDto review = reviewServiceClient.getReviewById(existing.getReviewId());
        BusinessDetailsDto business = businessServiceClient.getBusinessById(existing.getBusinessId());

        String prompt = buildPrompt(business, review, request.getTone(), existing.getLanguage());
        String replyText = aiReplyGenerator.generateReply(prompt);

        existing.setReplyText(replyText);
        existing.setTone(request.getTone());
        existing.setStatus(ReplyStatus.GENERATED);
        existing.setGeneratedBy(username);
        existing.setApprovedBy(null);

        return ReplyResponse.fromEntity(replyRepository.save(existing));
    }

    @Transactional
    public ReplyResponse saveReply(SaveReplyRequest request, String username) {
        Reply reply = new Reply();
        reply.setReviewId(request.getReviewId());
        reply.setBusinessId(request.getBusinessId());
        reply.setReplyText(request.getReplyText());
        reply.setStatus(ReplyStatus.GENERATED);
        reply.setTone(request.getTone());
        reply.setLanguage(request.getLanguage());
        reply.setAutoReply(request.isAutoReply());
        reply.setGeneratedBy(username);

        return ReplyResponse.fromEntity(replyRepository.save(reply));
    }

    @Transactional
    public ReplyResponse editReply(Long replyId, EditReplyRequest request) {
        Reply reply = findReplyOrThrow(replyId);
        if (reply.getStatus() == ReplyStatus.POSTED) {
            throw new BusinessException("Cannot edit a reply that has already been posted");
        }
        reply.setReplyText(request.getReplyText());
        return ReplyResponse.fromEntity(replyRepository.save(reply));
    }

    @Transactional
    public ReplyResponse approveReply(Long replyId, String username) {
        Reply reply = findReplyOrThrow(replyId);
        reply.setStatus(ReplyStatus.APPROVED);
        reply.setApprovedBy(username);
        return ReplyResponse.fromEntity(replyRepository.save(reply));
    }

    @Transactional
    public ReplyResponse rejectReply(Long replyId) {
        Reply reply = findReplyOrThrow(replyId);
        reply.setStatus(ReplyStatus.REJECTED);
        reply.setApprovedBy(null);
        return ReplyResponse.fromEntity(replyRepository.save(reply));
    }

    @Transactional
    public ReplyResponse autoReply(AutoReplyRequest request, String username) {
        GenerateReplyRequest generateRequest = new GenerateReplyRequest();
        generateRequest.setReviewId(request.getReviewId());
        generateRequest.setLanguage(request.getLanguage());

        ReplyResponse generated = generateReply(generateRequest, username);
        Reply reply = findReplyOrThrow(generated.getId());
        reply.setAutoReply(true);
        reply.setStatus(ReplyStatus.APPROVED);
        reply.setApprovedBy(username);

        return ReplyResponse.fromEntity(replyRepository.save(reply));
    }

    @Transactional(readOnly = true)
    public ReplyResponse getReplyById(Long replyId) {
        return ReplyResponse.fromEntity(findReplyOrThrow(replyId));
    }

    @Transactional(readOnly = true)
    public PageResponse<ReplyResponse> getReplyHistory(Long businessId, Long reviewId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Reply> replies;
        if (businessId != null) {
            replies = replyRepository.findByBusinessIdOrderByCreatedAtDesc(businessId, pageable);
        } else if (reviewId != null) {
            replies = replyRepository.findByReviewIdOrderByCreatedAtDesc(reviewId, pageable);
        } else {
            replies = replyRepository.findAll(pageable);
        }
        return PageMapper.toPageResponse(replies, ReplyResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public ReplyStatsResponse getStats() {
        return new ReplyStatsResponse(replyRepository.count());
    }

    private Reply findReplyOrThrow(Long replyId) {
        return replyRepository.findById(replyId)
                .orElseThrow(() -> new ResourceNotFoundException("Reply not found with id: " + replyId));
    }

    private String buildPrompt(BusinessDetailsDto business,
                               ReviewDetailsDto review,
                               BrandTone tone,
                               String language) {
        int rating = review.getRating() != null ? review.getRating() : 3;
        String industry = business.getIndustryType() != null ? business.getIndustryType().name() : "";
        return promptBuilderService.buildPrompt(
                business.getBusinessName(),
                industry,
                tone,
                business.getAiInstructions(),
                review.getReviewText(),
                rating,
                language
        );
    }

    private BrandTone resolveTone(BrandTone requestedTone, BrandTone businessTone) {
        if (requestedTone != null) {
            return requestedTone;
        }
        if (businessTone != null) {
            return businessTone;
        }
        return BrandTone.PROFESSIONAL;
    }

    private String resolveLanguage(String language) {
        if (language == null || language.isBlank()) {
            return "en";
        }
        return language.trim().toLowerCase();
    }
}

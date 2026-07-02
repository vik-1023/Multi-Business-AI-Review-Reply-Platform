package com.reviewreply.aireply.controller;

import com.reviewreply.aireply.dto.AdjustToneRequest;
import com.reviewreply.aireply.dto.AutoReplyRequest;
import com.reviewreply.aireply.dto.EditReplyRequest;
import com.reviewreply.aireply.dto.GenerateReplyRequest;
import com.reviewreply.aireply.dto.ReplyResponse;
import com.reviewreply.aireply.dto.ReplyStatsResponse;
import com.reviewreply.aireply.dto.SaveReplyRequest;
import com.reviewreply.aireply.service.ReplyService;
import com.reviewreply.common.dto.ApiResponse;
import com.reviewreply.common.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/replies")
@Tag(name = "AI Replies", description = "AI-powered review reply generation and management")
@SecurityRequirement(name = "Bearer Authentication")
public class ReplyController {

    private final ReplyService replyService;

    public ReplyController(ReplyService replyService) {
        this.replyService = replyService;
    }

    @PostMapping("/generate")
    @Operation(summary = "Generate an AI reply for a review")
    public ResponseEntity<ApiResponse<ReplyResponse>> generateReply(
            @Valid @RequestBody GenerateReplyRequest request,
            Authentication authentication) {
        ReplyResponse response = replyService.generateReply(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Reply generated", response));
    }

    @PostMapping("/{id}/regenerate")
    @Operation(summary = "Regenerate an existing AI reply")
    public ResponseEntity<ApiResponse<ReplyResponse>> regenerateReply(
            @PathVariable Long id,
            Authentication authentication) {
        ReplyResponse response = replyService.regenerateReply(id, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Reply regenerated", response));
    }

    @PostMapping("/{id}/adjust-tone")
    @Operation(summary = "Adjust the tone of an existing reply")
    public ResponseEntity<ApiResponse<ReplyResponse>> adjustTone(
            @PathVariable Long id,
            @Valid @RequestBody AdjustToneRequest request,
            Authentication authentication) {
        ReplyResponse response = replyService.adjustTone(id, request, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Reply tone adjusted", response));
    }

    @PostMapping
    @Operation(summary = "Save a reply manually")
    public ResponseEntity<ApiResponse<ReplyResponse>> saveReply(
            @Valid @RequestBody SaveReplyRequest request,
            Authentication authentication) {
        ReplyResponse response = replyService.saveReply(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Reply saved", response));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Edit an existing reply")
    public ResponseEntity<ApiResponse<ReplyResponse>> editReply(
            @PathVariable Long id,
            @Valid @RequestBody EditReplyRequest request) {
        ReplyResponse response = replyService.editReply(id, request);
        return ResponseEntity.ok(ApiResponse.success("Reply updated", response));
    }

    @PostMapping("/{id}/approve")
    @Operation(summary = "Approve a generated reply")
    public ResponseEntity<ApiResponse<ReplyResponse>> approveReply(
            @PathVariable Long id,
            Authentication authentication) {
        ReplyResponse response = replyService.approveReply(id, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Reply approved", response));
    }

    @PostMapping("/{id}/reject")
    @Operation(summary = "Reject a generated reply")
    public ResponseEntity<ApiResponse<ReplyResponse>> rejectReply(@PathVariable Long id) {
        ReplyResponse response = replyService.rejectReply(id);
        return ResponseEntity.ok(ApiResponse.success("Reply rejected", response));
    }

    @PostMapping("/auto-reply")
    @Operation(summary = "Generate and auto-approve a reply")
    public ResponseEntity<ApiResponse<ReplyResponse>> autoReply(
            @Valid @RequestBody AutoReplyRequest request,
            Authentication authentication) {
        ReplyResponse response = replyService.autoReply(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Auto reply created", response));
    }

    @GetMapping("/history")
    @Operation(summary = "Get paginated reply history by business or review")
    public ResponseEntity<ApiResponse<PageResponse<ReplyResponse>>> getReplyHistory(
            @RequestParam(required = false) Long businessId,
            @RequestParam(required = false) Long reviewId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<ReplyResponse> history = replyService.getReplyHistory(businessId, reviewId, page, size);
        return ResponseEntity.ok(ApiResponse.success(history));
    }

    @GetMapping("/stats")
    @Operation(summary = "Get reply generation statistics")
    public ResponseEntity<ApiResponse<ReplyStatsResponse>> getStats() {
        return ResponseEntity.ok(ApiResponse.success(replyService.getStats()));
    }

    @GetMapping("/{id:\\d+}")
    @Operation(summary = "Get a reply by ID")
    public ResponseEntity<ApiResponse<ReplyResponse>> getReplyById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(replyService.getReplyById(id)));
    }
}

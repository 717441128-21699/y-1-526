package com.hazard.chemical.push.controller;

import com.hazard.chemical.common.Result;
import com.hazard.chemical.entity.PushMessage;
import com.hazard.chemical.entity.PushMessage.TargetType;
import com.hazard.chemical.push.service.PushService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/push")
@RequiredArgsConstructor
public class PushController {

    private final PushService pushService;

    @GetMapping("/messages/{targetType}/{targetId}")
    public Result<List<PushMessage>> listMessages(
            @PathVariable TargetType targetType,
            @PathVariable Long targetId) {
        return Result.success(pushService.listMessages(targetType, targetId));
    }

    @PostMapping("/read/{id}")
    public Result<Void> markAsRead(@PathVariable Long id) {
        pushService.markAsRead(id);
        return Result.success();
    }

    @GetMapping("/unread/{targetType}/{targetId}")
    public Result<Long> getUnreadCount(
            @PathVariable TargetType targetType,
            @PathVariable Long targetId) {
        return Result.success(pushService.getUnreadCount(targetType, targetId));
    }
}

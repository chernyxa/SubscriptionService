package com.personal.subscriptions.cache;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.UUID;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/users")
public class UserCacheController {
    private final UserCacheService userCacheService;

    public UserCacheController(UserCacheService userCacheService) {
        this.userCacheService = userCacheService;
    }

    @GetMapping("/{userId}")
    public UserCacheService.UserInfoResponse getUserInfo(
            @PathVariable UUID userId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        return userCacheService.getUserInfo(userId, page, size);
    }
}

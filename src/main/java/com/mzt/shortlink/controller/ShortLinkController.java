package com.mzt.shortlink.controller;

import com.mzt.shortlink.common.Result;
import com.mzt.shortlink.dto.CreateShortLinkRequest;
import com.mzt.shortlink.dto.CreateShortLinkResponse;
import com.mzt.shortlink.dto.StatsVO;
import com.mzt.shortlink.service.ShortLinkService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 短链接口：都需要在请求头携带 X-API-Token
 */
@RestController
@RequestMapping("/api/shortlinks")
@RequiredArgsConstructor
public class ShortLinkController {

    private final ShortLinkService shortLinkService;

    @PostMapping
    public Result<CreateShortLinkResponse> create(@Valid @RequestBody CreateShortLinkRequest request) {
        return Result.success(shortLinkService.create(request));
    }

    @GetMapping("/{code}/stats")
    public Result<StatsVO> stats(@PathVariable String code) {
        return Result.success(shortLinkService.stats(code));
    }
}

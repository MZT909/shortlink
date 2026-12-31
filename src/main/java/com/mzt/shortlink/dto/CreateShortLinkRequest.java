package com.mzt.shortlink.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateShortLinkRequest {

    @NotBlank(message = "原始链接不能为空")
    @Size(max = 2048, message = "原始链接过长")
    @Pattern(regexp = "^https?://.+", message = "原始链接必须以 http:// 或 https:// 开头")
    private String originalUrl;
}

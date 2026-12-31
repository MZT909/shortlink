package com.mzt.shortlink.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class StatsVO {

    private String shortCode;
    /** 页面访问量 */
    private Long pv;
    /** 独立访客数（基于 HyperLogLog 估算） */
    private Long uv;
}

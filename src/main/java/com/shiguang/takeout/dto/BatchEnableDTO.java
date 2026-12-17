package com.shiguang.takeout.dto;

import lombok.Data;

import java.util.List;

/**
 * 批量启用请求体
 *
 * 前端勾选多条员工记录后，把它们的 id 一次性提交过来：
 * {
 *   "ids": [18, 19]
 * }
 *
 * 为什么用 DTO 包装，而不是直接收 List<Long>？
 * 因为请求体是一个 JSON 对象 {"ids": [...]}，外层有字段名，
 * Spring 需要一个带 ids 属性的 Java 对象来接收它。
 */
@Data
public class BatchEnableDTO {

    /** 需要批量启用的员工主键 id 列表 */
    private List<Long> ids;
}

package com.bellwinter.blog.module.guestbook.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bellwinter.blog.common.PageResult;
import com.bellwinter.blog.entity.GuestbookMessage;
import com.bellwinter.blog.entity.GuestbookWord;

import java.util.List;
import java.util.Map;

/**
 * 时空留言服务
 */
public interface GuestbookService {

    /** 留言列表（按发布时间倒序） */
    PageResult<Map<String, Object>> listMessages(long page, long size);

    /** 词库（启用的词，按 sortOrder 排序） */
    List<GuestbookWord> listWords();

    /** 发布留言（限频 + 词库校验 + 随机署名） */
    GuestbookMessage postMessage(String ip, List<String> wordIds);

    /** 查询当前 IP 发布状态（是否可发 + 剩余等待秒数） */
    Map<String, Object> myStatus(String ip);

    /** 管理端删除留言 */
    void deleteMessage(Long id);

    /** 管理端留言分页（含 IP，供后台管理） */
    PageResult<Map<String, Object>> listMessagesAdmin(long page, long size);
}

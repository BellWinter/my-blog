package com.bellwinter.blog.module.admin.dto;

import lombok.Data;

/**
 * 站点设置表单（后台管理页）
 * 对应 settings 表的 7 个可维护字段
 */
@Data
public class SettingsForm {

    /** 站点名称（浏览器标题 / og:site_name） */
    private String siteName;

    /** 站点描述（meta description） */
    private String siteDescription;

    /** 站点 URL */
    private String siteUrl;

    /** 页脚文本（首页 / 文章页页脚） */
    private String footerText;

    /** GitHub 主页链接（首页 CONNECT 区块） */
    private String socialGithub;

    /** Twitter / X 链接（预留） */
    private String socialTwitter;

    /** 每页文章数 */
    private String postsPerPage;
}

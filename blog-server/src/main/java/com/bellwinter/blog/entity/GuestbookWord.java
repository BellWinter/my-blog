package com.bellwinter.blog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 留言词库（对应 guestbook_words 表）
 * 后端下发到前端，访客只能从词库选词组合留言
 */
@Data
@TableName("guestbook_words")
public class GuestbookWord {

    @TableId(type = IdType.AUTO)
    private Integer id;

    /** 中文词 */
    private String wordZh;

    /** 英文词 */
    private String wordEn;

    private Integer sortOrder;

    private Integer active;
}

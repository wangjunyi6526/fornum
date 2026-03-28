package com.bite.forum.model;

import lombok.Data;

import java.util.Date;
@Data
public class ArticleReply {
    //编号
    private Long id;

    //回复的文章编号
    private Long articleId;

    //回复的用户编号
    private Long postUserId;

    //忽略，支持楼中楼
    private Long replyId;

    //忽略，支持楼中楼
    private Long replyUserId;

    //回复的正文
    private String content;

    //忽略，回复点赞
    private Integer likeCount;

    //状态
    private Byte state;

    //状态
    private Byte deleteState;

    //创建时间
    private Date createTime;

    //更新时间
    private Date updateTime;

    //关联对象 回复的发送者
    private User user;
}
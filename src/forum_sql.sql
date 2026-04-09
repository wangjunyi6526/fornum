# 创建数据库
drop database if exists forum_db;
create database forum_db CHARACTER set utf8mb4 COLLATE utf8mb4_general_ci;
# 选择数据库
use forum_db;

# 创建表
# 用户表
drop table if exists t_user;
CREATE TABLE t_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '编号，主键自增',
    username VARCHAR(20) not null UNIQUE COMMENT '用户名，唯一',
    password VARCHAR(32) not null COMMENT '加密后的密码',
    nickname VARCHAR(50) not null COMMENT '昵称',
    phoneNum VARCHAR(20) COMMENT '手机号',
    email VARCHAR(50) COMMENT '电子邮箱',
    gender TINYINT(32) not null DEFAULT 2 COMMENT '性别 0女，1男，2保密',
    salt VARCHAR(32) not null COMMENT '为密码加盐',
    avatarUrl VARCHAR(255) COMMENT '用户头像路径',
    articleCount int not null DEFAULT 0 COMMENT '发帖数量',
    isAdmin TINYINT not null DEFAULT 0 COMMENT '是否是管理员 0否，1是',
    remark VARCHAR(1000) COMMENT '备注，自我介绍',
    state TINYINT not null DEFAULT 0 COMMENT '状态 0正常，1禁言',
    deleteState TINYINT not null DEFAULT 0 COMMENT '是否删除 0否，1是',
    createTime DATETIME not null COMMENT '创建时间，精确到秒',
    updateTime DATETIME not null COMMENT '更新时间，精确到秒'
);

# 板块表
drop table if EXISTS t_board;
create table t_board(
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '编号，主键自增',
    name VARCHAR(50) not null COMMENT '板块名',
    articleCount int not null DEFAULT 0 COMMENT '帖子数量',
    sort int not null DEFAULT 0 COMMENT '排序优先级，升序',
    state TINYINT not null DEFAULT 0 COMMENT '状态 0正常，1禁用',
    deleteState TINYINT not null DEFAULT 0 COMMENT '是否删除 0否，1是',
    createTime DATETIME not null COMMENT '创建时间，精确到秒',
    updateTime DATETIME not null COMMENT '更新时间，精确到秒'
);

# 帖子表
drop table if EXISTS t_article;
create table t_article(
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '编号，主键自增',
    boardId BIGINT not null COMMENT '编号',
    userId BIGINT not null COMMENT '发帖人，关联用户编号',
    title VARCHAR(100) not null COMMENT '帖子标题',
    content text not null COMMENT '帖子正文',
    visitCount int not null COMMENT '访问量',
    replyCount int not null COMMENT '回复量',
    likeCount int not null COMMENT '点赞量', 
    state TINYINT not null DEFAULT 0 COMMENT '状态 0正常，1禁用',
    deleteState TINYINT not null DEFAULT 0 COMMENT '是否删除 0否，1是',
    createTime DATETIME not null COMMENT '创建时间，精确到秒',
    updateTime DATETIME not null COMMENT '更新时间，精确到秒'
);

# 帖子回复表
drop table if EXISTS t_article_reply;
create table t_article_reply(
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '编号，主键自增',
    articleId BIGINT not null COMMENT '关联帖子编号',
    postUserId BIGINT not null COMMENT '楼主用户，关联用户编号',
    replyId BIGINT COMMENT '关联回复编号，支持楼中楼',
    replyUserId BIGINT COMMENT '楼主下的回复用户编号，支持楼中楼',
    content VARCHAR(500) not null COMMENT '回帖内容',
    likeCount int not null COMMENT '点赞量', 
    state TINYINT not null DEFAULT 0 COMMENT '状态 0正常，1禁用',
    deleteState TINYINT not null DEFAULT 0 COMMENT '是否删除 0否，1是',
    createTime DATETIME not null COMMENT '创建时间，精确到秒',
    updateTime DATETIME not null COMMENT '更新时间，精确到秒'
);

# 站内信表
drop table if EXISTS t_message;
create table t_message(
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '编号，主键自增',
    postUserId BIGINT not null COMMENT '发送者，关联用户编号',
    receiveUserId BIGINT not null COMMENT '接收者，关联用户编号',
    content VARCHAR(255) not null COMMENT '内容',
    state TINYINT not null DEFAULT 0 COMMENT '状态 0正常，1禁用',
    deleteState TINYINT not null DEFAULT 0 COMMENT '是否删除 0否，1是',
    createTime DATETIME not null COMMENT '创建时间，精确到秒',
    updateTime DATETIME not null COMMENT '更新时间，精确到秒'
);

INSERT INTO `t_board` (`id`, `name`, `articleCount`, `sort`, `state`,
`deleteState`, `createTime`, `updateTime`) VALUES (1, 'JAVA', 0, 1, 0, 0, '2023-01-14 19:02:41', '2023-01-14 19:02:41');
INSERT INTO `t_board` (`id`, `name`, `articleCount`, `sort`, `state`,
`deleteState`, `createTime`, `updateTime`) VALUES (2, 'C++', 0, 2, 0, 0, '2023-01-14 19:02:41', '2023-01-14 19:02:41');
INSERT INTO `t_board` (`id`, `name`, `articleCount`, `sort`, `state`,
`deleteState`, `createTime`, `updateTime`) VALUES (3, '前端技术', 0, 3, 0, 0,
'2023-01-14 19:02:52', '2023-01-14 19:02:52');
INSERT INTO `t_board` (`id`, `name`, `articleCount`, `sort`, `state`,
`deleteState`, `createTime`, `updateTime`) VALUES (4, 'MySQL', 0, 4, 0, 0,
'2023-01-14 19:03:02', '2023-01-14 19:03:02');
INSERT INTO `t_board` (`id`, `name`, `articleCount`, `sort`, `state`,
`deleteState`, `createTime`, `updateTime`) VALUES (5, '⾯试宝典', 0, 5, 0, 0,
'2023-01-14 19:03:24', '2023-01-14 19:03:24');
INSERT INTO `t_board` (`id`, `name`, `articleCount`, `sort`, `state`,
`deleteState`, `createTime`, `updateTime`) VALUES (6, '经验分享', 0, 6, 0, 0,
'2023-01-14 19:03:48', '2023-01-14 19:03:48');
INSERT INTO `t_board` (`id`, `name`, `articleCount`, `sort`, `state`,
`deleteState`, `createTime`, `updateTime`) VALUES (7, '招聘信息', 0, 7, 0, 0,
'2023-01-25 21:25:33', '2023-01-25 21:25:33');
INSERT INTO `t_board` (`id`, `name`, `articleCount`, `sort`, `state`,
`deleteState`, `createTime`, `updateTime`) VALUES (8, '福利待遇', 0, 8, 0, 0,
'2023-01-25 21:25:58', '2023-01-25 21:25:58');
INSERT INTO `t_board` (`id`, `name`, `articleCount`, `sort`, `state`,
`deleteState`, `createTime`, `updateTime`) VALUES (9, '灌水区', 0, 9, 0, 0,
'2023-01-25 21:26:12', '2023-01-25 21:26:12');
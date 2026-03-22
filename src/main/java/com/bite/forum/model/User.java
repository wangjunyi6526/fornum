package com.bite.forum.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
@Data
@ApiModel("用户信息")
public class User {
    private Long id;

    @ApiModelProperty("用户名")
    private String username;

    @JsonIgnore //不参与json序列化
    @ApiModelProperty("密码")
    private String password;

    @ApiModelProperty("昵称")
    private String nickname;

    @ApiModelProperty("电话号码")
    private String phoneNum;

    @ApiModelProperty("邮箱")
    private String email;

    @ApiModelProperty("性别")
    private Byte gender;

    @JsonIgnore //不参与json序列化
    @ApiModelProperty("盐")
    private String salt;

    @JsonInclude(JsonInclude.Include.ALWAYS)
    @ApiModelProperty("头像地址")
    private String avatarUrl;

    @ApiModelProperty("发帖数量")
    private Integer articleCount;

    @ApiModelProperty("是否是管理员")
    private Byte isAdmin;

    private String remark;

    @ApiModelProperty("用户状态")
    private Byte state;

    @JsonIgnore //不参与json序列化
    private Byte deleteState;

    @ApiModelProperty("注册日期")
    private Date createTime;

    private Date updateTime;

}
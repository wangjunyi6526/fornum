package com.bite.forum.controller;

import com.bite.forum.common.AppResult;
import com.bite.forum.common.ResultCode;
import com.bite.forum.config.AppConfig;
import com.bite.forum.model.Message;
import com.bite.forum.model.User;
import com.bite.forum.service.IMessageService;
import com.bite.forum.service.IUserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.List;

@RestController
@RequestMapping("/message")
@Slf4j
@Api(tags = "站内信接口")
public class MessageController {

    @Resource
    private IMessageService messageService;

    @Resource
    private IUserService userService;

    @ApiOperation("发送站内信")
    @PostMapping("/send")
    public AppResult<Integer> send(HttpServletRequest request,
                          @ApiParam("接收者id") @RequestParam("receiveUserId") @NonNull Long receiveUserId,
                          @ApiParam("发送内容") @RequestParam("content") @NonNull String content) {
        //从session获取当前登陆用户的信息
        HttpSession session = request.getSession(false);
        User user = (User) session.getAttribute(AppConfig.USER_SESSION_KEY);
        //校验用户状态
        if (user.getState() == 1) {
            //返回错误信息
            return AppResult.failed(ResultCode.FAILED_USER_BANNED);
        }
        //不能给自己发站内信
        if(user.getId() == receiveUserId) {
            return AppResult.failed("不能给自己发站内信");

        }
        //校验接收者是否存在
        User receiveUser = userService.selectById(receiveUserId);
        if(receiveUser == null || receiveUser.getDeleteState() == 1) {
            return AppResult.failed("接收者状态异常");
        }
        //封装对象
        Message message = new Message();
        message.setReceiveUserId(receiveUserId);
        message.setPostUserId(user.getId());
        message.setContent(content);
        //调用service
        messageService.create(message);
        return AppResult.success("发送成功");
    }

    @GetMapping("/getUnreadCount")
    @ApiOperation("获取用户未读数")
    public AppResult getUnreadCount(HttpServletRequest request) {
        //从session获取当前登陆用户的信息
        HttpSession session = request.getSession(false);
        User user = (User) session.getAttribute(AppConfig.USER_SESSION_KEY);
        //调用service
        Integer count = messageService.selectUnreadCount(user.getId());
        //返回结果
        return AppResult.success(count);
    }

    @GetMapping("/getAll")
    @ApiOperation("查询用户的所有站内信")
    public AppResult<List<Message>> getAll(HttpServletRequest request) {
        //从session获取当前登陆用户的信息
        HttpSession session = request.getSession(false);
        User user = (User) session.getAttribute(AppConfig.USER_SESSION_KEY);
        //调用service
        List<Message> messages = messageService.selectByReceiveUserId(user.getId());
        //返回结果
        return AppResult.success(messages);

    }

    @PostMapping("/markRead")
    @ApiOperation("更新站内信为已读")
    public AppResult markRead(HttpServletRequest request,
                              @ApiParam("站内信id") @RequestParam("id") @NonNull Long id) {
        //根据id查询站内信
        Message message = messageService.selectById(id);
        if(message == null || message.getDeleteState() == 1) {
            //返回错误信息
            return AppResult.failed(ResultCode.FAILED_NOT_EXISTS);
        }
        //站内信不是自己的
        HttpSession session = request.getSession(false);
        User user = (User) session.getAttribute(AppConfig.USER_SESSION_KEY);
        if(user.getId() != message.getReceiveUserId()) {
            //返回错误信息
            return AppResult.failed(ResultCode.FAILED_FORBIDDEN);
        }
        //调用service
        messageService.updateStateById(id, (byte) 1);
        return AppResult.success();
    }

    @PostMapping("/reply")
    @ApiOperation("回复站内信")
    public AppResult reply(HttpServletRequest request,
                           @ApiParam("站内信id") @RequestParam("repliedId") @NonNull Long repliedId,
                           @ApiParam("要回复的内容") @RequestParam("content") @NonNull String content) {
        //从session获取当前登陆用户的信息
        HttpSession session = request.getSession(false);
        User user = (User) session.getAttribute(AppConfig.USER_SESSION_KEY);
        if(user.getState() == 1) {
            //返回错误描述
            return AppResult.failed(ResultCode.FAILED_USER_BANNED);
        }
        //检验要回复的站内信状态
        Message existMessage = messageService.selectById(repliedId);
        if(existMessage == null || existMessage.getDeleteState() == 1) {
            //返回错误信息
            return AppResult.failed(ResultCode.FAILED_NOT_EXISTS);
        }
        //不能给自己回复
        if(user.getId() == existMessage.getPostUserId()) {
            return AppResult.failed("不能回复自己的站内信");
        }
        //构造对象
        Message message = new Message();
        message.setPostUserId(user.getId());
        message.setReceiveUserId(existMessage.getPostUserId());
        message.setContent(content);
        //调用service
        messageService.reply(repliedId, message);

        return AppResult.success("回复成功");
    }
}

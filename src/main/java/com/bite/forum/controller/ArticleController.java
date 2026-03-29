package com.bite.forum.controller;

import com.bite.forum.common.AppResult;
import com.bite.forum.common.ResultCode;
import com.bite.forum.config.AppConfig;
import com.bite.forum.model.Article;
import com.bite.forum.model.Board;
import com.bite.forum.model.User;
import com.bite.forum.service.IArticleService;
import com.bite.forum.service.IBoardService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/article")
@Api(tags = "文章接口")
@Slf4j
public class ArticleController {

    @Resource
    private IBoardService boardService;
    @Resource
    private IArticleService articleService;

    @PostMapping("/create")
    @ApiOperation("新增帖子")
    public AppResult create(HttpServletRequest request, @ApiParam("板块id") @RequestParam("boardId") @NonNull Long boardId,
                            @ApiParam("文章标题") @RequestParam("title") @NonNull String title,
                            @ApiParam("文章内容") @RequestParam("content") @NonNull String content) {
        //检验用户是否禁言
        HttpSession session = request.getSession(false);
        User user = (User) session.getAttribute(AppConfig.USER_SESSION_KEY);
        if (user.getState() == 1) {
            //用户被禁言
            return AppResult.failed(ResultCode.FAILED_USER_BANNED);
        }
        //板块的校验
        Board board = boardService.selectById(boardId.longValue());
        if (board == null || board.getDeleteState() == 1 || board.getState() == 1) {
            //打印日志
            log.warn(ResultCode.FAILED_BOARD_BANNED.toString());
            //返回响应
            return AppResult.failed(ResultCode.FAILED_BOARD_BANNED);
        }
        //封装文章对象
        Article article = new Article();
        article.setTitle(title);
        article.setContent(content);
        article.setBoardId(boardId);
        article.setUserId(user.getId());
        //调用service
        articleService.create(article);
        //返回成功的响应
        return AppResult.success(ResultCode.SUCCESS);
    }

    @GetMapping("/getAllByBoardId")
    @ApiOperation("获取帖子列表")
    public AppResult<List<Article>> getAllByBoardId(@ApiParam("板块id") @RequestParam(value = "boardId", required = false) Long boardId) {
        //定义返回的集合
        List<Article> articles;
        if (boardId == null) {
            //查询所有
            articles = articleService.selectAll();
        } else {
            articles = articleService.selectAllByBoardId(boardId);
        }

        //检查结果是否为空
        if (articles == null) {
            articles = new ArrayList<>();
        }
        //响应结果
        return AppResult.success(articles);
    }

    @ApiOperation("根据帖子id获取详情")
    @GetMapping("/details")
    public AppResult<Article> getDetails(HttpServletRequest request, @ApiParam("帖子id") @RequestParam("id") @NonNull Long id) {
        Article article = articleService.selectDetailById(id);
        //从session获取当前登陆用户的信息
        HttpSession session = request.getSession(false);
        User user = (User) session.getAttribute(AppConfig.USER_SESSION_KEY);

        //判断结果是否为空
        if(article == null) {
            //返回错误信息
            return AppResult.failed(ResultCode.FAILED_NOT_EXISTS);
        }
        //判断当前登录用户是否为作者
        if(user.getId() == article.getUserId()) {
            //标识为作者
            article.setOwn(true);
        }
        return AppResult.success(article);
    }

    @PostMapping("/modify")
    @ApiOperation("编辑帖子")
    public AppResult modify(HttpServletRequest request,
                            @ApiParam("帖子id") @RequestParam("id") @NonNull Long id,
                            @ApiParam("帖子标题") @RequestParam("title") @NonNull String title,
                            @ApiParam("帖子内容") @RequestParam("content") @NonNull String content) {
        //从session获取当前登陆用户的信息
        HttpSession session = request.getSession(false);
        User user = (User) session.getAttribute(AppConfig.USER_SESSION_KEY);
        //校验用户状态
        if (user.getState() == 1) {
            //返回错误信息
            return AppResult.failed(ResultCode.FAILED_USER_BANNED);
        }
        //查询帖子详情
        Article article = articleService.selectById(id);
        //检验帖子是否有效
        if(article == null) {
            //返回错误描述
            return AppResult.failed(ResultCode.FAILED_ARTICLE_NOT_EXISTS);
        }
        //判断用户是不是作者
        if(user.getId() != article.getUserId()) {
            return AppResult.failed(ResultCode.FAILED_FORBIDDEN);
        }
        //判断帖子的状态
        if(article.getState() == 1) {
            return AppResult.failed(ResultCode.FAILED_ARTICLE_BANNED);
        }
        //调用service
        articleService.modify(id, title, content);
        //打印日志
        log.info("帖子更新成功, Article id = " + id + ", User id = " + user.getId());
        //返回结果
        return AppResult.success();
    }

    @ApiOperation("点赞帖子")
    @PostMapping("/thumbsUp")
    public AppResult thumbsUp(HttpServletRequest request,@ApiParam("帖子Id") @RequestParam("id") @NonNull Long id) {
        //从session获取当前登陆用户的信息
        HttpSession session = request.getSession(false);
        User user = (User) session.getAttribute(AppConfig.USER_SESSION_KEY);
        //校验用户状态
        if (user.getState() == 1) {
            //返回错误信息
            return AppResult.failed(ResultCode.FAILED_USER_BANNED);
        }
        //调用service
        articleService.thumbsUpById(id);
        //返回结果
        return AppResult.success();
    }

    @ApiOperation("删除帖子")
    @PostMapping("/delete")
    public AppResult deleteById(HttpServletRequest request, @ApiParam("帖子id") @RequestParam("id") @NonNull Long id) {
        //从session获取当前登陆用户的信息
        HttpSession session = request.getSession(false);
        User user = (User) session.getAttribute(AppConfig.USER_SESSION_KEY);
        //校验用户状态
        if (user.getState() == 1) {
            //返回错误信息
            return AppResult.failed(ResultCode.FAILED_USER_BANNED);
        }
        Article article = articleService.selectById(id);
        if(article == null || article.getDeleteState() == 1) {
            //帖子已删除
            return AppResult.failed(ResultCode.FAILED_ARTICLE_NOT_EXISTS.toString());
        }
        //判断用户是不是作者
        if(user.getId() != article.getUserId()) {
            return AppResult.failed(ResultCode.FAILED_FORBIDDEN);
        }
        //调用service
        articleService.deleteById(id);
        return AppResult.success();
    }

    @GetMapping("/getAllByUserId")
    @ApiOperation("获取用户的帖子列表")
    public AppResult<List<Article>> getAllByUserId(HttpServletRequest request,
                                                   @ApiParam("用户Id") @RequestParam(value = "userId",required = false) Long userId) {
        //如果用户id为空，那么从当前登录的用户的session中获取id
        if(userId == null) {
            HttpSession session = request.getSession(false);
            //获取user对象
            User user = (User) session.getAttribute(AppConfig.USER_SESSION_KEY);
            userId = user.getId();
        }
        List<Article> articles = articleService.selectByUserId(userId);
        return AppResult.success(articles);
    }
}

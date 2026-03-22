package com.bite.forum.controller;

import com.bite.forum.common.AppResult;
import com.bite.forum.model.Board;
import com.bite.forum.service.IBoardService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@RestController
@Slf4j
@Api(tags = "板块接口")
@RequestMapping("board")
public class BoardController {
    //从配置文件中读取值，如果没有，默认为9
    @Value("${zhike-forum.index.board-num: 9}")
    private Integer indexBoardNum;

    @Resource
    private IBoardService boardService;
    /**
     * 查询板块列表
     * @return
     */
    @ApiOperation("获取首页板块列表")
    @GetMapping("/topList")
    public AppResult<List<Board>> topList() {
        log.info("首页板块个数为：" + indexBoardNum);
        //测试Service的查询结果
        List<Board> result = boardService.selectByNum(indexBoardNum);
        //判断是否为空
        if(result == null) {
            result = new ArrayList<>();
        }
        //返回结果
        return AppResult.success(result);
    }
}

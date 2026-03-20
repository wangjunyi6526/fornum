package com.bite.forum.service.impl;

import com.bite.forum.model.Board;
import com.bite.forum.service.IBoardService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
class BoardServiceImplTest {

    @Resource
    private IBoardService boardService;

    @Test
    void selectByNum() {
        List<Board> boards = boardService.selectByNum(9);
        System.out.println(boards);
    }

    @Test
    void addOneArticleCountById() {

    }
}
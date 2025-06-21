package com.topos.esim.api.controller;

import cn.hutool.http.HttpStatus;
import com.topos.esim.api.response.BaseResp;
import com.topos.esim.common.exception.BizException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.servlet.http.HttpServletRequest;
import java.sql.SQLException;

@RestControllerAdvice
@SuppressWarnings("unused")
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(BizException.class)
    public BaseResp<Void> handleBizException(BizException e) {
        log.error("发生异常", e);
        BaseResp<Void> resp = new BaseResp<>();
        resp.setMsg(e.getMessage());
        resp.setCode(e.getErrorCode());
        return resp;
    }

    @ExceptionHandler(SQLException.class)
    public BaseResp<Void> handleSQLException(SQLException e) {
        log.error("发生异常", e);
        BaseResp<Void> resp = new BaseResp<>();
        resp.setMsg("sql error");
        resp.setCode(-1);
        return resp;
    }

    @ExceptionHandler(Exception.class)
    public BaseResp<Void> handleExceptionHandler(Exception  e) {
        log.error("发生业务异常", e);
        BaseResp<Void> resp = new BaseResp<>();
        resp.setMsg(e.getMessage());
        resp.setCode(HttpStatus.HTTP_INTERNAL_ERROR);
        return resp;
    }


}

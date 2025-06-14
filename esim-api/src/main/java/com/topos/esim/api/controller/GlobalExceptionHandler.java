package com.topos.esim.api.controller;

import cn.hutool.http.HttpStatus;
import com.topos.esim.api.response.BaseResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.servlet.http.HttpServletRequest;

@RestControllerAdvice
@SuppressWarnings("unused")
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public BaseResp<Void> validExceptionHandler(Exception  e) {
        log.error("发生异常", e);
        BaseResp<Void> resp = new BaseResp<>();
        resp.setMsg(e.getMessage());
        resp.setCode(HttpStatus.HTTP_INTERNAL_ERROR);
        return resp;
    }
}

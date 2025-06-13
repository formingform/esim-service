package com.topos.esim.service;

import com.topos.esim.common.SystemConfig;
import com.topos.esim.common.enums.PayCurrency;
import com.topos.esim.common.exception.BizException;
import com.topos.esim.dao.entity.Token;
import com.topos.esim.dao.mapper.TokenMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
@Slf4j
public class TokenService {

    @Resource
    private TokenMapper tokenMapper;

    @Resource
    private SystemConfig systemConfig;

    public Token findToken(PayCurrency payCurrency){
        return tokenMapper.findToken(systemConfig.getNetworkId(), payCurrency);
    }

    public Token checkToken(PayCurrency payCurrency) throws BizException {
        Token token = tokenMapper.findToken(systemConfig.getNetworkId(), payCurrency);

        if(token == null){
            log.error("Token not found: {}", payCurrency);
            throw new BizException("Token not found");
        }
        return token;
    }

}

package com.topos.esim.api.response;

import com.topos.esim.common.I18NUtils;
import lombok.Data;
import org.springframework.util.StringUtils;


@Data
public class BaseResp<T> {

    //@Schema(name = "errMsg", description = "错误信息")
    protected String msg;
    //@Schema(name = "code", description = "状态码，0:成功；其它:错误码")
    protected Integer code;


    //@Schema(name = "data", description = "返回数据")
    protected T data;

    public BaseResp() {
        this.code=0;
        this.msg = "SUCCESS";
    }

    /** 初始化返回对象 */
    public BaseResp(Integer code, String errMsg, T data){
        this.code=code;
        this.msg=errMsg;
        this.data=data;
    }

/*    public String getMsg() {
        if(code > 0 && StringUtils.isEmpty(msg)){
            msg = I18NUtils.getInstance().getResource(code);
        }
        return msg;
    }*/

    /** 静态构造返回对象 */
    public static <T> BaseResp<T> build(Integer code, String errMsg, T data){
        return new BaseResp<>(code,errMsg,data);
    }



}

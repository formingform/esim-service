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

    //@Schema(name = "pageNo", description = "第几页数据")
    private int pageNo;       //	option	int	第几页数据

    //@Schema(name = "totalPages", description = "数据总页数")
    private int totalPages;    //	option	int	数据总页数

    //@Schema(name = "totalCount", description = "数据总条数")
    private int totalCount;     //	option	int	数据总条数

    //@Schema(name = "data", description = "返回数据")
    protected T data;

    public BaseResp() {
        this.code=0;
    }

    /** 初始化返回对象 */
    public BaseResp(Integer code, String errMsg, T data){
        this.code=code;
        this.msg=errMsg;
        this.data=data;
    }

    public String getMsg() {
        if(code > 0 && StringUtils.isEmpty(msg)){
            msg = I18NUtils.getInstance().getResource(code);
        }
        return msg;
    }

    /** 静态构造返回对象 */
    public static <T> BaseResp<T> build(Integer code, String errMsg, T data){
        return new BaseResp<>(code,errMsg,data);
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public void setMsg(String errMsg) {
        this.msg = errMsg;
    }

    public int getPageNo() {
        return pageNo;
    }

    public void setPageNo(int pageNo) {
        this.pageNo = pageNo;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }

    public void setPagination(int pageNo, int pageSize, int totalCount ){
        //总记录数
        this.setTotalCount(totalCount);

        //
        int totalPages = (totalCount - 1) / pageSize + 1;

        //总页数，每页记录数用请求消息里的定义
        this.setTotalPages(totalPages);

        //当前数据是第几页，如果请求的页码小余重新计算的总记录数，则页码不变；否则页码就是总页数
        this.setPageNo(pageNo <= totalPages ? pageNo : totalPages);

    }
}

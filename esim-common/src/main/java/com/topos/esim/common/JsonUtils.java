package com.topos.esim.common;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONException;

public class JsonUtils {
    public static boolean isValid(String json) {
        try {
            JSON.parseObject(json);
        } catch (JSONException e) {
            try {
                JSON.parseArray(json);
            } catch (JSONException ne) {
                return false;
            }
        }
        return true;
    }

    /*public static void main(String[] args){
        System.out.println(JsonUtils.isValid("abcd"));    //false
        System.out.println(JsonUtils.isValid("1234"));    //false
        System.out.println(JsonUtils.isValid("{\"email\": \"example@com\", \"name\": \"John\"}"));    //true
        System.out.println(JsonUtils.isValid("[{\"email\": \"example@com\", \"name\": \"John\"}]"));  //true
    }*/

}

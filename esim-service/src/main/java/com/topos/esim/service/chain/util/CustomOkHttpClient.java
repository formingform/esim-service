package com.topos.esim.service.chain.util;

import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Slf4j
public class CustomOkHttpClient extends OkHttpClient {
    public CustomOkHttpClient(int timoutSeconds, int maxRetries) {
        new OkHttpClient.Builder()
                .connectTimeout(timoutSeconds, TimeUnit.SECONDS)
                .writeTimeout(timoutSeconds, TimeUnit.SECONDS)
                .readTimeout(timoutSeconds, TimeUnit.SECONDS)
                .addInterceptor(new OkhttpInterceptor(maxRetries))
                .connectionPool(new ConnectionPool(10, 5, TimeUnit.MINUTES))
                .build();
    }

}
@Slf4j
class OkhttpInterceptor implements Interceptor {
    // 最大重试次数
    private final int maxRetries;

    public OkhttpInterceptor(int maxRetries) {
        this.maxRetries = maxRetries;
    }



    @NotNull
    @Override
    public Response intercept(@NotNull Chain chain) throws IOException {
        return retry(chain, 0);//这个递归真的很舒服
    }

    Response retry(Chain chain, int retryTimes) {
        Request request = chain.request();

        try ( Response response = chain.proceed(request)){
            return response;
        } catch (Exception e) {
           log.error("web3j request chain error", e);
            if (maxRetries == 0 ||maxRetries > retryTimes) {
                return retry(chain, retryTimes + 1);
            }
        }
        return null;
    }
}

package com.topos.esim.common.test;

import java.util.UUID;

public class SignUtilsTest {

    public static void main(String[] args) {
        UUID uuid = UUID.randomUUID();
        System.out.println("生成的apiKey为：" + uuid.toString());

        uuid = UUID.randomUUID();
        System.out.println("生成的apiSecret为：" + uuid.toString());

    }
}

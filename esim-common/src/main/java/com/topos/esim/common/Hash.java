package com.topos.esim.common;

import javax.xml.bind.DatatypeConverter;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public enum Hash {
    MD5("MD5"),
    SHA1("SHA1"),
    SHA256("SHA-256"),
    SHA512("SHA-512");
    private String name;
    Hash(String name) {
        this.name = name;
    }
    public String getName() {
        return name;
    }
    public String checksum(String plainText)  {
        MessageDigest digest = null;
        try {
            digest = MessageDigest.getInstance(getName());
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
        byte[] byteInput = plainText.getBytes(StandardCharsets.UTF_8);
        digest.update(byteInput);
        byte[] bytes = digest.digest();

        //return DatatypeConverter.printHexBinary(bytes);

        StringBuffer hexValue = new StringBuffer();
        for (int i = 0; i < bytes.length; i++){
            int val = ((int) bytes[i]) & 0xff;
            if (val < 16)
                hexValue.append("0");
            hexValue.append(Integer.toHexString(val));
        }
        return hexValue.toString();
    }
}

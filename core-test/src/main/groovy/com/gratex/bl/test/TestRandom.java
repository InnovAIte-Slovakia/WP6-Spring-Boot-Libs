package com.gratex.bl.test;

import groovy.transform.CompileStatic;

import java.util.Random;
import java.util.stream.Collectors;

@CompileStatic
public class TestRandom {

    TestRandom() {
    }
    
    public static String getRandomNumber(int maxDigits) {
        Random random = new Random();

        return random.ints(0, 10)
            .limit(maxDigits)
            .mapToObj(String::valueOf)
            .collect(Collectors.joining());
    }

    public static String getRandomString(int maxLetters) {
        int leftLimit = 97; // letter 'a'
        int rightLimit = 122; // letter 'z'
        Random random = new Random();

        return random.ints(leftLimit, rightLimit + 1)
            .limit(maxLetters)
            .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append)
            .toString();
    }

    public static int getRandomInt(int maxInt) {
        Random random = new Random();

        return random.nextInt(maxInt);
    }
}

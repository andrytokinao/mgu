package com.linkeo.si.gestusr.utils;

/**
 * Created by tvillard on 09/10/2015.
 */
import java.util.Random;

public class RandomPasswordGenerator {
    private static final String ALPHA_CAPS  = "ABCDEFGHJKLMNPQRSTUVWXYZ"; //Retrait des caractères similaires o O 0 i l 1
    private static final String ALPHA   = "abcdefghijkmnpqrstuvwxyz";
    private static final String NUM     = "23456789";
    private static final String SPL_CHARS   = "!@#$%&*_=+-/";

    public static char[] generatePswd(int minLen, int maxLen) {
        Random rnd = new Random();
        int noOfCAPSAlpha = rnd.nextInt(3) + 1;
        int noOfDigits = rnd.nextInt(3) + 1;
        int noOfSplChars = rnd.nextInt(2) + 1;

        if (minLen < 8) {
            throw new IllegalArgumentException("Min. Length should be at least 8 characters!");
        }
        if (minLen > maxLen) {
            throw new IllegalArgumentException("Min. Length > Max. Length!");
        }
        if ((noOfCAPSAlpha + noOfDigits + noOfSplChars) > minLen) {
            throw new IllegalArgumentException("Min. Length should be at least sum of (CAPS, DIGITS, SPL CHARS) Length!");
        }

        int noOfLowerAlpha = 1;
        if ((noOfCAPSAlpha + noOfDigits + noOfSplChars + noOfLowerAlpha) > minLen) {
            throw new IllegalArgumentException("Min. Length should account for at least one lowercase letter as well.");
        }

        int len = rnd.nextInt(maxLen - minLen + 1) + minLen;
        char[] pswd = new char[len];
        int index;

        for (int i = 0; i < noOfCAPSAlpha; i++) {
            index = getNextIndex(rnd, len, pswd);
            pswd[index] = ALPHA_CAPS.charAt(rnd.nextInt(ALPHA_CAPS.length()));
        }

        for (int i = 0; i < noOfDigits; i++) {
            index = getNextIndex(rnd, len, pswd);
            pswd[index] = NUM.charAt(rnd.nextInt(NUM.length()));
        }

        index = getNextIndex(rnd, len, pswd);
        pswd[index] = ALPHA.charAt(rnd.nextInt(ALPHA.length()));

        for (int i = 0; i < noOfSplChars; i++) {
            index = getNextIndex(rnd, len, pswd);
            pswd[index] = SPL_CHARS.charAt(rnd.nextInt(SPL_CHARS.length()));
        }

        for (int i = 0; i < len; i++) {
            if (pswd[i] == 0) {
                pswd[i] = ALPHA.charAt(rnd.nextInt(ALPHA.length()));
            }
        }

        return pswd;
    }


    private static int getNextIndex(Random rnd, int len, char[] pswd) {
        int index = rnd.nextInt(len);
        while(pswd[index = rnd.nextInt(len)] != 0);
        return index;
    }


}
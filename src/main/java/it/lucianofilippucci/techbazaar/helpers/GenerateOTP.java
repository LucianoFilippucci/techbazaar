package it.lucianofilippucci.techbazaar.helpers;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public class GenerateOTP {
    public static int generateOTP() {
        return ThreadLocalRandom.current().nextInt(100000, 1000000);
    }
}

package com.labledger.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;

public class CodeGenerator {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final AtomicLong SEQ = new AtomicLong(System.currentTimeMillis() % 100000);

    public static String generate(String prefix) {
        String datePart = LocalDate.now().format(DATE_FMT);
        long seq = SEQ.incrementAndGet() % 1_000_000;
        return String.format("%s-%s-%06d", prefix, datePart, seq);
    }
}

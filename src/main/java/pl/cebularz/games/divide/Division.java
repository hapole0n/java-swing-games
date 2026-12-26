package pl.cebularz.games.divide;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;

/** The exact result of a division of two whole numbers, with the repeating digits marked. */
public record Division(boolean negative, BigInteger whole, String digits, String period) {
    private static final int LONGEST = 100_000;

    public static final class BadNumber extends Exception {
        public BadNumber(String what) { super(what); }
    }

    public static BigInteger number(String text) throws BadNumber {
        String t = text.strip().replace(" ", "");
        if (!t.matches("[+-]?\\d{1,60}")) throw new BadNumber(text.isBlank() ? "nothing to divide" : "not a whole number: " + text.strip());
        return new BigInteger(t.startsWith("+") ? t.substring(1) : t);
    }

    /** School division: when a remainder comes back, the digits between its two visits repeat for ever. */
    public static Division of(BigInteger a, BigInteger b) {
        if (b.signum() == 0) throw new ArithmeticException("division by zero");
        boolean negative = a.signum() * b.signum() < 0;
        BigInteger[] qr = a.abs().divideAndRemainder(b.abs());
        BigInteger d = b.abs(), r = qr[1];
        StringBuilder digits = new StringBuilder();
        Map<BigInteger, Integer> seen = new HashMap<>();
        while (r.signum() != 0 && digits.length() < LONGEST) {
            Integer at = seen.putIfAbsent(r, digits.length());
            if (at != null) return new Division(negative, qr[0], digits.substring(0, at), digits.substring(at));
            BigInteger[] step = r.multiply(BigInteger.TEN).divideAndRemainder(d);
            digits.append(step[0]);
            r = step[1];
        }
        return new Division(negative, qr[0], digits.toString(), "");
    }

    /** 1/7 is "0.(142857)", 1/8 is "0.125", 7/2 is "3.5". */
    @Override public String toString() {
        String s = (negative ? "-" : "") + whole;
        if (digits.isEmpty() && period.isEmpty()) return s;
        return s + "." + digits + (period.isEmpty() ? "" : "(" + period + ")");
    }
}

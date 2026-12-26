package pl.cebularz.games.divide;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigInteger;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DivisionTest {
    @ParameterizedTest @CsvSource({"7,2,3.5", "1,7,0.(142857)", "-22,7,-3.(142857)", "1,6,0.1(6)", "10,5,2", "0,9,0", "1,8,0.125", "-1,-3,0.(3)", "5,12,0.41(6)"})
    void knownResults(long a, long b, String expected) { assertEquals(expected, Division.of(BigInteger.valueOf(a), BigInteger.valueOf(b)).toString()); }

    /** The digits with their period are turned back into a fraction and must give the same number. */
    @Test void theResultIsExact() {
        Random r = new Random(2);
        for (int i = 0; i < 3000; i++) {
            BigInteger a = BigInteger.valueOf(r.nextInt(2_000_001) - 1_000_000), b = BigInteger.valueOf(1 + r.nextInt(3000));
            Division d = Division.of(a, b);
            int n = d.digits().length(), k = d.period().length();
            BigInteger ten = BigInteger.TEN.pow(n), nines = k == 0 ? BigInteger.ONE : BigInteger.TEN.pow(k).subtract(BigInteger.ONE);
            BigInteger head = d.whole().multiply(ten).add(n == 0 ? BigInteger.ZERO : new BigInteger(d.digits()));
            BigInteger up = head.multiply(nines).add(k == 0 ? BigInteger.ZERO : new BigInteger(d.period()));
            assertEquals(a.abs().multiply(ten).multiply(nines), up.multiply(b), a + "/" + b);
            assertEquals(a.signum() < 0, d.negative());
        }
    }

    @Test void aPrimeWithALongPeriod() {
        Division d = Division.of(BigInteger.ONE, BigInteger.valueOf(983));
        assertEquals(982, d.period().length());
        assertTrue(d.digits().isEmpty());
    }

    @Test void mistakesAreReported() {
        assertThrows(ArithmeticException.class, () -> Division.of(BigInteger.ONE, BigInteger.ZERO));
        for (String s : new String[]{"", "cat", "1.5", "--2", "1e3"}) assertThrows(Division.BadNumber.class, () -> Division.number(s));
    }
}

package org.example.cli;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.example.Main;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Drives the real program through its terminal, exactly as a user would type. */
class CliScenarioTest {

    private static final String[] CUSTOMER_LOGIN = {"1", "2", "ali@shop.com", "Customer@1234"};
    private static final String[] ADMIN_LOGIN = {"1", "2", "admin@shop.com", "Admin@1234"};

    @Test
    void customerBuysAProductAfterADeclinedCard() {
        String output = run(CUSTOMER_LOGIN,
                "4", "3", "2", "Home", "Ali", "09121234567", "Iran", "Tehran", "Hafez", "1591634311", "y", "0", "0",
                "1", "8", "P-1", "2", "0",
                "3", "1", "", "y", "y", "1234567812345670", "2", "O-1", "1234567812345678", "5", "O-1", "0",
                "5", "0");
        assertTrue(output.contains("Payment failed: The card was declined by the bank."));
        assertTrue(output.contains("Payment successful. Order O-1 is now in 'Paid' status."));
        assertTrue(output.contains("Final amount: 90,000,000 Toman"));
        assertTrue(output.contains("Goodbye!"));
    }

    @Test
    void absurdPriceIsReportedInsteadOfCrashing() {
        String output = run(ADMIN_LOGIN,
                "1", "2", "Phone", "", "1e999999999", "1", "C-1", "", "", "0", "3", "0");
        assertTrue(output.contains("Error: Amount has too many digits."));
        assertTrue(output.contains("Goodbye!"));
    }

    @Test
    void guestsSeeNoCustomerActions() {
        String output = run(new String[0], "2", "1", "0", "0");
        assertTrue(output.contains("Asus ZenBook Laptop"));
        assertFalse(output.contains("Add product to cart"));
    }

    @Test
    void closedInputEndsTheProgramCleanly() {
        assertTrue(run(new String[0], "2").contains("Input closed; the program has ended."));
    }

    private static String run(String[] login, String... lines) {
        String script = String.join("\n", login) + (login.length == 0 ? "" : "\n") + String.join("\n", lines) + "\n";
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
            Main.main(new String[0]);
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
        return captured.toString(StandardCharsets.UTF_8);
    }
}

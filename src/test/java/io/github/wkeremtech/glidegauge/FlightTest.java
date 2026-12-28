package io.github.wkeremtech.glidegauge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class FlightTest {
    @Test
    void newWingsLastAsLongAsInTheGame() {
        assertEquals("7:11", Flight.clock(Flight.secondsLeft(432, 0, 0)));
        assertEquals("28:44", Flight.clock(Flight.secondsLeft(432, 0, 3)));
        assertEquals(0, Flight.secondsLeft(432, 431, 3));
        assertEquals(0, Flight.secondsLeft(432, 432, 0));
    }

    @Test
    void longFlightsShowHours() {
        assertEquals("1:01:05", Flight.clock(3665));
    }

    @Test
    void warnsOnlyWhenItWouldHurt() {
        assertTrue(Flight.pullUp(20, -1.5, 2));
        assertFalse(Flight.pullUp(200, -1.5, 2), "far away");
        assertFalse(Flight.pullUp(5, -0.2, 1), "gentle landing");
        assertFalse(Flight.pullUp(5, 0.4, 1), "climbing");
    }
}

package org.xbt.wallet;
import org.junit.Test;
import static org.junit.Assert.*;
public class CloseRecordTest {
    @Test public void nothingRecordedAllowsBoth() {
        assertTrue(CloseRecord.allowsCooperative("")); assertTrue(CloseRecord.allowsForce(""));
        assertTrue(CloseRecord.allowsCooperative(null)); assertTrue(CloseRecord.allowsForce(null));
    }
    @Test public void stalledCooperativeCloseStillAllowsForceClose() {
        for (String record : new String[] { CloseRecord.COOPERATIVE_REQUESTED, CloseRecord.WAITING_FOR_PEER }) {
            assertFalse(CloseRecord.allowsCooperative(record));
            assertTrue(CloseRecord.allowsForce(record));
        }
    }
    @Test public void forceCloseInFlightOrBroadcastBlocksBoth() {
        for (String record : new String[] { CloseRecord.FORCE_REQUESTED, CloseRecord.BROADCAST }) {
            assertFalse(CloseRecord.allowsCooperative(record));
            assertFalse(CloseRecord.allowsForce(record));
        }
    }
    @Test public void failedRequestCanBeRetried() {
        String record = CloseRecord.needsChecking("peer is offline");
        assertTrue(CloseRecord.allowsCooperative(record)); assertTrue(CloseRecord.allowsForce(record));
        assertTrue(CloseRecord.allows(record, false)); assertTrue(CloseRecord.allows(record, true));
    }
    @Test public void requestedTextMatchesKind() {
        assertEquals(CloseRecord.FORCE_REQUESTED, CloseRecord.requested(true));
        assertEquals(CloseRecord.COOPERATIVE_REQUESTED, CloseRecord.requested(false));
    }
}

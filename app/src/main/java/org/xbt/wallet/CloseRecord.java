package org.xbt.wallet;

/** The close request recorded for a channel, and what it still blocks while the node lists that channel as open. */
final class CloseRecord {
    static final String COOPERATIVE_REQUESTED = "Close requested. Check Channels for confirmation progress.";
    static final String FORCE_REQUESTED = "Force close requested. Check Channels for confirmation progress.";
    static final String WAITING_FOR_PEER = "Close requested. Waiting for the peer.";
    static final String BROADCAST = "Closing transaction broadcast. Waiting for confirmation.";
    static final String NEEDS_CHECKING = "Close status needs checking: ";
    private CloseRecord() {}

    static String requested(boolean force) { return force ? FORCE_REQUESTED : COOPERATIVE_REQUESTED; }
    static String needsChecking(String reason) { return NEEDS_CHECKING + reason + ". Refresh Channels before attempting anything else."; }

    /** A cooperative close may be submitted when nothing is recorded, or when the recorded request ended in an error. */
    static boolean allowsCooperative(String record) {
        return record == null || record.isEmpty() || record.startsWith(NEEDS_CHECKING);
    }

    /**
     * A force close is the way out of a cooperative close that stalled, so a cooperative request that has not
     * reached broadcast does not block it. A force close already in flight, or a broadcast closing transaction, does.
     */
    static boolean allowsForce(String record) {
        return allowsCooperative(record) || COOPERATIVE_REQUESTED.equals(record) || WAITING_FOR_PEER.equals(record);
    }

    static boolean allows(String record, boolean force) { return force ? allowsForce(record) : allowsCooperative(record); }
}

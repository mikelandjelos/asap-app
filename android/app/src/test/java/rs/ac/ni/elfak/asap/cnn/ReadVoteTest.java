package rs.ac.ni.elfak.asap.cnn;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;

public final class ReadVoteTest {

    private static final List<String> NONE = Collections.emptyList();

    @Test
    public void agreementWinsOverAGhost() {
        // notebook 09's real case: the right value plus a check-digit-valid ghost from another scan line
        assertEquals("3100880281425", ReadVote.vote(Arrays.asList("3100880281425", "0108910271425"),
                Collections.singletonList("3100880281425")));
    }

    @Test
    public void singleUnambiguousReadIsAccepted() {
        assertEquals("4006381333931", ReadVote.vote(Collections.singletonList("4006381333931"), NONE));
        assertEquals("4006381333931", ReadVote.vote(NONE, Collections.singletonList("4006381333931")));
    }

    @Test
    public void conflictIsRejected() {
        assertNull(ReadVote.vote(Collections.singletonList("4006381333931"), Collections.singletonList("3100880281425")));
        assertNull(ReadVote.vote(Arrays.asList("4006381333931", "3100880281425"), NONE));
    }

    @Test
    public void upcAAndItsEan13FormAgree() {
        assertEquals("036000291452", ReadVote.vote(Collections.singletonList("036000291452"),
                Collections.singletonList("0036000291452")));
    }

    @Test
    public void invalidCheckDigitsDoNotVote() {
        assertEquals("4006381333931", ReadVote.vote(Arrays.asList("4006381333931", "4006381333932"), NONE));
    }

    @Test
    public void confirmerNeedsTwoReadsInTheWindow() {
        ReadVote.Confirmer c = new ReadVote.Confirmer();
        assertNull(c.offer("4006381333931"));
        assertNull(c.offer(null));
        assertNull(c.offer(null));
        assertEquals("4006381333931", c.offer("4006381333931"));  // 2 reads within 5 frames, gaps allowed
    }

    @Test
    public void confirmerForgetsOldReads() {
        ReadVote.Confirmer c = new ReadVote.Confirmer();
        assertNull(c.offer("4006381333931"));
        for (int i = 0; i < 4; i++) {
            assertNull(c.offer(null));
        }
        assertNull(c.offer("4006381333931"));  // the first read left the 5-frame window
    }

    @Test
    public void confirmerRejectsAConflictInTheWindow() {
        ReadVote.Confirmer c = new ReadVote.Confirmer();
        assertNull(c.offer("4006381333931"));
        assertNull(c.offer("9788652108633"));  // a ghost or a second code in view
        assertNull(c.offer("4006381333931"));  // blocked while the conflicting read is in the window
        assertNull(c.offer("4006381333931"));
        assertNull(c.offer(null));
        assertNull(c.offer(null));             // the conflicting read has now left the window
        assertEquals("4006381333931", c.offer("4006381333931"));
    }
}

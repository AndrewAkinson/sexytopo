package org.hwyl.sexytopo.comms.scanner;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.io.ByteArrayOutputStream;
import org.junit.Test;

public class BleScannerConnectionTest {

    private static byte[] frame(int length) {
        byte[] bytes = new byte[length];
        for (int i = 0; i < length; i++) {
            bytes[i] = (byte) i;
        }
        return bytes;
    }

    @Test
    public void testChunksAreNoMoreThan512AtMtu517() {
        byte[] message = frame(1300);
        ByteArrayOutputStream joined = new ByteArrayOutputStream();
        int index = 0;
        for (byte[] part;
                (part = BleScannerConnection.chunk(message, index, 514)) != null;
                index++) {
            assertEquals(Math.min(512, 1300 - index * 512), part.length);
            joined.write(part, 0, part.length);
        }
        assertEquals(3, index);
        assertArrayEquals(message, joined.toByteArray());
    }

    @Test
    public void testSmallerMtuIsKept() {
        assertEquals(20, BleScannerConnection.chunk(frame(100), 0, 20).length);
    }

    @Test
    public void testNothingAfterTheLastPart() {
        assertNull(BleScannerConnection.chunk(frame(512), 1, 514));
    }
}

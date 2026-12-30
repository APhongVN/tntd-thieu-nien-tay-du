package vn.aphongvn.phong.api;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Hồi quy IDEA-0033: ItemCodec chỉ chấp nhận v2 (serializeAsBytes), từ chối dữ liệu Java-serialization cũ. */
class ItemCodecTest {

    @Test
    void rejectsLegacyJavaSerializationPayloads() {
        assertNull(ItemCodec.decode("rO0ABXNyABFqYXZhLnV0aWwuSGFzaFNldA=="), "từ chối stream Java cũ (magic rO0A)");
        assertNull(ItemCodec.decode(null));
        assertNull(ItemCodec.decode(""));
        assertNull(ItemCodec.decode("v2:not-base64!!"));
        assertFalse(ItemCodec.isV2("rO0A"));
    }

    @Test
    void nullItemEncodesEmpty() {
        assertEquals("", ItemCodec.encode(null));
        assertFalse(ItemCodec.isV2(""));
    }

    @Test
    void v2PrefixRecognized() {
        assertTrue(ItemCodec.isV2("v2:AAAA"));
        assertFalse(ItemCodec.isV2("v2:"));
    }
}

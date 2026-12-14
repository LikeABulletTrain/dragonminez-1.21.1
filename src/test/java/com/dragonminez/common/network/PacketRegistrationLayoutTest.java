package com.dragonminez.common.network;

import com.dragonminez.compat.network.simple.SimpleChannel;
import org.junit.jupiter.api.Test;
import java.nio.charset.StandardCharsets;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class PacketRegistrationLayoutTest {
    @Test
    void preservesEveryOriginalPacketIncludingQualifiedAndNestedTypes() throws Exception {
        if (NetworkHandler.INSTANCE == null) NetworkHandler.register();
        var field = SimpleChannel.class.getDeclaredField("pending");
        field.setAccessible(true);
        List<?> registrations = (List<?>) field.get(NetworkHandler.INSTANCE);
        try (var input = getClass().getResourceAsStream("/network-layout-2.2.1.txt")) {
            assertNotNull(input);
            for (String line : new String(input.readAllBytes(), StandardCharsets.UTF_8).split("\\R")) {
                if (line.isBlank() || line.startsWith("#")) continue;
                String[] expected = line.split(" ", 2);
                int index = Integer.parseInt(expected[0]);
                Object registration = registrations.get(index);
                var type = registration.getClass().getDeclaredMethod("type"); type.setAccessible(true);
                var id = registration.getClass().getDeclaredMethod("id"); id.setAccessible(true);
                String name = ((Class<?>) type.invoke(registration)).getCanonicalName();
                assertTrue(name.equals(expected[1]) || name.endsWith("." + expected[1]),
                        "Packet " + index + " expected " + expected[1] + " but found " + name);
                assertEquals(index, id.invoke(registration));
            }
        }
        assertEquals(155, registrations.size(), "147 existing packets and eight new feature packets");
    }
}

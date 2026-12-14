package com.dragonminez.compat.network;

import com.dragonminez.compat.network.simple.SimpleChannel;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NetworkRegistryCompatibilityTest {
    @Test
    void refreshesDeferredProtocolAndStillRejectsInvalidVersions() {
        var version = new java.util.concurrent.atomic.AtomicReference<>("1.0");
        SimpleChannel channel = NetworkRegistry.newSimpleChannel(
                ResourceLocation.fromNamespaceAndPath("dragonminez", "deferred_protocol_test"),
                version::get, value -> value.equals("1.0") || value.equals("2.0"),
                value -> value.equals("1.0") || value.equals("2.0"));
        version.set("2.0");
        assertEquals("2.0", channel.protocolVersion());
        version.set("3.0");
        try { assertThrows(IllegalStateException.class, channel::protocolVersion); }
        finally { version.set("2.0"); }
    }
    @Test
    void legacyFactoryReturnsAReadyChannel() {
        Object result = NetworkRegistry.newSimpleChannel(
                ResourceLocation.fromNamespaceAndPath("dragonminez", "legacy_factory_test"),
                () -> "1.0", "1.0"::equals, "1.0"::equals);

        SimpleChannel channel = assertInstanceOf(SimpleChannel.class, result);
        assertEquals("1.0", channel.protocolVersion());
        assertFalse(channel.acceptsClientVersion("2.0"));
    }

    @Test
    void channelRetainsStrictCompatibilityPredicates() {
        SimpleChannel channel = NetworkRegistry.ChannelBuilder
                .named(ResourceLocation.fromNamespaceAndPath("dragonminez", "compatibility_test"))
                .networkProtocolVersion(() -> "1.0")
                .clientAcceptedVersions("1.0"::equals)
                .serverAcceptedVersions("1.0"::equals)
                .simpleChannel();

        assertEquals("1.0", channel.protocolVersion());
        assertTrue(channel.acceptsClientVersion("1.0"));
        assertTrue(channel.acceptsServerVersion("1.0"));
        assertFalse(channel.acceptsClientVersion("0.9"));
        assertFalse(channel.acceptsServerVersion("2.0"));
    }

    @Test
    void channelRejectsIncompleteOrSelfIncompatibleConfiguration() {
        var incomplete = NetworkRegistry.ChannelBuilder
                .named(ResourceLocation.fromNamespaceAndPath("dragonminez", "incomplete"))
                .networkProtocolVersion(() -> "1.0");
        assertThrows(IllegalStateException.class, incomplete::simpleChannel);

        var incompatible = NetworkRegistry.ChannelBuilder
                .named(ResourceLocation.fromNamespaceAndPath("dragonminez", "incompatible"))
                .networkProtocolVersion(() -> "1.0")
                .clientAcceptedVersions("2.0"::equals)
                .serverAcceptedVersions("1.0"::equals);
        assertThrows(IllegalArgumentException.class, incompatible::simpleChannel);
    }
}

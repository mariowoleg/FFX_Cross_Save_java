package com.mariowolegg.ffx_cross_saver.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ffx")
public record FfxProperties(
        Crc crc,
        Checksum checksum,
        Paths paths,
        SwitchData switchData,
        Defaults defaults
) {

    public record Crc(
            int seed,
            int startOffset,
            int endFfx
    ) {}

    public record Checksum(
            int locA,
            int locB
    ) {}

    public record Paths(
            String documentsDir,
            String steamSavesPath,
            String outputDir,
            String outputFilename
    ) {}

    public record SwitchData(
            String prefixBytes,
            int fileSize
    ) {
        public byte[] prefixBytesAsArray() {
            String[] hex = prefixBytes.split(" ");
            byte[] bytes = new byte[hex.length];
            for (int i = 0; i < hex.length; i++) {
                bytes[i] = (byte) Integer.parseInt(hex[i], 16);
            }
            return bytes;
        }
    }

    public record Defaults(
            String defaultSlotName,
            String defaultUserId,
            String sourcePlatform
    ) {}
}


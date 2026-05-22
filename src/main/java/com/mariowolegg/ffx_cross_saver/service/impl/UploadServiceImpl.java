package com.mariowolegg.ffx_cross_saver.service.impl;

import com.mariowolegg.ffx_cross_saver.config.FfxProperties;
import com.mariowolegg.ffx_cross_saver.service.UploadService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Comparator;
import java.util.stream.Stream;

@Service
public class UploadServiceImpl implements UploadService {
    private static final Logger logger = LoggerFactory.getLogger(UploadServiceImpl.class);

    private final FfxProperties ffxProperties;

    public UploadServiceImpl(FfxProperties ffxProperties){
        this.ffxProperties = ffxProperties;
    }

    public void handle_data(){
        logger.info("Entrando en el handle_data");

        Path latest_save = get_latest_steam_save();

        String slot_name = ffxProperties.defaults().defaultSlotName();
    }

    private Path get_latest_steam_save(){
        String pattern = "glob:**/ffx_*";
        Path steam_path = Paths.get(ffxProperties.paths().steamSavesPath());

        if(!steam_path.toFile().exists()){
            logger.error("No existe el directorio de steam saves");
            return null;
        }

        PathMatcher matcher = FileSystems.getDefault().getPathMatcher(pattern);

        try(Stream<Path> stream = Files.walk(steam_path)){
            return stream.filter(Files::isRegularFile)
                    .filter(matcher::matches)
                    .max(Comparator.comparingLong(UploadServiceImpl::lastModified))
                    .orElseThrow(() -> new IllegalStateException("No se encontraron archivos"));
        }catch (IOException e){
            logger.error("Error al leer el directorio de steam saves");
            return null;
        }
    }

    private byte[] convert_steam_to_switch(Path latest_save_path) {
        byte[] bytes;

        try {
            bytes = Files.readAllBytes(latest_save_path);
        } catch (IOException e) {
            logger.error("Error al leer el archivo de steam");
            return null;
        }

        // 1. Anadir cabecera Switch.
        byte[] prefixBytes = ffxProperties.switchData().prefixBytesAsArray();
        byte[] converted_data = new byte[prefixBytes.length + bytes.length];
        System.arraycopy(prefixBytes, 0, converted_data, 0, prefixBytes.length);
        System.arraycopy(bytes, 0, converted_data, prefixBytes.length, bytes.length);

        // 2. Ajustar tamano (padding/trimming).
        if (converted_data.length != ffxProperties.switchData().fileSize())
            converted_data = Arrays.copyOf(converted_data, ffxProperties.switchData().fileSize());

        // 3. Recalcular y aplicar checksum.
        return apply_checksum(converted_data);
    }

    private byte[] apply_checksum(byte[] data){
        ChecksumBytes checksum = computeChecksum(data);

        data[ffxProperties.checksum().locA()] = (byte) checksum.lower();
        data[ffxProperties.checksum().locA() + 1] = (byte) checksum.upper();
        data[ffxProperties.checksum().locB()] = (byte) checksum.lower();
        data[ffxProperties.checksum().locB() + 1] = (byte) checksum.upper();

        return data;
    }

    private ChecksumBytes computeChecksum(byte[] data) {
        int[] table = generateCrc16Table();
        int checksum = ffxProperties.crc().seed();

        for (int i = ffxProperties.crc().startOffset(); i < ffxProperties.crc().endFfx(); i++) {
            int index;

            if (i == ffxProperties.checksum().locB() || i == ffxProperties.checksum().locB() + 1) {
                index = (checksum >> 8);
            } else {
                int byteVal = data[i] & 0xFF;
                index = (checksum >> 8) ^ byteVal;
            }

            index &= 0xFF;

            checksum = (checksum << 8) ^ table[index];
            checksum &= 0xFFFF;
        }

        checksum = checksum ^ ffxProperties.crc().seed();

        return new ChecksumBytes(
                checksum & 0xFF,
                checksum >> 8
        );
    }

    private static int[] generateCrc16Table() {
        int generator = 0x1021;
        int[] crc16Table = new int[256];

        for (int dividend = 0; dividend < 256; dividend++) {
            int currentByte = (dividend << 8) & 0xFFFF;

            for (int i = 0; i < 8; i++) {
                if ((currentByte & 0x8000) != 0) {
                    currentByte = (currentByte << 1) ^ generator;
                } else {
                    currentByte = currentByte << 1;
                }

                currentByte &= 0xFFFF;
            }

            crc16Table[dividend] = currentByte;
        }

        // Bug conocido del algoritmo original de FFX.
        crc16Table[255] = 0x0;

        return crc16Table;
    }

    static long lastModified(Path p) {
        try {
            return Files.getLastModifiedTime(p).toMillis();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private record ChecksumBytes(int lower, int upper) {
    }
}

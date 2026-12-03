package com.example.tutormatch.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;
import java.util.UUID;

@Component
public class CvStorage {
    private static final Logger log = LoggerFactory.getLogger(CvStorage.class);
    private static final long SIZE_LIMIT = 5 * 1024 * 1024;
    private static final byte[] PDF_SIGNATURE = "%PDF-".getBytes(StandardCharsets.US_ASCII);
    private final Path directory;

    CvStorage(@Value("${app.upload.dir:uploads}") String directory) {
        this.directory = Path.of(directory).toAbsolutePath().normalize();
    }

    String store(MultipartFile upload) {
        String filename = upload.getOriginalFilename();
        if (upload.getSize() > SIZE_LIMIT || filename == null || !filename.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            throw new IllegalArgumentException("Chỉ tải lên tệp PDF dung lượng tối đa 5 MB.");
        }

        String storedName = UUID.randomUUID() + ".pdf";
        Path target = resolve(storedName);
        try (InputStream input = upload.getInputStream()) {
            if (!Arrays.equals(input.readNBytes(PDF_SIGNATURE.length), PDF_SIGNATURE)) {
                throw new IllegalArgumentException("Tệp tải lên phải là PDF.");
            }
            Files.createDirectories(directory);
            try (var output = Files.newOutputStream(target)) {
                output.write(PDF_SIGNATURE);
                input.transferTo(output);
            }
            return storedName;
        } catch (IOException failure) {
            delete(storedName);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Không thể lưu tệp CV.", failure);
        }
    }

    public Resource load(String storedName) {
        if (storedName == null || !storedName.matches("[a-f0-9-]{36}\\.pdf")) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        Path target = resolve(storedName);
        if (Files.isSymbolicLink(target) || !Files.isRegularFile(target) || !Files.isReadable(target)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return new FileSystemResource(target);
    }

    void delete(String storedName) {
        if (storedName == null || !storedName.matches("[a-f0-9-]{36}\\.pdf")) {
            return;
        }
        try {
            Files.deleteIfExists(resolve(storedName));
        } catch (IOException failure) {
            log.warn("Could not remove stored CV {}", storedName, failure);
        }
    }

    private Path resolve(String storedName) {
        return directory.resolve(storedName);
    }
}

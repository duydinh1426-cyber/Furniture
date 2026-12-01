package util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

import javax.imageio.IIOException;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import exception.ImageUploadException;
import jakarta.servlet.http.Part;

public final class ProductImageStorage {
    private static final long MAX_IMAGE_SIZE = 5L * 1024 * 1024;
    private static final long MAX_PIXEL_COUNT = 20_000_000L;
    private static final int MAX_DIMENSION = 8_000;
    private static final String URL_PREFIX = "/product-images/";
    private static final Pattern FILE_NAME_PATTERN = Pattern.compile(
            "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.(jpg|png|gif)");

    private ProductImageStorage() {
    }

    public static String store(Part part) throws IOException, ImageUploadException {
        if (part == null || part.getSize() == 0) {
            throw new ImageUploadException("Vui lòng chọn ảnh sản phẩm.");
        }
        if (part.getSize() > MAX_IMAGE_SIZE) {
            throw new ImageUploadException("Ảnh sản phẩm không được vượt quá 5 MB.");
        }

        String extension = detectImageExtension(part);
        String fileName = UUID.randomUUID() + "." + extension;
        Path directory = imageDirectory();
        Files.createDirectories(directory);
        Path destination = directory.resolve(fileName);

        try (InputStream input = part.getInputStream()) {
            Files.copy(input, destination);
        } catch (IOException e) {
            try {
                Files.deleteIfExists(destination);
            } catch (IOException cleanupError) {
                e.addSuppressed(cleanupError);
            }
            throw e;
        }
        return URL_PREFIX + fileName;
    }

    public static Path resolveImage(String fileName) {
        if (fileName == null || !FILE_NAME_PATTERN.matcher(fileName).matches()) {
            throw new IllegalArgumentException("Invalid product image name.");
        }
        Path directory = imageDirectory();
        Path image = directory.resolve(fileName).normalize();
        if (!image.startsWith(directory)) {
            throw new IllegalArgumentException("Invalid product image path.");
        }
        return image;
    }

    public static String contentType(String fileName) {
        if (fileName == null) {
            throw new IllegalArgumentException("Image name must not be null.");
        }
        if (fileName.endsWith(".jpg")) {
            return "image/jpeg";
        }
        if (fileName.endsWith(".png")) {
            return "image/png";
        }
        if (fileName.endsWith(".gif")) {
            return "image/gif";
        }
        throw new IllegalArgumentException("Unsupported product image type.");
    }

    public static void deleteManagedImage(String imageUrl) throws IOException {
        if (imageUrl == null || !imageUrl.startsWith(URL_PREFIX)) {
            return;
        }
        String fileName = imageUrl.substring(URL_PREFIX.length());
        Files.deleteIfExists(resolveImage(fileName));
    }

    private static String detectImageExtension(Part part) throws IOException, ImageUploadException {
        try (InputStream input = part.getInputStream();
             ImageInputStream imageInput = ImageIO.createImageInputStream(input)) {
            if (imageInput == null) {
                throw new ImageUploadException("Tệp tải lên không phải ảnh hợp lệ.");
            }

            Iterator<ImageReader> readers = ImageIO.getImageReaders(imageInput);
            if (!readers.hasNext()) {
                throw new ImageUploadException("Chỉ chấp nhận ảnh JPEG, PNG hoặc GIF.");
            }

            ImageReader reader = readers.next();
            try {
                reader.setInput(imageInput, true, true);
                String format = reader.getFormatName().toLowerCase(Locale.ROOT);
                String extension = switch (format) {
                    case "jpg", "jpeg" -> "jpg";
                    case "png" -> "png";
                    case "gif" -> "gif";
                    default -> throw new ImageUploadException("Chỉ chấp nhận ảnh JPEG, PNG hoặc GIF.");
                };

                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width <= 0 || height <= 0
                        || width > MAX_DIMENSION
                        || height > MAX_DIMENSION
                        || (long) width * height > MAX_PIXEL_COUNT) {
                    throw new ImageUploadException("Kích thước ảnh vượt quá giới hạn cho phép.");
                }
                return extension;
            } catch (IIOException e) {
                throw new ImageUploadException("Tệp tải lên không phải ảnh hợp lệ.", e);
            } finally {
                reader.dispose();
            }
        }
    }

    private static Path imageDirectory() {
        String configuredDirectory = System.getProperty("furniture.upload.dir");
        Path directory = configuredDirectory == null || configuredDirectory.isBlank()
                ? Path.of(System.getProperty("user.home", "."), "furniture-shop", "product-images")
                : Path.of(configuredDirectory);
        return directory.toAbsolutePath().normalize();
    }
}

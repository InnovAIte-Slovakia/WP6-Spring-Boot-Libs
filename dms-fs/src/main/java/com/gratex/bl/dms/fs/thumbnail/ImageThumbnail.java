// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.dms.fs.thumbnail;

import com.gratex.bl.interfaces.persistence.dms.DmsThumbnail;
import com.gratex.bl.interfaces.persistence.dms.FileInfo;
import lombok.extern.slf4j.Slf4j;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.FileImageInputStream;
import javax.imageio.stream.ImageInputStream;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Iterator;
import java.util.Set;

/**
 * Thumbnail provider that renders a PNG thumbnail from raster images using the JDK image I/O stack.
 *
 * <p>Only files whose content type or extension indicates an image are processed, and images whose
 * area exceeds {@link #maxSize} pixels are skipped to avoid excessive memory consumption. The generated
 * thumbnail is scaled proportionally so its longest edge equals the requested size.</p>
 */
@Slf4j
public class ImageThumbnail implements DmsThumbnail {

    /** Default maximum accepted source image area in pixels. */
    private static final int DEFAULT_MAX_PIXELS = 3000 * 3000;
    /** File extensions considered to be images even when the content type is not {@code image/*}. */
    private static final Set<String> IMAGE_EXTENSIONS = Set.of("jpeg", "jpg", "png", "gif", "bmp", "wbmp");

    /** Maximum accepted source image area in pixels; larger images are not thumbnailed. */
    private final int maxSize;

    /** Creates a provider that accepts source images up to the default {@link #DEFAULT_MAX_PIXELS} area. */
    public ImageThumbnail() {
        this(DEFAULT_MAX_PIXELS);
    }

    /**
     * Creates a provider with a custom maximum accepted source image area.
     *
     * @param maxSize maximum source image area in pixels; larger images are not thumbnailed
     */
    public ImageThumbnail(int maxSize) {
        this.maxSize = maxSize;
    }

    /**
     * Returns the content type of the thumbnails produced by this provider.
     *
     * @return always {@code image/png}
     */
    @Override
    public String contentType() {
        return "image/png";
    }

    /**
     * Width and height of an image in pixels.
     *
     * @param width  image width in pixels
     * @param height image height in pixels
     */
    public record Dim(int width, int height) {
        /**
         * Returns the image area.
         *
         * @return {@code width * height} in pixels
         */
        public long size() {
            return (long) width * height;
        }
    }

    /**
     * Reads the pixel dimensions of an image using the reader registered for the given suffix.
     *
     * @param imgFile image file to inspect
     * @param suffix  image suffix such as {@code png} or {@code jpg}
     * @return the image dimensions, or {@code null} when no reader can decode the image
     */
    public Dim dimension(File imgFile, String suffix) {
        Iterator<ImageReader> iter = ImageIO.getImageReadersBySuffix(suffix);
        while (iter.hasNext()) {
            ImageReader reader = iter.next();
            try (ImageInputStream stream = new FileImageInputStream(imgFile)) {
                reader.setInput(stream);
                int width = reader.getWidth(reader.getMinIndex());
                int height = reader.getHeight(reader.getMinIndex());
                return new Dim(width, height);
            } catch (Exception exc) {
                log.debug(exc.getMessage(), exc);
            } finally {
                reader.dispose();
            }
        }
        return null;
    }

    /**
     * Decides whether a document should receive a thumbnail.
     *
     * <p>A document qualifies when its content type starts with {@code image/} or its extension is a
     * known image extension. When the extension is known the image area must not exceed
     * {@link #maxSize}; when the content type is an image but the extension cannot be determined, the
     * size check is skipped because no image reader can be selected.</p>
     *
     * @param fi   metadata of the document
     * @param data written content file
     * @return {@code true} when a thumbnail can be generated
     */
    public boolean checkImage(FileInfo fi, File data) {
        String ext = extensionOf(fi);
        if (isImageContentType(fi.contentType())) {
            return ext == null || withinMaxSize(data, ext);
        }
        if (ext != null && IMAGE_EXTENSIONS.contains(ext)) {
            return withinMaxSize(data, ext);
        }
        return false;
    }

    /**
     * Extracts the lowercase extension from the document file name.
     *
     * @param fi metadata of the document
     * @return the extension without the leading dot, or {@code null} when the name has none
     */
    private static String extensionOf(FileInfo fi) {
        String nm = fi.fileName();
        if (nm == null) {
            return null;
        }
        int ind = nm.lastIndexOf('.');
        return ind > 0 ? nm.substring(ind + 1).toLowerCase() : null;
    }

    /**
     * Checks whether a content type denotes an image.
     *
     * @param contentType content type to test, may be {@code null}
     * @return {@code true} when the content type starts with {@code image/}
     */
    private static boolean isImageContentType(String contentType) {
        return contentType != null && contentType.toLowerCase().startsWith("image/");
    }

    /**
     * Checks whether an image fits within {@link #maxSize} pixels.
     *
     * @param data content file of the document
     * @param ext  image extension used to select a reader
     * @return {@code true} when the dimensions are unknown or their area does not exceed the limit
     */
    private boolean withinMaxSize(File data, String ext) {
        Dim d = dimension(data, ext);
        return d == null || d.size() <= maxSize;
    }

    /**
     * Generates a PNG thumbnail whose longest edge equals the requested size.
     *
     * <p>Scaling is uniform to preserve the aspect ratio, and bicubic interpolation with anti-aliasing
     * is used for readable downscaled output. When the document is not a supported image, or decoding
     * fails, {@code null} is returned so the caller can continue without a thumbnail.</p>
     *
     * @param fi   metadata of the document
     * @param size requested length of the longest thumbnail edge in pixels
     * @param data written content file
     * @return a stream over the PNG thumbnail, or {@code null} when no thumbnail could be produced
     */
    @Override
    public InputStream create(FileInfo fi, int size, File data) {
        if (!checkImage(fi, data)) {
            return null;
        }
        try (InputStream ins = new FileInputStream(data)) {
            BufferedImage inImg = ImageIO.read(ins);
            int max = Math.max(inImg.getWidth(), inImg.getHeight());
            double scale = (double) size / max;

            int w = (int) Math.round(scale * inImg.getWidth());
            int h = (int) Math.round(scale * inImg.getHeight());

            BufferedImage outImg = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = outImg.createGraphics();
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            try {
                g2d.drawImage(inImg.getScaledInstance(w, h, Image.SCALE_SMOOTH), 0, 0, w, h, null);
            } finally {
                g2d.dispose();
            }

            try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
                ImageIO.write(outImg, "png", os);
                return new ByteArrayInputStream(os.toByteArray());
            }
        } catch (Exception e) {
            log.info(e.getMessage(), e);
            return null;
        }
    }
}

package com.gratex.bl.dms.fs.thumbnail

import com.gratex.bl.dms.fs.DmsTestFixtures
import com.gratex.bl.interfaces.persistence.dms.FileInfo
import groovy.transform.CompileStatic
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

import javax.imageio.ImageIO
import java.awt.image.BufferedImage
import java.nio.file.Files
import java.nio.file.Path
import java.time.LocalDateTime

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Behavior-pinning tests for {@link ImageThumbnail}.
 */
@CompileStatic
class ImageThumbnailTest {

    Path tmp
    File jpg
    ImageThumbnail thumbnail

    @BeforeEach
    void setUp(@TempDir Path dir) {
        tmp = dir
        thumbnail = new ImageThumbnail()
        jpg = DmsTestFixtures.jpeg(tmp, 'hqdefault.jpg', 480, 360).toFile()
    }

    @Test
    void dimensionReadsJpegSize() {
        ImageThumbnail.Dim dim = thumbnail.dimension(jpg, 'jpg')

        assertEquals(480, dim.width())
        assertEquals(360, dim.height())
        assertEquals(480 * 360, dim.size())
    }

    @Test
    void dimensionReturnsNullForAnUnsupportedSuffix() {
        assertNull(thumbnail.dimension(jpg, 'zzz'))
    }

    @Test
    void checkImageAcceptsImageContentType() {
        assertTrue(thumbnail.checkImage(fileInfo('blob', 'image/jpeg'), jpg))
    }

    @Test
    void checkImageAcceptsKnownImageExtension() {
        Path png = png('small.png', 10, 10)

        assertTrue(thumbnail.checkImage(fileInfo('small.png', 'application/octet-stream'), png.toFile()))
    }

    @Test
    void checkImageRejectsNonImage() {
        assertFalse(thumbnail.checkImage(fileInfo('doc.pdf', 'application/pdf'), jpg))
    }

    /**
     * QUIRK: a file with a known image extension whose bytes cannot be decoded is still accepted;
     * dimension() returns null and checkImage falls back to true. Verified at runtime; change only
     * with a deliberate production behavior change.
     */
    @Test
    void checkImageAcceptsAKnownExtensionWhenDimensionsCannotBeRead() {
        Path broken = tmp.resolve('broken.jpg')
        Files.write(broken, 'not an image'.getBytes('UTF-8'))

        assertTrue(thumbnail.checkImage(fileInfo('broken.jpg', 'application/octet-stream'), broken.toFile()))
    }

    /**
     * The pixel budget is an instance setting; a small limit keeps the boundary cheap to reach
     * without a 3000x3000 fixture.
     */
    @Test
    void checkImageHonoursThePixelBudget() {
        File png = png('20x20.png', 20, 20).toFile()

        assertFalse(new ImageThumbnail(100).checkImage(fileInfo('20x20.png', 'image/png'), png))
        assertTrue(new ImageThumbnail(1000).checkImage(fileInfo('20x20.png', 'image/png'), png))
    }

    @Test
    void createDownscalesToTheRequestedLongestSide() {
        File png = png('200x100.png', 200, 100).toFile()

        BufferedImage image = ImageIO.read(thumbnail.create(fileInfo('200x100.png', 'image/png'), 50, png))

        assertEquals(50, image.width)
        assertEquals(25, image.height)
    }

    /**
     * QUIRK: create() also enlarges an image smaller than the requested size; verified at runtime;
     * change only with a deliberate production behavior change.
     */
    @Test
    void createUpscalesAnImageSmallerThanTheRequestedSize() {
        File png = png('100x50.png', 100, 50).toFile()

        BufferedImage image = ImageIO.read(thumbnail.create(fileInfo('100x50.png', 'image/png'), 200, png))

        assertEquals(200, image.width)
        assertEquals(100, image.height)
    }

    @Test
    void createReturnsNullForNonImage() {
        assertNull(thumbnail.create(fileInfo('doc.pdf', 'application/pdf'), 50, jpg))
    }

    /**
     * create() must not throw: a file checkImage() accepts but ImageIO cannot decode ends in the
     * catch block and yields no thumbnail, so FsDms.write can continue without one.
     */
    @Test
    void createReturnsNullWhenTheImageCannotBeDecoded() {
        Path broken = tmp.resolve('broken.jpg')
        Files.write(broken, 'not an image'.getBytes('UTF-8'))

        assertNull(thumbnail.create(fileInfo('broken.jpg', 'application/octet-stream'), 64, broken.toFile()))
    }

    @Test
    void contentTypeIsPng() {
        assertEquals('image/png', thumbnail.contentType())
    }

    // =====================================================================
    // fixtures
    // =====================================================================

    private Path png(String name, int width, int height) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB)
        Path path = tmp.resolve(name)
        ImageIO.write(image, 'png', path.toFile())
        path
    }

    private static FileInfo fileInfo(String name, String contentType) {
        new FileInfo(
                null,
                'id',
                1L,
                name,
                LocalDateTime.of(2020, 3, 4, 10, 0),
                'u1',
                contentType,
                '',
                'hash'
        )
    }
}

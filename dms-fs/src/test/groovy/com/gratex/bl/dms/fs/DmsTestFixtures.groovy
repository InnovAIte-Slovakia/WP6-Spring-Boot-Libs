package com.gratex.bl.dms.fs

import groovy.transform.CompileStatic

import javax.imageio.ImageIO
import java.awt.image.BufferedImage
import java.nio.file.Files
import java.nio.file.Path
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Synthetic stand-ins for the binary fixtures that used to live in {@code src/test/resources}.
 *
 * <p>They satisfy only what the production detection code inspects: the OLE2 compound document
 * signature, the OpenXML ZIP entry names, and a decodeable JPEG raster. They intentionally contain
 * no customer data and are written into a caller supplied {@code @TempDir}, so JUnit removes them
 * automatically.</p>
 */
@CompileStatic
final class DmsTestFixtures {

    /** OLE2 / compound document signature checked by {@link AbstractDms#checkMsOffice}. */
    static final byte[] OLE2 = [0xD0, 0xCF, 0x11, 0xE0, 0xA1, 0xB1, 0x1A, 0xE1] as byte[]

    private DmsTestFixtures() {}

    /** Writes a file that carries the OLE2 header, used for legacy Office and Outlook detection. */
    static Path ole(Path dir, String name) {
        Path path = dir.resolve(name)
        Files.write(path, OLE2)
        path
    }

    /** Writes a minimal ZIP whose only entry is the one {@code AbstractDms} looks for. */
    static Path zipWithEntry(Path dir, String name, String entry) {
        Path path = dir.resolve(name)
        new ZipOutputStream(Files.newOutputStream(path)).withCloseable { ZipOutputStream out ->
            out.putNextEntry(new ZipEntry(entry))
            out.write('<x/>'.getBytes('UTF-8'))
            out.closeEntry()
        }
        path
    }

    /**
     * Writes a decodeable JPEG with the given dimensions, used by the JPEG size and thumbnail tests.
     * An {@code TYPE_INT_RGB} raster is required because the default JPEG writer cannot handle ARGB.
     */
    static Path jpeg(Path dir, String name, int width, int height) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
        Path path = dir.resolve(name)
        ImageIO.write(image, 'jpeg', path.toFile())
        path
    }
}

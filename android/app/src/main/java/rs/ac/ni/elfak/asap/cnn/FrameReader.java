package rs.ac.ni.elfak.asap.cnn;

import androidx.camera.core.ImageProxy;

/** One camera frame in, at most one EAN/UPC value out; the scanner screen confirms values over frames. */
interface FrameReader extends AutoCloseable {

    CnnBarcodeReader.Frame read(ImageProxy image) throws Exception;

    /** Logged as {@code source=…} with every confirmed value, so readers are never mixed in the measurements. */
    String source();
}

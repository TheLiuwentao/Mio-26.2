/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Dio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.dio.client.media;

import java.io.IOException;

public interface MediaSessionSource extends AutoCloseable {
    MediaSnapshot read() throws IOException;
    @Override void close() throws IOException;
}

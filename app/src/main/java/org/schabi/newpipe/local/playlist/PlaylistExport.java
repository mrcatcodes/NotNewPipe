// SPDX-License-Identifier: GPL-3.0-or-later
package org.schabi.newpipe.local.playlist;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

/** Keep small shares inline and leave ample headroom for Android's shared Binder buffer. */
final class PlaylistExport {
    private static final int MAX_INLINE_CHARS = 64 * 1024;
    private static final long MAX_AGE_MS = TimeUnit.DAYS.toMillis(1);

    private PlaylistExport() {
    }

    static boolean needsFile(final String text) {
        // Parcel strings use UTF-16. String.length() already counts surrogate pairs as two.
        return text.length() > MAX_INLINE_CHARS;
    }

    static File write(final File cache, final String text) throws IOException {
        final File directory = new File(cache, "shared-playlists");
        if (!directory.mkdirs() && !directory.isDirectory()) {
            throw new IOException("Unable to create playlist export directory");
        }
        final long cutoff = System.currentTimeMillis() - MAX_AGE_MS;
        final File[] previous = directory.listFiles();
        if (previous != null) {
            for (final File file : previous) {
                if (file.isFile() && file.lastModified() < cutoff) {
                    file.delete(); // Best effort. Android can also evict cache entries.
                }
            }
        }

        final File output = File.createTempFile("playlist-", ".txt", directory);
        try (FileOutputStream stream = new FileOutputStream(output)) {
            stream.write(text.getBytes(StandardCharsets.UTF_8));
        } catch (final IOException error) {
            output.delete();
            throw error;
        }
        return output;
    }
}

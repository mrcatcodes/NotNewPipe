// SPDX-License-Identifier: GPL-3.0-or-later
package org.schabi.newpipe.local.playlist;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class PlaylistExportTest {
    @Rule
    public final TemporaryFolder cache = new TemporaryFolder();

    @Test
    public void parcelLimitCountsUtf16Units() {
        assertFalse(PlaylistExport.needsFile("a".repeat(65536)));
        assertTrue(PlaylistExport.needsFile("a".repeat(65537)));
        assertTrue(PlaylistExport.needsFile("🎵".repeat(32769)));
    }

    @Test
    public void repeatedSharesAreIndependentAndLossless() throws IOException {
        final String text = "音楽 / गाने 🎵\nhttps://example.org/track\n".repeat(5000);
        final File first = PlaylistExport.write(cache.getRoot(), text);
        final File second = PlaylistExport.write(cache.getRoot(), "second");
        assertNotEquals(first, second);
        assertEquals(text, Files.readString(first.toPath(), StandardCharsets.UTF_8));
        assertEquals("second", Files.readString(second.toPath(), StandardCharsets.UTF_8));
    }

    @Test
    public void deletesOnlyExpiredExports() throws IOException {
        final File old = PlaylistExport.write(cache.getRoot(), "old");
        final File other = cache.newFile("unrelated.txt");
        assertTrue(old.setLastModified(1000L));
        assertTrue(other.setLastModified(1000L));
        final File latest = PlaylistExport.write(cache.getRoot(), "new");
        assertFalse(old.exists());
        assertTrue(other.exists());
        assertTrue(latest.exists());
    }
}

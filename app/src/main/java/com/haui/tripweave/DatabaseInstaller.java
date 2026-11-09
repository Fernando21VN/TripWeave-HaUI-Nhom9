package com.haui.tripweave;

import android.content.Context;
import com.haui.tripweave.database.DatabaseHelper;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/** Only for the standalone sample: loads the exact 3-trip SQLite file from the supplied ZIP.
 *  Remove if the team's shared DatabaseHelper is already managing initial data. */
public final class DatabaseInstaller {
    private DatabaseInstaller() {}
    public static void installOnce(Context context) {
        File db = context.getDatabasePath(DatabaseHelper.DATABASE_NAME);
        if (db.exists()) return;
        File dir = db.getParentFile();
        if (dir != null && !dir.exists() && !dir.mkdirs())
            throw new IllegalStateException("Không tạo được thư mục cơ sở dữ liệu");
        try (InputStream in = context.getAssets().open(DatabaseHelper.DATABASE_NAME);
             FileOutputStream out = new FileOutputStream(db)) {
            byte[] buffer = new byte[8192]; int n;
            while ((n = in.read(buffer)) != -1) out.write(buffer, 0, n);
        } catch (Exception ex) {
            db.delete();
            throw new IllegalStateException("Không sao chép được SQLite demo", ex);
        }
    }
}

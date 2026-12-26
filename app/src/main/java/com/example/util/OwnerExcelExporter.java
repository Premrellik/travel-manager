package com.example.util;

import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import com.example.data.entity.Owner;
import com.example.data.repository.Callback;
import com.example.model.OwnerWithCarCount;
import org.dhatim.fastexcel.Workbook;
import org.dhatim.fastexcel.Worksheet;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class OwnerExcelExporter {

    private static final ExecutorService executor = Executors.newSingleThreadExecutor();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    public static void exportOwnersToUri(Context context, Uri uri, List<OwnerWithCarCount> owners, Callback<Integer> callback) {
        executor.execute(() -> {
            try (OutputStream os = context.getContentResolver().openOutputStream(uri)) {
                if (os == null) {
                    if (callback != null) {
                        mainHandler.post(() -> callback.onError(new Exception("Could not open file output stream.")));
                    }
                    return;
                }

                Workbook wb = new Workbook(os, "Travel Manager", "1.0");
                Worksheet ws = wb.newWorksheet("Owner Records");

                // Headers
                ws.value(0, 0, "Owner ID");
                ws.value(0, 1, "Owner Name");
                ws.value(0, 2, "Phone Number");
                ws.value(0, 3, "Age");
                ws.value(0, 4, "Location");
                ws.value(0, 5, "Number of Associated Cars");
                ws.value(0, 6, "Created At");
                ws.value(0, 7, "Updated At");

                for (int c = 0; c < 8; c++) {
                    ws.style(0, c).bold().set();
                }

                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

                int rowCount = owners != null ? owners.size() : 0;
                if (owners != null) {
                    for (int i = 0; i < owners.size(); i++) {
                        OwnerWithCarCount item = owners.get(i);
                        Owner o = item.getOwner();
                        int r = i + 1;

                        ws.value(r, 0, o.getOwnerId());
                        ws.value(r, 1, o.getOwnerName() != null ? o.getOwnerName() : "");

                        // Preserve phone numbers strictly as text
                        ws.style(r, 2).format("@").set();
                        ws.value(r, 2, o.getPhoneNumber() != null ? o.getPhoneNumber() : "");

                        if (o.getAge() != null) {
                            ws.value(r, 3, o.getAge());
                        } else {
                            ws.value(r, 3, "");
                        }

                        ws.value(r, 4, o.getLocation() != null ? o.getLocation() : "");
                        ws.value(r, 5, item.getCarCount());

                        ws.value(r, 6, o.getCreatedAt() > 0 ? sdf.format(new Date(o.getCreatedAt())) : "");
                        ws.value(r, 7, o.getUpdatedAt() > 0 ? sdf.format(new Date(o.getUpdatedAt())) : "");
                    }
                }

                wb.finish();

                if (callback != null) {
                    mainHandler.post(() -> callback.onResult(rowCount));
                }
            } catch (Throwable t) {
                if (callback != null) {
                    mainHandler.post(() -> callback.onError(t));
                }
            }
        });
    }
}

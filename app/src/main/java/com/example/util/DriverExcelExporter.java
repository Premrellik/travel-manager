package com.example.util;

import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import com.example.data.entity.Driver;
import com.example.data.repository.Callback;
import org.dhatim.fastexcel.Workbook;
import org.dhatim.fastexcel.Worksheet;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DriverExcelExporter {

    private static final ExecutorService executor = Executors.newSingleThreadExecutor();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    public static void exportDriversToUri(Context context, Uri uri, List<Driver> drivers, Callback<Integer> callback) {
        executor.execute(() -> {
            try (OutputStream os = context.getContentResolver().openOutputStream(uri)) {
                if (os == null) {
                    if (callback != null) {
                        mainHandler.post(() -> callback.onError(new Exception("Could not open file output stream.")));
                    }
                    return;
                }

                Workbook wb = new Workbook(os, "Travel Manager", "1.0");
                Worksheet ws = wb.newWorksheet("Driver Records");

                // Headers
                ws.value(0, 0, "Driver ID");
                ws.value(0, 1, "Name");
                ws.value(0, 2, "Age");
                ws.value(0, 3, "Experience (Years)");
                ws.value(0, 4, "Location");
                ws.value(0, 5, "Phone Number");
                ws.value(0, 6, "Created At");
                ws.value(0, 7, "Updated At");

                ws.style(0, 0).bold().set();
                ws.style(0, 1).bold().set();
                ws.style(0, 2).bold().set();
                ws.style(0, 3).bold().set();
                ws.style(0, 4).bold().set();
                ws.style(0, 5).bold().set();
                ws.style(0, 6).bold().set();
                ws.style(0, 7).bold().set();

                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

                int rowCount = drivers != null ? drivers.size() : 0;
                if (drivers != null) {
                    for (int i = 0; i < drivers.size(); i++) {
                        Driver d = drivers.get(i);
                        int r = i + 1;

                        ws.value(r, 0, d.getDriverId());
                        ws.value(r, 1, d.getName() != null ? d.getName() : "");
                        ws.value(r, 2, d.getAge());
                        ws.value(r, 3, d.getExperience());
                        ws.value(r, 4, d.getLocation() != null ? d.getLocation() : "");

                        // Preserve phone numbers strictly as text
                        ws.style(r, 5).format("@").set();
                        ws.value(r, 5, d.getPhoneNumber() != null ? d.getPhoneNumber() : "");

                        ws.value(r, 6, d.getCreatedAt() > 0 ? sdf.format(new Date(d.getCreatedAt())) : "");
                        ws.value(r, 7, d.getUpdatedAt() > 0 ? sdf.format(new Date(d.getUpdatedAt())) : "");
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

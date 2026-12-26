package com.example.util;

import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import com.example.data.entity.Car;
import com.example.data.repository.Callback;
import com.example.model.CarWithOwner;
import org.dhatim.fastexcel.Workbook;
import org.dhatim.fastexcel.Worksheet;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CarExcelExporter {

    private static final ExecutorService executor = Executors.newSingleThreadExecutor();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    public static void exportCarsToUri(Context context, Uri uri, List<CarWithOwner> cars, Callback<Integer> callback) {
        executor.execute(() -> {
            try (OutputStream os = context.getContentResolver().openOutputStream(uri)) {
                if (os == null) {
                    if (callback != null) {
                        mainHandler.post(() -> callback.onError(new Exception("Could not open file output stream.")));
                    }
                    return;
                }

                Workbook wb = new Workbook(os, "Travel Manager", "1.0");
                Worksheet ws = wb.newWorksheet("Car Records");

                // Headers
                ws.value(0, 0, "Car ID");
                ws.value(0, 1, "Owner ID");
                ws.value(0, 2, "Owner Name");
                ws.value(0, 3, "Vehicle Registration Number");
                ws.value(0, 4, "Car Name / Make");
                ws.value(0, 5, "Model Year");
                ws.value(0, 6, "Vehicle Location");
                ws.value(0, 7, "Created At");
                ws.value(0, 8, "Updated At");

                for (int c = 0; c < 9; c++) {
                    ws.style(0, c).bold().set();
                }

                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

                int rowCount = cars != null ? cars.size() : 0;
                if (cars != null) {
                    for (int i = 0; i < cars.size(); i++) {
                        CarWithOwner item = cars.get(i);
                        Car car = item.getCar();
                        int r = i + 1;

                        ws.value(r, 0, car.getCarId());

                        if (car.getOwnerId() != null) {
                            ws.value(r, 1, car.getOwnerId());
                        } else {
                            ws.value(r, 1, "");
                        }

                        ws.value(r, 2, item.getOwnerName() != null ? item.getOwnerName() : "Unassigned");

                        // Preserve vehicle registration numbers strictly as text
                        ws.style(r, 3).format("@").set();
                        ws.value(r, 3, car.getVehicleRegistrationNumber() != null ? car.getVehicleRegistrationNumber() : "");

                        ws.value(r, 4, car.getCarName() != null ? car.getCarName() : "");
                        ws.value(r, 5, car.getModelYear());
                        ws.value(r, 6, car.getLocation() != null ? car.getLocation() : "");

                        ws.value(r, 7, car.getCreatedAt() > 0 ? sdf.format(new Date(car.getCreatedAt())) : "");
                        ws.value(r, 8, car.getUpdatedAt() > 0 ? sdf.format(new Date(car.getUpdatedAt())) : "");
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

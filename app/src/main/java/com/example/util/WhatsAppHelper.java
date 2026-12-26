package com.example.util;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.net.URLEncoder;

public class WhatsAppHelper {

    public static final String DEFAULT_ADMIN_NUMBER = "8639400905";

    public static void promptAndSendWhatsApp(Context context, String recipientName, String registeredPhone, String messageText) {
        String regPhoneClean = registeredPhone != null ? registeredPhone.trim() : "";
        boolean hasRegPhone = !regPhoneClean.isEmpty() && !regPhoneClean.replaceAll("[^0-9]", "").equals(DEFAULT_ADMIN_NUMBER);

        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(context)
                .setTitle("Send WhatsApp Confirmation")
                .setNegativeButton("Skip", null);

        if (hasRegPhone) {
            String label = recipientName != null && !recipientName.trim().isEmpty() ? recipientName.trim() : "Registered User";
            builder.setMessage("Registration completed successfully!\nChoose where to send the WhatsApp message:");
            builder.setPositiveButton("Send to " + label, (dialog, which) -> {
                sendWhatsAppMessage(context, regPhoneClean, messageText);
            });
            builder.setNeutralButton("Send to Admin", (dialog, which) -> {
                sendWhatsAppMessage(context, DEFAULT_ADMIN_NUMBER, messageText);
            });
        } else {
            builder.setMessage("Registration completed successfully!\nSend WhatsApp confirmation to Admin (" + DEFAULT_ADMIN_NUMBER + ")?");
            builder.setPositiveButton("Send to Admin", (dialog, which) -> {
                sendWhatsAppMessage(context, DEFAULT_ADMIN_NUMBER, messageText);
            });
        }

        builder.show();
    }

    public static void sendWhatsAppMessage(Context context, String phoneNumber, String messageText) {
        try {
            if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
                Toast.makeText(context, "Phone number is empty.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Strip non-numeric characters for WhatsApp international format
            String cleanedNumber = phoneNumber.replaceAll("[^0-9]", "");
            if (cleanedNumber.length() == 10) {
                // Default Indian country code prefix for 10-digit mobile numbers
                cleanedNumber = "91" + cleanedNumber;
            }

            if (cleanedNumber.isEmpty()) {
                Toast.makeText(context, "Invalid phone number format.", Toast.LENGTH_SHORT).show();
                return;
            }

            String encodedMessage = URLEncoder.encode(messageText, "UTF-8");
            String url = "https://api.whatsapp.com/send?phone=" + cleanedNumber + "&text=" + encodedMessage;

            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(url));
            context.startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(context, "Unable to open WhatsApp: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}

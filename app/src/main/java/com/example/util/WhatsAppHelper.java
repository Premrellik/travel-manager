package com.example.util;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.net.URLEncoder;

public class WhatsAppHelper {

    public static void promptAndSendWhatsApp(Context context, String recipientName, String phoneNumber, String messageText) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            return;
        }

        new MaterialAlertDialogBuilder(context)
                .setTitle("Send WhatsApp Confirmation")
                .setMessage("Registration completed successfully!\n\nWould you like to send a confirmation message to " + recipientName + " (" + phoneNumber + ") via WhatsApp?")
                .setPositiveButton("Send WhatsApp", (dialog, which) -> {
                    sendWhatsAppMessage(context, phoneNumber, messageText);
                })
                .setNegativeButton("Skip", null)
                .show();
    }

    public static void sendWhatsAppMessage(Context context, String phoneNumber, String messageText) {
        try {
            if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
                Toast.makeText(context, "Phone number is empty.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Strip non-numeric characters for WhatsApp international format
            String cleanedNumber = phoneNumber.replaceAll("[^0-9]", "");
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

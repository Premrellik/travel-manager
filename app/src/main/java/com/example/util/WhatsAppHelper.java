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
        boolean hasRegisteredPhone = !regPhoneClean.isEmpty();

        String[] options;
        if (hasRegisteredPhone && !regPhoneClean.equals(DEFAULT_ADMIN_NUMBER)) {
            options = new String[]{
                    "Send to Registered Number (" + recipientName + ": " + regPhoneClean + ")",
                    "Send to Default Admin (" + DEFAULT_ADMIN_NUMBER + ")"
            };
        } else {
            options = new String[]{
                    "Send to Default Admin (" + DEFAULT_ADMIN_NUMBER + ")"
            };
        }

        new MaterialAlertDialogBuilder(context)
                .setTitle("Send WhatsApp Confirmation")
                .setMessage("Registration completed successfully!\nChoose recipient to send confirmation via WhatsApp:")
                .setItems(options, (dialog, which) -> {
                    if (options.length == 2) {
                        if (which == 0) {
                            sendWhatsAppMessage(context, regPhoneClean, messageText);
                        } else {
                            sendWhatsAppMessage(context, DEFAULT_ADMIN_NUMBER, messageText);
                        }
                    } else {
                        sendWhatsAppMessage(context, DEFAULT_ADMIN_NUMBER, messageText);
                    }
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

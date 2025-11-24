package com.example.smsrespnder;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.telephony.SmsMessage;
import android.util.Log;

public class SmsBroadcastReceiver extends BroadcastReceiver {

    private static final String TAG = "SmsReceiver";

    private static final String[] TRIGGER_MESSAGES = {
            "asa na ka?" };

    private static final String ALLOWED_SENDER = "1234";

    @Override
    public void onReceive(Context context, Intent intent) {
        if ("android.provider.Telephony.SMS_RECEIVED".equals(intent.getAction())) {
            Bundle bundle = intent.getExtras();
            if (bundle != null) {
                try {
                    Object[] pdus = (Object[]) bundle.get("pdus");
                    if (pdus != null && pdus.length > 0) {

                        SmsMessage[] messages = new SmsMessage[pdus.length];
                        String senderNum = "";
                        String messageBody = "";

                        for (int i = 0; i < pdus.length; i++) {
                            messages[i] = SmsMessage.createFromPdu((byte[]) pdus[i]);
                            if (i == 0) {
                                senderNum = messages[i].getOriginatingAddress();
                            }
                            messageBody += messages[i].getMessageBody();
                        }

                        String cleanedSenderNum = senderNum.replaceAll("[^0-9]", "");

                        String normalizedMessageBody = messageBody.trim().toLowerCase();

                        boolean messageMatches = false;
                        for (String trigger : TRIGGER_MESSAGES) {
                            if (normalizedMessageBody.contains(trigger.toLowerCase())) {
                                messageMatches = true;
                                break;
                            }
                        }


                        if (messageMatches && cleanedSenderNum.endsWith(ALLOWED_SENDER))
                        {
                            Log.d(TAG, "Authorized location request received from: " + senderNum);

                            LocationHelper locationHelper = new LocationHelper(context);
                            locationHelper.requestLocationAndReply(senderNum);
                        } else {
                            Log.d(TAG, "Unauthorized request ignored. Sender: " + senderNum + ", Msg: " + messageBody);
                        }
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Exception SMS: " + e.getMessage());
                }
            }
        }
    }
}
package cs.mimicry.mimicryfrontend.backendInfo;

public interface OnNotificationActionListener {
    void onNotificationClicked(NotificationModel notification);

    void onNotificationLongPressed(NotificationModel notification);
}

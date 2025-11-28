package cs.mimicry.mimicryfrontend.userInterface.UserProfile.Notifications;

public interface OnNotificationActionListener {
    void onNotificationClicked(NotificationModel notification);

    void onNotificationLongPressed(NotificationModel notification);
}

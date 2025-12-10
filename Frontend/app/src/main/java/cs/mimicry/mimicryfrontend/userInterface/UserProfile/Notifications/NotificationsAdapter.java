package cs.mimicry.mimicryfrontend.userInterface.UserProfile.Notifications;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import cs.mimicry.mimicryfrontend.R;

/**
 * @author Corbyn Huynh
 * Adapter for Notifications recycler in NotificationsActivity. Uses actionListener interface to
 * handle different types of click interactions for a Notification entry.
 */
public class NotificationsAdapter extends RecyclerView.Adapter<NotificationsAdapter.NotificationsViewHolder> {

    private List<NotificationModel> notifications; // list of notifications for display
    private OnNotificationActionListener actionListener; // listener for interactions with notifs

    /**
     * Constructor for NotificationsAdapter. Takes in a list of NotificationModel type objects
     * for display.
     * @param notifications list of notifications to be displayed
     */
    public NotificationsAdapter(List<NotificationModel> notifications) {
        this.notifications = notifications;
    }

    /**
     * Sets an action listener for the adapter
     * @param listener the actionListener for this adapter
     */
    public void setOnNotificationActionListener(OnNotificationActionListener listener) {
        this.actionListener = listener;
    }

    /**
     * adds notification to the adapter
     * @param n notification to be added
     */
    public void addNotification(NotificationModel n) {
        notifications.add(0, n);
        notifyItemInserted(0);
    }

    @NonNull
    @Override
    public NotificationsAdapter.NotificationsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.notification_notif_entry, parent, false);
        return new NotificationsViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationsAdapter.NotificationsViewHolder holder, int position) {

        // sets text for notification object in the recycler view
        NotificationModel currentNotification = notifications.get(position);
        holder.notification_message.setText(currentNotification.getMessage());
        Date notificationDate = new Date(currentNotification.getTimestamp());
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy h:mm a",
                Locale.getDefault());
        String notificiationDateString = sdf.format(notificationDate);
        holder.notification_timestamp.setText(notificiationDateString);

        // set click listener
        holder.itemView.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onNotificationClicked(currentNotification);
            }
        });

        // set long click listener
        holder.itemView.setOnLongClickListener(v -> {
            if (actionListener != null) {
                actionListener.onNotificationLongPressed(currentNotification);
            }
            return true;
        });

    }

    @Override
    public int getItemCount() {
        return notifications.size();
    }

    static class NotificationsViewHolder extends RecyclerView.ViewHolder {
        TextView notification_message; // the textview for the notification's message
        TextView notification_timestamp; // the timestamp for the notification
        public NotificationsViewHolder(@NonNull View itemView) {
            super(itemView);
            notification_message = itemView.findViewById(R.id.notifications_message);
            notification_timestamp = itemView.findViewById(R.id.notifications_timestamp);
        }
    }


}

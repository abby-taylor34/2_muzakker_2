package cs.mimicry.mimicryfrontend.backendInfo;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import cs.mimicry.mimicryfrontend.R;

public class NotificationsAdapter extends RecyclerView.Adapter<NotificationsAdapter.NotificationsViewHolder> {

    private List<NotificationModel> notifications = new ArrayList<>();
    private OnNotificationActionListener actionListener;

    public NotificationsAdapter(List<NotificationModel> notifications) {
        this.notifications = notifications;
    }

    public void setOnNotificationActionListener(OnNotificationActionListener listener) {
        this.actionListener = listener;
    }
    // add notification to the recycler view, adds a notification to the top of the list (index 0)
    public void addNotification(NotificationModel n) {
        notifications.add(0, n);
        notifyItemInserted(0);
    }
    // remove a notification from the recycler view at position n
    public void removeNotification(NotificationModel n) {
        int position = notifications.indexOf(n);
        if (position!= -1) {
            notifications.remove(position);
            notifyItemRemoved(position);
        }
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
        NotificationModel currentNotification = notifications.get(position);
        holder.notification_message.setText(currentNotification.getMessage());
        holder.notification_timestamp.setText(currentNotification.getTimestamp());

        // set click listener
        holder.itemView.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onNotificationClicked(currentNotification);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (actionListener != null && (!currentNotification.getType()
                    .equals("FRIEND_REQUEST"))) {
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
        TextView notification_message;
        TextView notification_timestamp;
        public NotificationsViewHolder(@NonNull View itemView) {
            super(itemView);
            notification_message = itemView.findViewById(R.id.notifications_message);
            notification_timestamp = itemView.findViewById(R.id.notifications_timestamp);
        }
    }


}

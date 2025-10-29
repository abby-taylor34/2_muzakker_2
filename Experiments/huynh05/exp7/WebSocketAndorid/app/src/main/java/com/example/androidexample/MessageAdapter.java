package com.example.androidexample;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Corbyn Huynh
 * This class is used for the recycler view that displays all the messages. It allows the user to
 * scroll through all sent and received messages. Also allows for users to delete messages from
 * their clients UI.
 */
public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder>{

    private List<Message> messages = new ArrayList<>(); // list of messages for display

    /**
     * Adds message to recyclerview.
     * @param message message to be added
     */
    public void addMessage(Message message) {
        messages.add(message);
        notifyItemInserted(messages.size() - 1);
    }

    /**
     * removes message from recycler view
     * @param position the position of the item
     */
    public void removeMessage(int position) {
        if (position >= 0 && position < messages.size()) {
            messages.remove(position);
            notifyItemRemoved(position);
        }
    }

    @NonNull
    @Override
    public MessageAdapter.MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_message, parent, false);
        return new MessageViewHolder(view);
    }

    /**
     * Decides whether to show sender or receiver texture for message based off boolean in Message.java
     * Also has logic for each message to remove message if client requests to delete from view.
     * @param holder The ViewHolder which should be updated to represent the contents of the
     *        item at the given position in the data set.
     * @param position The position of the item within the adapter's data set.
     */
    @Override
    public void onBindViewHolder(@NonNull MessageAdapter.MessageViewHolder holder, int position) {
        Message msg = messages.get(position);
        holder.messageTextView.setBackgroundResource(msg.sentByOwner() ? R.drawable.bg_message_sent : R.drawable.bg_message_received);
        holder.messageTextView.setText(msg.getMessage());

        holder.itemView.setOnClickListener(v -> {
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Delete message?")
                    .setMessage("Remove this message from your client?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        removeMessage(position);
                    })
                    .setNegativeButton("Cancel", null)
                    .show();

        });
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    static class MessageViewHolder extends RecyclerView.ViewHolder {
        TextView messageTextView;
        public MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            messageTextView = itemView.findViewById(R.id.messageText);
        }
    }


}

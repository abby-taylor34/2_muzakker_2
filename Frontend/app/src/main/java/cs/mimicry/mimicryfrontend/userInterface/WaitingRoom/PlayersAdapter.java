package cs.mimicry.mimicryfrontend.userInterface.WaitingRoom;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import cs.mimicry.mimicryfrontend.R;

public class PlayersAdapter extends RecyclerView.Adapter<PlayersAdapter.PlayerViewHolder> {

    private List<LobbyWaitingRoomActivity.Participant> players;
    private long currentUserId;  // This is currentUser.getId() from the intent

    public PlayersAdapter(List<LobbyWaitingRoomActivity.Participant> players, long currentUserId) {
        this.players = players;
        this.currentUserId = currentUserId;
    }

    @NonNull
    @Override
    public PlayerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_player, parent, false);
        return new PlayerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlayerViewHolder holder, int position) {
        LobbyWaitingRoomActivity.Participant player = players.get(position);

        // Build display name with owner indicator and "you" indicator
        StringBuilder displayName = new StringBuilder();

        // Add owner crown emoji if this player is the owner
        if (player.isOwner) {
            displayName.append(" Owner ");
        }

        displayName.append(player.username);

        // Check if this is the current user by comparing userId with currentUserId
        // player.userId comes from backend DTO, currentUserId comes from currentUser.getId()
        if (player.userId != null && player.userId.equals(currentUserId)) {
            displayName.append(" (You)");
        }

        holder.usernameText.setText(displayName.toString());

        // Display character selection if available
        if (player.characterDecal != null && !player.characterDecal.isEmpty()) {
            holder.characterText.setVisibility(View.VISIBLE);
            holder.characterText.setText("Character: " + player.characterDecal);
            holder.characterText.setTextColor(holder.itemView.getContext()
                    .getResources().getColor(android.R.color.black));
        } else {
            holder.characterText.setVisibility(View.VISIBLE);
            holder.characterText.setText("Character: Not selected");
            holder.characterText.setTextColor(holder.itemView.getContext()
                    .getResources().getColor(android.R.color.darker_gray));
        }

        // Set ready status with color and emoji
        if (player.ready) {
            holder.readyStatusText.setText("Ready");
            holder.readyStatusText.setTextColor(holder.itemView.getContext()
                    .getResources().getColor(android.R.color.holo_green_dark));
        } else {
            holder.readyStatusText.setText("Waiting...");
            holder.readyStatusText.setTextColor(holder.itemView.getContext()
                    .getResources().getColor(android.R.color.darker_gray));
        }

        // Highlight current user's row with a subtle background
        // Compare using userId (from backend) with currentUserId (from intent)
        if (player.userId != null && player.userId.equals(currentUserId)) {
            holder.itemView.setBackgroundColor(holder.itemView.getContext()
                    .getResources().getColor(android.R.color.holo_blue_light));
            holder.itemView.setAlpha(0.3f);
        } else {
            holder.itemView.setBackgroundColor(holder.itemView.getContext()
                    .getResources().getColor(android.R.color.transparent));
            holder.itemView.setAlpha(1.0f);
        }
    }

    @Override
    public int getItemCount() {
        return players.size();
    }

    /**
     * Update the entire players list and notify the adapter
     */
    public void updatePlayers(List<LobbyWaitingRoomActivity.Participant> newPlayers) {
        this.players.clear();
        this.players.addAll(newPlayers);
        notifyDataSetChanged();
    }

    /**
     * Add a single player to the list
     */
    public void addPlayer(LobbyWaitingRoomActivity.Participant player) {
        players.add(player);
        notifyItemInserted(players.size() - 1);
    }

    /**
     * Remove a player from the list by userId
     */
    public boolean removePlayerByUserId(Long userId) {
        for (int i = 0; i < players.size(); i++) {
            if (players.get(i).userId != null && players.get(i).userId.equals(userId)) {
                players.remove(i);
                notifyItemRemoved(i);
                return true;
            }
        }
        return false;
    }

    /**
     * Remove a player from the list by username (fallback method)
     */
    public boolean removePlayerByUsername(String username) {
        for (int i = 0; i < players.size(); i++) {
            if (players.get(i).username.equals(username)) {
                players.remove(i);
                notifyItemRemoved(i);
                return true;
            }
        }
        return false;
    }

    /**
     * Update current user ID (useful if user changes)
     */
    public void setCurrentUserId(long userId) {
        this.currentUserId = userId;
        notifyDataSetChanged();
    }

    static class PlayerViewHolder extends RecyclerView.ViewHolder {
        TextView usernameText;
        TextView readyStatusText;
        TextView characterText;

        public PlayerViewHolder(@NonNull View itemView) {
            super(itemView);
            usernameText = itemView.findViewById(R.id.player_username_text);
            readyStatusText = itemView.findViewById(R.id.player_ready_status_text);
            characterText = itemView.findViewById(R.id.player_character_text);
        }
    }
}
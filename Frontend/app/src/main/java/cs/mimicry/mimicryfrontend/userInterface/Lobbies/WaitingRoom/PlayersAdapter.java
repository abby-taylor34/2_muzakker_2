package cs.mimicry.mimicryfrontend.userInterface.Lobbies.WaitingRoom;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import cs.mimicry.mimicryfrontend.R;

/**
 * Class for the recyclerview methods
 */
public class PlayersAdapter extends RecyclerView.Adapter<PlayersAdapter.PlayerViewHolder> {

    private List<LobbyWaitingRoomActivity.Participant> players;
    private long currentUserId;

    /**
     * object that contains a list of all of the participants and user id's
     * @param players
     * @param currentUserId
     */
    public PlayersAdapter(List<LobbyWaitingRoomActivity.Participant> players, long currentUserId) {
        this.players = players;
        this.currentUserId = currentUserId;
    }

    /**
     * Shows all users
     * @param parent   The ViewGroup into which the new View will be added after it is bound to
     *                 an adapter position.
     * @param viewType The view type of the new View.
     * @return
     */
    @NonNull
    @Override
    public PlayerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_player, parent, false);
        return new PlayerViewHolder(view);
    }

    /**
     * Shows which player is you and which is the Owner
     *
     * @param holder   The ViewHolder which should be updated to represent the contents of the
     *                 item at the given position in the data set.
     * @param position The position of the item within the adapter's data set.
     */
    @Override
    public void onBindViewHolder(@NonNull PlayerViewHolder holder, int position) {
        LobbyWaitingRoomActivity.Participant player = players.get(position);

        // Build display name with owner crown and "you" indicator
        StringBuilder displayName = new StringBuilder(player.username);

        if (player.participantId == currentUserId) {
            displayName.append(" (You)");
        }

        if (player.isOwner) {
            displayName.append(": Owner");
        }

        holder.usernameText.setText(displayName.toString());

        // Display character selection if available
        if (player.characterDecal != null && !player.characterDecal.isEmpty()) {
            holder.characterText.setVisibility(View.VISIBLE);
            holder.characterText.setText("Character: " + player.characterDecal);
        } else {
            holder.characterText.setVisibility(View.GONE);
        }

        // Set ready status with color and icon
        if (player.ready) {
            holder.readyStatusText.setText("Ready!!");
            holder.readyStatusText.setTextColor(holder.itemView.getContext()
                    .getResources().getColor(android.R.color.holo_green_dark));
        } else {
            holder.readyStatusText.setText("Waiting!!");
            holder.readyStatusText.setTextColor(holder.itemView.getContext()
                    .getResources().getColor(android.R.color.darker_gray));
        }

        // Highlight current user's row with a subtle background
        if (player.participantId == currentUserId) {
            holder.itemView.setBackgroundColor(holder.itemView.getContext()
                    .getResources().getColor(android.R.color.holo_blue_light));
            holder.itemView.setAlpha(0.3f);
        } else {
            holder.itemView.setBackgroundColor(holder.itemView.getContext()
                    .getResources().getColor(android.R.color.transparent));
            holder.itemView.setAlpha(1.0f);
        }
    }

    /**
     * Gtes the number of players in the recycler view
     * @return
     */
    @Override
    public int getItemCount() {
        return players.size();
    }

    /**
     * Another class for the holding of the recycler view
     */
    static class PlayerViewHolder extends RecyclerView.ViewHolder {
        TextView usernameText;
        TextView readyStatusText;
        TextView characterText;

        /**
         * Initializes the player in the lobbie's info
         * @param itemView
         */
        public PlayerViewHolder(@NonNull View itemView) {
            super(itemView);
            usernameText = itemView.findViewById(R.id.player_username_text);
            readyStatusText = itemView.findViewById(R.id.player_ready_status_text);
            characterText = itemView.findViewById(R.id.player_character_text);
        }
    }
}
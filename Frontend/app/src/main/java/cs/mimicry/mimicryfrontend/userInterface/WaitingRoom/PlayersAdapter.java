package cs.mimicry.mimicryfrontend.userInterface.WaitingRoom;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import cs.mimicry.mimicryfrontend.R;

public class PlayersAdapter extends RecyclerView.Adapter<PlayersAdapter.PlayerViewHolder> {

    private List<LobbyWaitingRoomActivity.PlayerInfo> players;
    private long currentUserId;

    public PlayersAdapter(List<LobbyWaitingRoomActivity.PlayerInfo> players, long currentUserId) {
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
        LobbyWaitingRoomActivity.PlayerInfo player = players.get(position);

        // Set username
        String displayName = player.username;
        if (player.userId == currentUserId) {
            displayName += " (You)";
        }
        if (player.isOwner) {
            displayName += " 👑";
        }
        holder.usernameText.setText(displayName);

        // Set ready status
        if (player.isReady) {
            holder.readyStatusText.setText("✓ Ready");
            holder.readyStatusText.setTextColor(holder.itemView.getContext()
                    .getResources().getColor(android.R.color.holo_green_dark));
        } else {
            holder.readyStatusText.setText("⏳ Waiting");
            holder.readyStatusText.setTextColor(holder.itemView.getContext()
                    .getResources().getColor(android.R.color.darker_gray));
        }

        // Highlight current user's row
        if (player.userId == currentUserId) {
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

    static class PlayerViewHolder extends RecyclerView.ViewHolder {
        TextView usernameText;
        TextView readyStatusText;

        public PlayerViewHolder(@NonNull View itemView) {
            super(itemView);
            usernameText = itemView.findViewById(R.id.player_username_text);
            readyStatusText = itemView.findViewById(R.id.player_ready_status_text);
        }
    }
}
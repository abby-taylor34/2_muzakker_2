package cs.mimicry.mimicryfrontend.userInterface.UserProfile.Profile;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import cs.mimicry.mimicryfrontend.R;

/**
 * @author Corbyn Huynh
 * Adapter class for the friendsList recycler view in ProfileActivity. Allows for display of
 * user's friends, showing each respective profile picture and username.
 */
public class FriendsListAdapter extends RecyclerView.Adapter<FriendsListAdapter.ViewHolder> {

    private List<ProfileFriendModel> friends; // list of friends to display for adapter
    private OnFriendClickListener listener; // listener for click interactions

    public interface OnFriendClickListener {
        void onFriendClick(ProfileFriendModel friend);
    }

    public FriendsListAdapter(List<ProfileFriendModel> friends, OnFriendClickListener listener) {
        this.friends = friends;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.profile_friend_entry, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        // display the name and profile picture for each friend in the friends list
        ProfileFriendModel friend = friends.get(position);
        holder.username.setText(friend.getUsername());

        // display the profile picture
        String pfpName = friend.getPfpURL();
        Context context = holder.itemView.getContext();
        int pfpId = context.getResources().getIdentifier(pfpName, "drawable", context.getPackageName());

        // if there is something wrong with the pfp id, then display default pfp as fallback
        holder.pfp.setImageResource(pfpId);
//        if (pfpId != 0) {
//            holder.pfp.setImageResource(pfpId);
//        } else {
//            holder.pfp.setImageResource(R.drawable.pfp_default);
//        }

        holder.itemView.setOnClickListener(v -> listener.onFriendClick(friend));
    }

    @Override
    public int getItemCount() {
        return friends.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView username;
        ImageView pfp;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            username = itemView.findViewById(R.id.profile_friend_username);
            pfp = itemView.findViewById(R.id.profile_friend_pfp);
        }
    }
}
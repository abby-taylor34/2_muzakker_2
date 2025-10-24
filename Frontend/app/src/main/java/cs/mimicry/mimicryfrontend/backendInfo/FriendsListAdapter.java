package cs.mimicry.mimicryfrontend.backendInfo;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import cs.mimicry.mimicryfrontend.R;

/**
 * Adapter class for the friendsList recycler view in ProfileActivity.
 */
public class FriendsListAdapter extends RecyclerView.Adapter<FriendsListAdapter.FriendViewHolder> {
    private List<ProfileFriend> friendsList = new ArrayList<>();
    private Context context;

    public FriendsListAdapter(Context context, List<ProfileFriend> friendsList) {
        this.friendsList = friendsList;
        this.context = context;
    }

    @NonNull
    @Override
    public FriendsListAdapter.FriendViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.profile_friend_entry, parent, false);
        return new FriendViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FriendsListAdapter.FriendViewHolder holder, int position) {
        ProfileFriend friend = friendsList.get(position);
        holder.friendUsername.setText(friend.getUsername());

        // Glide ?

        holder.itemView.setOnClickListener(v -> {
            // show the user the friend's profile (changing all the info to match
            // the friend that was clicked
        });
    }

    @Override
    public int getItemCount() {
        return friendsList.size();
    }

    public static class FriendViewHolder extends RecyclerView.ViewHolder {

        ImageView friendPFP;
        TextView friendUsername;
        public FriendViewHolder(@NonNull View itemView) {
            super(itemView);
            friendPFP = itemView.findViewById(R.id.profile_friend_pfp);
            friendUsername = itemView.findViewById(R.id.profile_friend_username);
        }
    }
}

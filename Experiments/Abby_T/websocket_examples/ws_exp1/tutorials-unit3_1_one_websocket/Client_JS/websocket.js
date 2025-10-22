var ws;

function connect() {
    const username = document.getElementById("username").value.trim();
    let wsserver = document.getElementById("wsserver").value.trim();

    if (!username) {
        alert("Enter your username");
        return;
    }

    // Ensure no trailing slash
    wsserver = wsserver.replace(/\/$/, "");
    const url = `${wsserver}/friends/${encodeURIComponent(username)}`;

    ws = new WebSocket(url);

    ws.onopen = () => log("Connected as " + username);
    ws.onclose = () => log("Disconnected from server");
    ws.onerror = (err) => log("WebSocket error: " + err);

    ws.onmessage = (event) => {
        try {
            const data = JSON.parse(event.data);

            switch (data.type) {
                case "FRIENDS_LIST":
                    updateFriendsList(data.friends);
                    break;
                case "PENDING_REQUESTS":
                    updateRequestsList(data.requests);
                    break;
                case "NOTIFICATION":
                    log("[Notification] " + data.message);
                    break;
                case "BROADCAST":
                    log("[Broadcast] " + data.message);
                    break;
                default:
                    log(event.data); // fallback
            }
        } catch (e) {
            log(event.data); // fallback if JSON parsing fails
        }
    };
}

// Logging helper
function log(message) {
    const logBox = document.getElementById("log");
    logBox.value += message + "\n";
    logBox.scrollTop = logBox.scrollHeight;
}

// Friend actions
function sendFriendRequest() {
    sendAction("ADD_FRIEND", "Friend request sent");
}

function acceptFriendRequest() {
    sendAction("ACCEPT_FRIEND", "Friend request accepted");
}

function removeFriend() {
    sendAction("REMOVE_FRIEND", "Friend removed");
}

function sendAction(action, logMsg) {
    const username = document.getElementById("username").value.trim();
    const friendUsername = document.getElementById("friendUsername").value.trim();

    if (!friendUsername) {
        alert("Enter friend's username");
        return;
    }

    if (!ws || ws.readyState !== WebSocket.OPEN) {
        alert("WebSocket not connected");
        return;
    }

    ws.send(JSON.stringify({ action: action, from: username, to: friendUsername }));
    log(`${logMsg} for ${friendUsername}`);
}

// Broadcast message
function sendBroadcast() {
    const message = document.getElementById("broadcastMsg").value.trim();
    if (!message) return;
    ws.send(JSON.stringify({ action: "BROADCAST", message: message }));
    log("Broadcast sent: " + message);
}

// Update the displayed friends list
function updateFriendsList(friends) {
    const list = document.getElementById("friendsList");
    list.innerHTML = "";

    if (!friends || friends.length === 0) {
        list.innerHTML = "<li>No friends</li>";
        return;
    }

    friends.forEach(f => {
        const li = document.createElement("li");
        li.textContent = f;
        list.appendChild(li);
    });
}

// Update the displayed pending requests list
function updateRequestsList(requests) {
    const list = document.getElementById("requestsList");
    list.innerHTML = "";

    if (!requests || requests.length === 0) {
        list.innerHTML = "<li>No pending requests</li>";
        return;
    }

    requests.forEach(r => {
        const li = document.createElement("li");
        li.textContent = r;
        list.appendChild(li);
    });
}







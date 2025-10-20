let ws;

// Connect to the WebSocket server
function connect() {
    const username = document.getElementById("username").value.trim();
    const wsserver = document.getElementById("wsserver").value.trim();

    if (!username) {
        alert("Please enter a username");
        return;
    }

    const url = wsserver + encodeURIComponent(username);
    ws = new WebSocket(url);

    ws.onopen = () => log("Connected as " + username);
    ws.onclose = () => log("Disconnected from server");
    ws.onerror = (error) => log("WebSocket error: " + error);

    ws.onmessage = (event) => {
        try {
            const data = JSON.parse(event.data);
            // Display structured notifications
            log(`[${data.action}] From: ${data.from}, Message: ${data.message}`);
        } catch (e) {
            // fallback for plain text messages
            log("Message: " + event.data);
        }
    };
}

// Send raw text (if needed)
function send() {
    const msg = document.getElementById("msg").value.trim();
    if (msg && ws && ws.readyState === WebSocket.OPEN) {
        ws.send(msg);
        log("Sent: " + msg);
        document.getElementById("msg").value = "";
    } else {
        alert("WebSocket not connected or message empty");
    }
}

// Send a friend request
function sendFriendRequest(friendUsername) {
    const username = document.getElementById("username").value.trim();
    if (!friendUsername) return;

    const message = {
        action: "friend_request",
        from: username,
        to: friendUsername,
        message: "Friend request sent"
    };
    ws.send(JSON.stringify(message));
    log("Friend request sent to " + friendUsername);
}

// Accept a friend request
function acceptFriendRequest(requesterUsername) {
    const username = document.getElementById("username").value.trim();
    if (!requesterUsername) return;

    const message = {
        action: "accept_request",
        from: username,
        to: requesterUsername,
        message: "Friend request accepted"
    };
    ws.send(JSON.stringify(message));
    log("Accepted friend request from " + requesterUsername);
}

// Remove a friend
function removeFriend(friendUsername) {
    const username = document.getElementById("username").value.trim();
    if (!friendUsername) return;

    const message = {
        action: "remove_friend",
        from: username,
        to: friendUsername,
        message: "Friend removed"
    };
    ws.send(JSON.stringify(message));
    log("Removed friend " + friendUsername);
}

// Logging helper
function log(message) {
    const logBox = document.getElementById("log");
    logBox.value += message + "\n";
    logBox.scrollTop = logBox.scrollHeight;
}


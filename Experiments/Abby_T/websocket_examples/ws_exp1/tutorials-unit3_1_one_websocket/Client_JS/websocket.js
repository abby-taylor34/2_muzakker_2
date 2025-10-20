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

    ws.onmessage = function(event) {
        var data = JSON.parse(event.data);
        var log = document.getElementById("log");

        if(data.type === "ERROR") {
            log.innerHTML += "Error: " + data.message + "\n";
        } else if(data.type === "INFO") {
            log.innerHTML += data.message + "\n";
        } else if(data.type === "FRIEND_UPDATE") {
            // could update friends list / incoming requests here
            log.innerHTML += "Update: " + data.message + "\n";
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
    var username = document.getElementById("username").value;
    if(!friendUsername) return;

    var msg = {
        action: "ADD_FRIEND",
        from: username,
        to: friendUsername
    };
    ws.send(JSON.stringify(msg));
}

function acceptFriendRequest(friendUsername) {
    var username = document.getElementById("username").value;
    if(!friendUsername) return;

    var msg = {
        action: "ACCEPT_FRIEND",
        from: username,
        to: friendUsername
    };
    ws.send(JSON.stringify(msg));
}

function removeFriend(friendUsername) {
    var username = document.getElementById("username").value;
    if(!friendUsername) return;

    var msg = {
        action: "REMOVE_FRIEND",
        from: username,
        to: friendUsername
    };
    ws.send(JSON.stringify(msg));
}


// Logging helper
function log(message) {
    const logBox = document.getElementById("log");
    logBox.value += message + "\n";
    logBox.scrollTop = logBox.scrollHeight;
}


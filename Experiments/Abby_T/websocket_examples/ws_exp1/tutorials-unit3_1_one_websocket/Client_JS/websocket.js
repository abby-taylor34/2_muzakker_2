var ws;

function connect() {
    const username = document.getElementById("username").value.trim();
    const wsserver = document.getElementById("wsserver").value.trim().replace(/\/$/, "");
    if (!username) return alert("Enter username");

    const ws = new WebSocket(`${wsserver}/notifications/${encodeURIComponent(username)}`);

    ws.onopen = () => console.log("✅ Connected as", username);
    ws.onmessage = (event) => {
        const notif = JSON.parse(event.data);
        console.log(`[Notification] From ${notif.fromUsername}: ${notif.message}`);
    };
    ws.onerror = (err) => console.error("WebSocket error", err);
    ws.onclose = () => console.log("🔌 Disconnected");
}

function sendNotification() {
    const from = document.getElementById("username").value.trim();
    const to = document.getElementById("toUser").value.trim();
    const message = document.getElementById("message").value.trim();

    if (!from || !to || !message) return alert("Fill all fields");

    fetch(`http://localhost:8080/notification?fromUsername=${from}&toUsername=${to}&message=${message}`, {
        method: "POST"
    })
    .then(res => res.text())
    .then(console.log)
    .catch(err => console.error("❌ Failed to send notification", err));
}


function log(message) {
    console.log(message);
    const logBox = document.getElementById("log");
    if (logBox) {
        logBox.value += message + "\n";
        logBox.scrollTop = logBox.scrollHeight;
    }
}







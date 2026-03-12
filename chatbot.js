(function () {
    if (window.__aerolinkChatbotLoaded) {
        return;
    }
    window.__aerolinkChatbotLoaded = true;

    const token = sessionStorage.getItem("userToken");
    const contactFeatureCard = document.querySelector("#contact .feature-card");
    const isHomeContactPlacement = Boolean(contactFeatureCard);

    const shell = document.createElement("div");
    shell.className = "chatbot-shell";
    shell.innerHTML = [
        '<button type="button" class="chatbot-toggle" id="chatbotToggle">AeroLink Concierge</button>',
        '<section class="chatbot-panel hidden" id="chatbotPanel">',
        '  <div class="chatbot-header">',
        '    <div>',
        '      <h3>AeroLink Concierge</h3>',
        '      <p>Reservation, itinerary, and account assistance</p>',
        '    </div>',
        '    <button type="button" class="chatbot-close" id="chatbotClose" aria-label="Close assistant">×</button>',
        '  </div>',
        '  <div class="chatbot-toolbar">',
        '    <select id="chatbotQuickActions" class="chatbot-select">',
        '      <option value="">Quick help</option>',
        '      <option value="Show my bookings">My bookings</option>',
        '      <option value="What is my route request status?">Route request status</option>',
        '      <option value="How do I complete payment?">Payment help</option>',
        '      <option value="How do I contact support?">Support options</option>',
        '    </select>',
        '    <button type="button" id="chatbotEndChat" class="chatbot-end">End Chat</button>',
        '  </div>',
        '  <div class="chatbot-messages" id="chatbotMessages"></div>',
        '  <form class="chatbot-form" id="chatbotForm">',
        '    <input id="chatbotInput" type="text" placeholder="Ask about reservations, payments, route requests, or your account" autocomplete="off">',
        '    <button type="submit">Ask</button>',
        '  </form>',
        '</section>'
    ].join("");

    if (isHomeContactPlacement) {
        contactFeatureCard.appendChild(shell);
    } else {
        document.body.appendChild(shell);
    }

    const toggle = document.getElementById("chatbotToggle");
    const panel = document.getElementById("chatbotPanel");
    const close = document.getElementById("chatbotClose");
    const form = document.getElementById("chatbotForm");
    const input = document.getElementById("chatbotInput");
    const messages = document.getElementById("chatbotMessages");
    const quickActions = document.getElementById("chatbotQuickActions");
    const endChatBtn = document.getElementById("chatbotEndChat");

    function style(el, rules) {
        Object.assign(el.style, rules);
    }

    style(shell, isHomeContactPlacement ? {
        position: "relative",
        right: "auto",
        bottom: "auto",
        zIndex: "2",
        width: "100%",
        marginTop: "1.8rem",
        textTransform: "none"
    } : {
        position: "fixed",
        right: "2rem",
        bottom: "2rem",
        zIndex: "1100",
        textTransform: "none"
    });

    style(toggle, {
        border: "none",
        borderRadius: "999px",
        padding: "1.3rem 1.8rem",
        background: "linear-gradient(135deg, #0f67c5 0%, #0d8b87 100%)",
        color: "#fff",
        fontSize: "1.4rem",
        fontWeight: "700",
        boxShadow: "0 1rem 2.4rem rgba(11, 54, 95, .25)",
        cursor: "pointer",
        textTransform: "none"
    });

    style(panel, {
        width: isHomeContactPlacement ? "100%" : "min(38rem, calc(100vw - 4rem))",
        background: "#fff",
        border: "0.1rem solid #d9e4f1",
        borderRadius: "1.8rem",
        boxShadow: "0 2rem 4rem rgba(11, 38, 66, .18)",
        overflow: "hidden",
        display: isHomeContactPlacement ? "block" : "none"
    });

    style(panel.querySelector(".chatbot-header"), {
        display: "flex",
        alignItems: "center",
        justifyContent: "space-between",
        gap: "1rem",
        padding: "1.4rem 1.6rem",
        background: "linear-gradient(135deg, #143b68 0%, #1f7dbf 100%)",
        color: "#fff"
    });

    style(panel.querySelector(".chatbot-header h3"), {
        fontSize: "1.8rem",
        margin: "0 0 .4rem 0",
        textTransform: "none"
    });

    style(panel.querySelector(".chatbot-header p"), {
        fontSize: "1.2rem",
        margin: "0",
        opacity: ".9",
        textTransform: "none"
    });

    style(close, {
        border: "none",
        background: "transparent",
        color: "#fff",
        fontSize: "2rem",
        cursor: "pointer",
        display: isHomeContactPlacement ? "none" : "block"
    });

    style(panel.querySelector(".chatbot-toolbar"), {
        display: "grid",
        gridTemplateColumns: "1fr auto",
        gap: ".8rem",
        padding: "1rem 1.2rem",
        borderBottom: "0.1rem solid #e3ecf7",
        background: "#f7fbff"
    });

    style(quickActions, {
        width: "100%",
        boxSizing: "border-box",
        border: "0.1rem solid #c8d7ea",
        borderRadius: "1rem",
        padding: ".95rem 1.1rem",
        fontSize: "1.3rem",
        background: "#fff",
        textTransform: "none"
    });

    style(endChatBtn, {
        border: "none",
        borderRadius: "1rem",
        padding: ".95rem 1.2rem",
        background: "#e8eef7",
        color: "#1f3855",
        fontSize: "1.25rem",
        fontWeight: "700",
        cursor: "pointer",
        textTransform: "none"
    });

    style(messages, {
        maxHeight: "32rem",
        overflowY: "auto",
        padding: "1.4rem",
        display: "grid",
        gap: "1rem",
        background: "#f8fbff"
    });

    style(form, {
        display: "grid",
        gridTemplateColumns: "1fr auto",
        gap: ".8rem",
        padding: "1.2rem",
        borderTop: "0.1rem solid #e3ecf7",
        background: "#fff"
    });

    style(input, {
        width: "100%",
        boxSizing: "border-box",
        border: "0.1rem solid #c8d7ea",
        borderRadius: "1rem",
        padding: "1rem 1.2rem",
        fontSize: "1.35rem",
        textTransform: "none"
    });

    style(form.querySelector("button"), {
        border: "none",
        borderRadius: "1rem",
        padding: "1rem 1.4rem",
        background: "#0f67c5",
        color: "#fff",
        fontSize: "1.3rem",
        fontWeight: "700",
        cursor: "pointer",
        textTransform: "none"
    });

    if (isHomeContactPlacement) {
        toggle.style.display = "none";
    }

    function addMessage(role, text) {
        const bubble = document.createElement("div");
        bubble.className = "chatbot-message " + role;
        bubble.textContent = text;
        style(bubble, {
            maxWidth: "85%",
            padding: "1rem 1.2rem",
            borderRadius: "1.4rem",
            fontSize: "1.35rem",
            lineHeight: "1.5",
            textTransform: "none",
            justifySelf: role === "user" ? "end" : "start",
            background: role === "user" ? "#123a67" : "#eef5ff",
            color: role === "user" ? "#fff" : "#1d3651"
        });
        messages.appendChild(bubble);
        messages.scrollTop = messages.scrollHeight;
    }

    function welcomeMessage() {
        addMessage("bot", "Welcome to AeroLink Concierge. I can assist with reservations, route requests, payment guidance, and account support.");
    }

    function resetChat() {
        messages.innerHTML = "";
        quickActions.value = "";
        welcomeMessage();
    }

    async function sendMessage(value) {
        addMessage("user", value);
        input.value = "";

        try {
            const headers = { "Content-Type": "application/json" };
            if (token) {
                headers["Authorization"] = "Bearer " + token;
            }
            const response = await fetch("http://localhost:8080/api/chatbot/message", {
                method: "POST",
                headers,
                body: JSON.stringify({ message: value })
            });
            const data = await response.json();
            addMessage("bot", data.reply || "I am unable to provide a response at the moment.");
        } catch (error) {
            addMessage("bot", "AeroLink Concierge is temporarily unavailable. Please try again in a moment.");
        }
    }

    function openPanel() {
        panel.classList.remove("hidden");
        panel.style.display = "block";
        toggle.classList.add("hidden");
        toggle.style.display = "none";
        if (!messages.children.length) {
            welcomeMessage();
        }
        input.focus();
    }

    function closePanel() {
        if (isHomeContactPlacement) {
            return;
        }
        panel.classList.add("hidden");
        panel.style.display = "none";
        toggle.classList.remove("hidden");
        toggle.style.display = "inline-block";
    }

    toggle.addEventListener("click", openPanel);
    close.addEventListener("click", closePanel);

    quickActions.addEventListener("change", function () {
        const value = quickActions.value;
        if (!value) {
            return;
        }
        sendMessage(value);
        quickActions.value = "";
    });

    endChatBtn.addEventListener("click", function () {
        resetChat();
        if (!isHomeContactPlacement) {
            closePanel();
        }
    });

    form.addEventListener("submit", function (event) {
        event.preventDefault();
        const value = input.value.trim();
        if (!value) {
            return;
        }
        sendMessage(value);
    });

    openPanel();
})();

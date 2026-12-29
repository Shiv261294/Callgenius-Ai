self.addEventListener("install", event => {
    self.skipWaiting();
});

self.addEventListener("activate", event => {
    event.waitUntil(self.clients.claim());
});

self.addEventListener("message", event => {

    if (!event.data || event.data.type !== "SHOW_NOTIFICATION") {
        return;
    }

    const message = String(event.data.message || "").slice(0, 500);

    event.waitUntil(
        self.registration.showNotification(
            "CallGenius AI - Follow-up",
            {
                body: message,
                icon: "./icon.png",
                vibrate: [200, 100, 200],
                data: {
                    leadId: String(event.data.leadId || "").slice(0, 100)
                }
            }
        )
    );
});

self.addEventListener("notificationclick", event => {

    event.notification.close();

    const leadId = event.notification.data?.leadId;

    if (!leadId || !/^[a-zA-Z0-9_-]+$/.test(leadId)) {
        return;
    }

    event.waitUntil(
        clients.openWindow(
            "./?leadId=" + encodeURIComponent(leadId)
        )
    );

});

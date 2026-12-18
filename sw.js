self.addEventListener("install", event => {
    self.skipWaiting();
});

self.addEventListener("activate", event => {
    event.waitUntil(self.clients.claim());
});

self.addEventListener("message", event => {

    if(event.data && event.data.type === "SHOW_NOTIFICATION") {

        self.registration.showNotification(
            "CallGenius AI - Follow-up",
            {
                body: event.data.message,
                icon: "./icon.png",
                vibrate: [200, 100, 200]
            }
        );

    }

});

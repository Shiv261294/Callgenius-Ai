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
self.addEventListener("notificationclick", event => {

    event.notification.close();

    let leadId = event.notification.data?.leadId;

    if(leadId){

        event.waitUntil(
            clients.openWindow(
                "./?leadId=" + encodeURIComponent(leadId)
            )
        );

    }

});

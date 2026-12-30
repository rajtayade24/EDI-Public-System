importScripts("https://www.gstatic.com/firebasejs/10.13.2/firebase-app-compat.js");
importScripts("https://www.gstatic.com/firebasejs/10.13.2/firebase-messaging-compat.js");

firebase.initializeApp({
  apiKey: "AIzaSyDZmtRw6-FOIFJbiuymjxZp0NbZ_DfZD08",
  authDomain: "complaint-management-app-597ef.firebaseapp.com",
  projectId: "complaint-management-app-597ef",
  storageBucket: "complaint-management-app-597ef.firebasestorage.app",
  messagingSenderId: "877806611926",
  appId: "1:877806611926:web:dc7de419a3a900022e0877",
});

const messaging = firebase.messaging();

messaging.onBackgroundMessage((payload) => {
  const title = payload.notification?.title || "New Notification";
  const options = {
    body: payload.notification?.body || "",
    icon: "/firebase-logo.png"
  };

  self.registration.showNotification(title, options);
});
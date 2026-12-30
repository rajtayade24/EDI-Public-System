// import SockJS from "sockjs-client/dist/sockjs";
// import { Client } from "@stomp/stompjs";

// let stompClient = null;

// export const connectNotificationSocket = (userId, onMessageReceived) => {

//   const socket = new SockJS("http://localhost:8080/ws");

//   stompClient = new Client({
//     webSocketFactory: () => socket,

//     reconnectDelay: 5000,

//     onConnect: () => {
//       console.log("Connected to WebSocket");

//       stompClient.subscribe(`/topic/users/${userId}`, (message) => {

//         const notification = JSON.parse(message.body);

//         console.log("New notification:", notification);

//         onMessageReceived(notification);
//       });
//     },

//     onStompError: (frame) => {
//       console.error("STOMP error:", frame);
//     }
//   });

//   stompClient.activate();
// };

// export const disconnectNotificationSocket = () => {
//   if (stompClient) {
//     stompClient.deactivate();
//   }
// };
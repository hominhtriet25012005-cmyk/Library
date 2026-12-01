import { createApiClient } from "./client.js";

const client = createApiClient({
  baseUrl: import.meta.env?.VITE_API_BASE_URL?.replace(/\/$/, "") ?? "",
});

export const chatbotApi = {
  availability: (options) => client.get("/api/chatbot/availability", options),
  sendMessage: (body, options) => client.post("/api/chatbot/message", body, options),
};

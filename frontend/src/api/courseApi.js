import client from "./client";
export const courseApi = {
  list: (params) => client.get("/courses", { params }),
  get: (id) => client.get(`/courses/${id}`),
  create: (payload) => client.post("/courses", payload),
};

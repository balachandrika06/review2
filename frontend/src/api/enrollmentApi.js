import client from "./client";
export const enrollmentApi = {
  mine: () => client.get("/enrollments/me"),
  create: (courseId) => client.post("/enrollments", { courseId }),
  cancel: (id) => client.post(`/enrollments/${id}/cancel`),
  waitlist: (courseId) => client.get("/enrollments/waitlist", { params: courseId ? { courseId } : {} }),
  setPriority: (id, priority) => client.put(`/enrollments/${id}/priority`, { priority }),
  allocateNext: (courseId) => client.post(`/enrollments/courses/${courseId}/allocate-next`),
};


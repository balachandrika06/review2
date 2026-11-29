import client from "./client";
export const paymentApi = {
  mine: () => client.get("/payments/me"),
  all: () => client.get("/payments/all"),
  pay: (enrollmentId, demoOutcome = "SUCCESS") =>
    client.post("/payments", { enrollmentId, demoOutcome }),
};

import React from "react";
import { createRoot } from "react-dom/client";
import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import { AuthProvider } from "./context/AuthContext";
import PublicLayout from "./layouts/PublicLayout";
import AppLayout from "./layouts/AppLayout";
import ProtectedRoute from "./components/ProtectedRoute";
import HomePage from "./pages/HomePage";
import CatalogPage from "./pages/CatalogPage";
import CourseDetailsPage from "./pages/CourseDetailsPage";
import AuthPage from "./pages/AuthPage";
import DashboardPage from "./pages/DashboardPage";
import { EnrollmentsPage, PaymentsPage, ProfilePage } from "./pages/DashboardSubpages";
import { AdminPage, InstructorPage } from "./pages/StaffPages";
import "./styles.css";

function App() {
  return <Routes>
    <Route element={<PublicLayout />}><Route path="/" element={<HomePage />} /><Route path="/courses" element={<CatalogPage />} /><Route path="/courses/:id" element={<CourseDetailsPage />} /><Route path="/login" element={<AuthPage />} /><Route path="/register" element={<AuthPage mode="register" />} /></Route>
    <Route element={<ProtectedRoute />}><Route element={<AppLayout />}>
      <Route path="/dashboard" element={<DashboardPage />} />
      <Route element={<ProtectedRoute roles={["STUDENT"]} />}><Route path="/dashboard/enrollments" element={<EnrollmentsPage />} /><Route path="/dashboard/payments" element={<PaymentsPage />} /></Route>
      <Route path="/dashboard/profile" element={<ProfilePage />} />
      <Route element={<ProtectedRoute roles={["INSTRUCTOR"]} />}><Route path="/dashboard/instructor" element={<InstructorPage />} /></Route>
      <Route element={<ProtectedRoute roles={["ADMIN"]} />}><Route path="/dashboard/admin" element={<AdminPage />} /></Route>
    </Route></Route>
    <Route path="*" element={<Navigate to="/" replace />} />
  </Routes>;
}
createRoot(document.getElementById("root")).render(<React.StrictMode><BrowserRouter><AuthProvider><App /></AuthProvider></BrowserRouter></React.StrictMode>);

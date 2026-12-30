import { Route, Routes, useNavigate } from "react-router-dom";
import LandingPage from "@/pages/LandingPage";

import LoginPage from "@/pages/LoginPage";
import AboutPage from "@/pages/AboutPage";
import ComplaintPage from "@/pages/ComplaintPage";

// Citizen Pages
import CitizenDashboard from "@/pages/citizen/CitizenDashboard";
import MyComplaints from "@/pages/citizen/MyComplaints";
import TrackComplaint from "@/pages/citizen/TrackComplaint";

// Officer Pages
import OfficerDashboard from "@/pages/officer/OfficerDashboard";

// Admin Pages
import AdminDashboard from "@/pages/admin/AdminDashboard";
import DepartmentOfficers from "@/pages/admin/DepartmentOfficers";
import AdminAnalytics from "@/pages/admin/AdminAnalytics";

// Common
import NotFound from "@/pages/error/NotFound";
import PublicLayout from "@/layout/PublicLayout";
import MyProfile from "@/pages/MyProfile";
import useAuthStore from "@/store/useAuthStore";
import { useEffect, } from "react";
import ServicesPage from "@/pages/ServicesPage";
import SuperAdminLogin from "@/pages/superAdmin/SuperAdminLogin";
import CitizenLayout from "@/layout/CitizenLayout";
import ProtectedRoute from "@/components/ProtectedRoute";
import OfficerLayout from "@/layout/OfficerLayout";
import SuperAdminLayout from "@/layout/SuperAdminLayout";
import SuperAdminDashboard from "@/pages/superAdmin/SuperAdminDashboard";
import Unauthorized from "@/pages/error/Unauthorized";
import AdminLayout from "@/layout/AdminLayout";
import { useLocation } from "react-router-dom";
import ComplaintDetails from "@/pages/ComplaintDetails";
import ComplaintManagementDetails from "@/pages/officer/ComplaintManagementDetails";
import { Skeleton } from "@/components/ui/skeleton";
import DepartmentComplaints from "@/pages/admin/DepartmentComplaints";
import Officers from "@/pages/superAdmin/Officers";
import Departments from "@/pages/superAdmin/Departments";
import UsersPage from "@/pages/superAdmin/UsersPage";
import AllComplaints from "@/pages/superAdmin/AllComplaints";
import AllLogs from "@/pages/superAdmin/AllLogs";
import SuperAdminAnalytics from "@/pages/superAdmin/SuperAdminAnalytics";
import OfficerAnalytics from "@/pages/officer/OfficerAnalytics";
import AssignedComplaints from "@/pages/officer/AssignedComplaints";
import OAuthSuccessPage from "./pages/OAuthSuccessPage";
import AnimatedCodeWithMeSample from "./pages/test/AnimatedCodeWithMeSample";

function LoadingState() {
  return (
    <div className="space-y-6">
      <Skeleton className="h-16 w-full rounded-3xl" />
      <div className="grid gap-6 lg:grid-cols-5">      </div>
    </div>
  );
}

const AppContent = () => {
  const navigate = useNavigate();
  const getMe = useAuthStore(state => state.getMe);
  const setUser = useAuthStore(state => state.setUser);
  const setAuthenticated = useAuthStore(state => state.setAuthenticated);
  const setUserMainId = useAuthStore(state => state.setUserMainId);
  const setLoading = useAuthStore(state => state.setLoading);
  const loading = useAuthStore(state => state.loading);

  const location = useLocation();

  useEffect(() => {
    let mounted = true;
    setLoading(true);

    getMe()
      .then((user) => {
        if (!mounted || !user) return;

        setAuthenticated(true);
        setUser(user);
        setUserMainId(user.id);

        const publicPaths = ["/", "/login"];

        if (publicPaths.includes(location.pathname)) {
          if (user?.role === "CITIZEN") navigate("/citizen/dashboard");
          else if (user?.role === "OFFICER") navigate("/officer/dashboard");
          else if (user?.role === "DEPARTMENT_ADMIN") navigate("/admin/dashboard");
          else if (user?.role === "SUPER_ADMIN") navigate("/super-admin/dashboard");
        }
      })
      .catch(() => {
        setAuthenticated(false);
      })
      .finally(() => {
        setLoading(false);
      });
    return () => {
      mounted = false;
    };
  }, [getMe, setAuthenticated, setUser, setUserMainId, setLoading]);

  if (loading) {
    return (
      <div className="min-h-screen bg-background px-4 py-4 text-foreground sm:px-6 lg:px-8">
        <div className="container px-4">
          <LoadingState />
        </div>
      </div>
    );
  }

  return (
    <Routes>
      {/* ================= PUBLIC ================= */}
      <Route path="/" element={<PublicLayout />} >
        <Route index element={<LandingPage />} />
        <Route path="/test" element={<AnimatedCodeWithMeSample />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/about" element={<AboutPage />} />
        <Route path="/services" element={<ServicesPage />} />
        <Route path="/super-admin/login" element={<SuperAdminLogin />} />
        {/* <Route path="/map" element={<ComplaintMapPicker />} /> */}

        <Route element={<ProtectedRoute allowedRoles={["CITIZEN", "OFFICER", "DEPARTMENT_ADMIN", "SUPER_ADMIN"]} />}  >
          <Route path="/complaint" element={<ComplaintPage />} />
          <Route path="/me" element={<MyProfile />} />
          <Route path="/oauth-success" element={<OAuthSuccessPage />} />

        </Route>
      </Route>

      {/* ================= CITIZEN ================= */}
      < Route path="/citizen" element={<ProtectedRoute allowedRoles={["CITIZEN"]} />}>
        <Route element={<CitizenLayout />}>
          <Route index element={<CitizenDashboard />} />
          <Route path="dashboard" element={<CitizenDashboard />} />
          <Route path="my-complaints" element={<MyComplaints />} />
          <Route path="complaints/:complaintId" element={<ComplaintDetails />} />
          <Route path="complaints/:complaintId/track" element={<TrackComplaint />} />
        </Route>
      </Route >

      {/* ================= OFFICER ================= */}
      <Route path="/officer" element={<ProtectedRoute allowedRoles={["OFFICER"]} />}>
        <Route element={<OfficerLayout />}>
          <Route path="dashboard" element={<OfficerDashboard />} />
          <Route path="assigned" element={<AssignedComplaints />} />
          <Route path="analytics" element={<OfficerAnalytics />} />
          <Route path="complaints/:complaintId" element={<ComplaintManagementDetails />} />
        </Route>
      </Route>

      {/* ================= DEPARTMENT_ADMIN ================= */}
      <Route path="/admin" element={<ProtectedRoute allowedRoles={["DEPARTMENT_ADMIN"]} />}>
        <Route element={<AdminLayout />}>
          <Route path="dashboard" element={<AdminDashboard />} />
          <Route path="complaints" element={<DepartmentComplaints />} />
          <Route path="officers" element={<DepartmentOfficers />} />
          <Route path="analytics" element={<AdminAnalytics />} />
          <Route path="complaints/:complaintId" element={<ComplaintManagementDetails />} />
        </Route>
      </Route>

      {/* ================= SUPER DEPARTMENT_ADMIN ================= */}
      <Route path="/super-admin" element={<ProtectedRoute allowedRoles={["SUPER_ADMIN"]} />}>
        <Route element={<SuperAdminLayout />}>
          <Route path="dashboard" element={<SuperAdminDashboard />} />
          <Route path="complaints" element={<AllComplaints />} />
          <Route path="users" element={<UsersPage />} />
          <Route path="departments" element={<Departments />} />
          <Route path="officers" element={<Officers />} />
          <Route path="analytics" element={<SuperAdminAnalytics />} />
          <Route path="complaints/:complaintId" element={<ComplaintManagementDetails />} />
          <Route path="logs" element={<AllLogs />} />
        </Route>
      </Route>

      {/* ================= ERROR ROUTES ================= */}
      < Route path="/unauthorized" element={< Unauthorized />} />
      < Route path="*" element={< NotFound />} />

    </Routes >
  );
};

export default AppContent;

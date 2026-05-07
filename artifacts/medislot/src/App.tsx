import { Switch, Route, Router as WouterRouter, Redirect } from "wouter";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { Toaster } from "@/components/ui/toaster";
import { TooltipProvider } from "@/components/ui/tooltip";
import NotFound from "@/pages/not-found";
import { AuthProvider, useAuth } from "@/lib/auth-context";
import LoginPage from "@/pages/login";
import RegisterPage from "@/pages/register";
import AdminDashboard from "@/pages/admin/dashboard";
import AdminDoctors from "@/pages/admin/doctors";
import AdminPatients from "@/pages/admin/patients";
import AdminAppointments from "@/pages/admin/appointments";
import DoctorDashboard from "@/pages/doctor/dashboard";
import DoctorAppointments from "@/pages/doctor/appointments";
import PatientDashboard from "@/pages/patient/dashboard";
import PatientBook from "@/pages/patient/book";
import PatientAppointments from "@/pages/patient/appointments";
import PatientPrescriptions from "@/pages/patient/prescriptions";
import PatientProfile from "@/pages/patient/profile";

const queryClient = new QueryClient({
  defaultOptions: {
    queries: { staleTime: 30_000, refetchOnWindowFocus: false },
  },
});

function ProtectedRoute({ component: Component, allowedRoles }: { component: React.ComponentType; allowedRoles?: string[] }) {
  const { user, isLoading } = useAuth();
  if (isLoading) {
    return (
      <div className="flex items-center justify-center min-h-screen bg-background">
        <div className="animate-pulse text-muted-foreground text-sm">Loading...</div>
      </div>
    );
  }
  if (!user) return <Redirect to="/" />;
  if (allowedRoles && !allowedRoles.includes(user.role)) return <Redirect to={`/${user.role}`} />;
  return <Component />;
}

function Router() {
  return (
    <Switch>
      <Route path="/" component={LoginPage} />
      <Route path="/register" component={RegisterPage} />
      <Route path="/admin" component={() => <ProtectedRoute allowedRoles={["admin"]} component={AdminDashboard} />} />
      <Route path="/admin/doctors" component={() => <ProtectedRoute allowedRoles={["admin"]} component={AdminDoctors} />} />
      <Route path="/admin/patients" component={() => <ProtectedRoute allowedRoles={["admin"]} component={AdminPatients} />} />
      <Route path="/admin/appointments" component={() => <ProtectedRoute allowedRoles={["admin"]} component={AdminAppointments} />} />
      <Route path="/doctor" component={() => <ProtectedRoute allowedRoles={["doctor"]} component={DoctorDashboard} />} />
      <Route path="/doctor/appointments" component={() => <ProtectedRoute allowedRoles={["doctor"]} component={DoctorAppointments} />} />
      <Route path="/patient" component={() => <ProtectedRoute allowedRoles={["patient"]} component={PatientDashboard} />} />
      <Route path="/patient/book" component={() => <ProtectedRoute allowedRoles={["patient"]} component={PatientBook} />} />
      <Route path="/patient/appointments" component={() => <ProtectedRoute allowedRoles={["patient"]} component={PatientAppointments} />} />
      <Route path="/patient/prescriptions" component={() => <ProtectedRoute allowedRoles={["patient"]} component={PatientPrescriptions} />} />
      <Route path="/patient/profile" component={() => <ProtectedRoute allowedRoles={["patient"]} component={PatientProfile} />} />
      <Route component={NotFound} />
    </Switch>
  );
}

function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <TooltipProvider>
        <AuthProvider>
          <WouterRouter base={import.meta.env.BASE_URL.replace(/\/$/, "")}>
            <Router />
          </WouterRouter>
        </AuthProvider>
        <Toaster />
      </TooltipProvider>
    </QueryClientProvider>
  );
}

export default App;

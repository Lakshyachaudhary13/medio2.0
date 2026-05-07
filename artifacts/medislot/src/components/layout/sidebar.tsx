import { Link, useLocation } from "wouter";
import { useAuth } from "@/lib/auth-context";
import { useLogout } from "@workspace/api-client-react";
import { cn } from "@/lib/utils";
import { Button } from "@/components/ui/button";
import {
  LayoutDashboard,
  Stethoscope,
  Users,
  Calendar,
  FileText,
  LogOut,
  Activity,
  UserCircle,
  PlusCircle,
  ClipboardList,
} from "lucide-react";

interface NavItem {
  href: string;
  label: string;
  icon: React.ComponentType<{ className?: string }>;
}

const adminNav: NavItem[] = [
  { href: "/admin", label: "Dashboard", icon: LayoutDashboard },
  { href: "/admin/doctors", label: "Doctors", icon: Stethoscope },
  { href: "/admin/patients", label: "Patients", icon: Users },
  { href: "/admin/appointments", label: "Appointments", icon: Calendar },
];

const doctorNav: NavItem[] = [
  { href: "/doctor", label: "Dashboard", icon: LayoutDashboard },
  { href: "/doctor/appointments", label: "Appointments", icon: Calendar },
];

const patientNav: NavItem[] = [
  { href: "/patient", label: "Dashboard", icon: LayoutDashboard },
  { href: "/patient/book", label: "Book Appointment", icon: PlusCircle },
  { href: "/patient/appointments", label: "My Appointments", icon: Calendar },
  { href: "/patient/prescriptions", label: "Prescriptions", icon: FileText },
  { href: "/patient/profile", label: "My Profile", icon: UserCircle },
];

export default function Sidebar() {
  const { user, logout } = useAuth();
  const [location] = useLocation();
  const logoutMutation = useLogout();

  if (!user) return null;

  const nav =
    user.role === "admin"
      ? adminNav
      : user.role === "doctor"
      ? doctorNav
      : patientNav;

  const roleLabel =
    user.role === "admin" ? "Administrator" : user.role === "doctor" ? "Doctor" : "Patient";

  const handleLogout = async () => {
    await logoutMutation.mutateAsync({});
    logout();
  };

  return (
    <aside className="flex flex-col w-64 min-h-screen bg-card border-r border-border shrink-0">
      <div className="flex items-center gap-3 px-6 py-5 border-b border-border">
        <div className="w-9 h-9 rounded-lg bg-primary flex items-center justify-center shadow-sm">
          <Activity className="h-5 w-5 text-primary-foreground" />
        </div>
        <div>
          <div className="font-bold text-base tracking-tight leading-none">MediSlot</div>
          <div className="text-xs text-muted-foreground mt-0.5">{roleLabel}</div>
        </div>
      </div>

      <nav className="flex-1 px-3 py-4 space-y-0.5">
        {nav.map((item) => {
          const isActive = location === item.href;
          return (
            <Link key={item.href} href={item.href}>
              <a
                className={cn(
                  "flex items-center gap-3 px-3 py-2 rounded-md text-sm font-medium transition-colors",
                  isActive
                    ? "bg-primary text-primary-foreground"
                    : "text-muted-foreground hover:bg-muted hover:text-foreground"
                )}
              >
                <item.icon className="h-4 w-4 shrink-0" />
                {item.label}
              </a>
            </Link>
          );
        })}
      </nav>

      <div className="px-3 py-4 border-t border-border">
        <div className="px-3 py-2 mb-1">
          <div className="text-sm font-medium leading-none truncate">{user.fullName}</div>
          <div className="text-xs text-muted-foreground mt-1 truncate">{user.email}</div>
        </div>
        <Button
          variant="ghost"
          className="w-full justify-start gap-3 text-muted-foreground hover:text-destructive hover:bg-destructive/10"
          onClick={handleLogout}
          disabled={logoutMutation.isPending}
        >
          <LogOut className="h-4 w-4" />
          Sign Out
        </Button>
      </div>
    </aside>
  );
}

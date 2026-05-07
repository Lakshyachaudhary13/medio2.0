import { Link } from "wouter";
import { useGetPatientStats, getGetPatientStatsQueryKey } from "@workspace/api-client-react";
import { useAuth } from "@/lib/auth-context";
import PageLayout from "@/components/layout/page-layout";
import { Card, CardContent } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { StatusBadge } from "@/components/status-badge";
import { Calendar, Clock, CheckCircle, FileText, PlusCircle, AlertTriangle } from "lucide-react";

export default function PatientDashboard() {
  const { user } = useAuth();
  const { data: stats, isLoading } = useGetPatientStats({ query: { queryKey: getGetPatientStatsQueryKey() } });

  const today = new Date().toISOString().slice(0, 10);
  const todayApt = stats?.upcomingAppointments?.find((a) => a.appointmentDate === today);

  const statCards = [
    { label: "Total Appointments", value: stats?.totalAppointments ?? 0, icon: Calendar, color: "text-blue-600" },
    { label: "Pending", value: stats?.pendingAppointments ?? 0, icon: Clock, color: "text-yellow-600" },
    { label: "Completed", value: stats?.completedAppointments ?? 0, icon: CheckCircle, color: "text-green-600" },
    { label: "Prescriptions", value: stats?.totalPrescriptions ?? 0, icon: FileText, color: "text-teal-600" },
  ];

  return (
    <PageLayout
      title={`Welcome, ${user?.fullName?.split(" ")[0]}`}
      description="Your health dashboard"
      actions={
        <Link href="/patient/book">
          <Button><PlusCircle className="h-4 w-4 mr-2" />Book Appointment</Button>
        </Link>
      }
    >
      {isLoading ? (
        <div className="grid grid-cols-4 gap-4">
          {Array.from({ length: 4 }).map((_, i) => <div key={i} className="h-28 rounded-lg bg-muted animate-pulse" />)}
        </div>
      ) : (
        <div className="space-y-8">
          {todayApt && (
            <div className="rounded-lg border border-green-200 bg-green-50 p-4 flex items-center gap-4">
              <AlertTriangle className="h-5 w-5 text-green-700 shrink-0" />
              <div>
                <p className="font-medium text-green-900">Appointment today at {todayApt.appointmentTime}</p>
                <p className="text-sm text-green-700">with Dr. {todayApt.doctorName} — {todayApt.specialization}</p>
              </div>
            </div>
          )}

          <div className="grid grid-cols-2 xl:grid-cols-4 gap-4">
            {statCards.map(({ label, value, icon: Icon, color }) => (
              <Card key={label}>
                <CardContent className="flex flex-col gap-2 p-5">
                  <Icon className={`h-5 w-5 ${color}`} />
                  <p className="text-2xl font-bold">{value}</p>
                  <p className="text-xs text-muted-foreground">{label}</p>
                </CardContent>
              </Card>
            ))}
          </div>

          {(stats?.upcomingAppointments ?? []).length > 0 && (
            <div>
              <h2 className="text-base font-semibold mb-4">Upcoming Appointments</h2>
              <div className="border border-border rounded-lg overflow-hidden">
                <table className="w-full text-sm">
                  <thead className="bg-muted/50">
                    <tr>
                      <th className="text-left px-4 py-3 font-medium text-muted-foreground">Doctor</th>
                      <th className="text-left px-4 py-3 font-medium text-muted-foreground">Date & Time</th>
                      <th className="text-left px-4 py-3 font-medium text-muted-foreground">Status</th>
                    </tr>
                  </thead>
                  <tbody>
                    {stats!.upcomingAppointments.map((apt) => (
                      <tr key={apt.id} className="border-t border-border hover:bg-muted/20">
                        <td className="px-4 py-3">
                          <div className="font-medium">Dr. {apt.doctorName}</div>
                          <div className="text-xs text-muted-foreground">{apt.specialization}</div>
                        </td>
                        <td className="px-4 py-3 text-muted-foreground">{apt.appointmentDate} {apt.appointmentTime}</td>
                        <td className="px-4 py-3"><StatusBadge status={apt.status} /></td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          )}
        </div>
      )}
    </PageLayout>
  );
}

import { useGetDoctorStats, getGetDoctorStatsQueryKey } from "@workspace/api-client-react";
import PageLayout from "@/components/layout/page-layout";
import { Card, CardContent } from "@/components/ui/card";
import { StatusBadge } from "@/components/status-badge";
import { Calendar, Clock, Users, CheckCircle, AlertTriangle } from "lucide-react";

export default function DoctorDashboard() {
  const { data: stats, isLoading } = useGetDoctorStats({ query: { queryKey: getGetDoctorStatsQueryKey() } });

  const statCards = [
    { label: "Today's Appointments", value: stats?.todayAppointments ?? 0, icon: Calendar, color: "text-blue-600" },
    { label: "Pending", value: stats?.pendingAppointments ?? 0, icon: Clock, color: "text-yellow-600" },
    { label: "Completed", value: stats?.completedAppointments ?? 0, icon: CheckCircle, color: "text-green-600" },
    { label: "Total Patients", value: stats?.totalPatients ?? 0, icon: Users, color: "text-teal-600" },
    { label: "Emergency Pending", value: stats?.emergencyCount ?? 0, icon: AlertTriangle, color: "text-destructive" },
  ];

  return (
    <PageLayout title="Doctor Dashboard" description="Your schedule and patient overview">
      {isLoading ? (
        <div className="grid grid-cols-3 gap-4">
          {Array.from({ length: 5 }).map((_, i) => <div key={i} className="h-28 rounded-lg bg-muted animate-pulse" />)}
        </div>
      ) : (
        <div className="space-y-8">
          <div className="grid grid-cols-2 xl:grid-cols-5 gap-4">
            {statCards.map(({ label, value, icon: Icon, color }) => (
              <Card key={label}>
                <CardContent className="flex flex-col gap-2 p-5">
                  <Icon className={`h-5 w-5 ${color}`} />
                  <p className="text-2xl font-bold">{value}</p>
                  <p className="text-xs text-muted-foreground leading-tight">{label}</p>
                </CardContent>
              </Card>
            ))}
          </div>

          <div>
            <h2 className="text-base font-semibold mb-4">Upcoming Appointments</h2>
            <div className="border border-border rounded-lg overflow-hidden">
              <table className="w-full text-sm">
                <thead className="bg-muted/50">
                  <tr>
                    <th className="text-left px-4 py-3 font-medium text-muted-foreground">Patient</th>
                    <th className="text-left px-4 py-3 font-medium text-muted-foreground">Date & Time</th>
                    <th className="text-left px-4 py-3 font-medium text-muted-foreground">Symptoms</th>
                    <th className="text-left px-4 py-3 font-medium text-muted-foreground">Priority</th>
                  </tr>
                </thead>
                <tbody>
                  {(stats?.upcomingAppointments ?? []).length === 0 ? (
                    <tr><td colSpan={4} className="text-center py-8 text-muted-foreground">No upcoming appointments</td></tr>
                  ) : (stats?.upcomingAppointments ?? []).map((apt) => (
                    <tr key={apt.id} className="border-t border-border hover:bg-muted/20">
                      <td className="px-4 py-3">
                        <div className="flex items-center gap-2">
                          {apt.isEmergency && <AlertTriangle className="h-3.5 w-3.5 text-destructive" />}
                          <span className="font-medium">{apt.patientName}</span>
                        </div>
                      </td>
                      <td className="px-4 py-3 text-muted-foreground">{apt.appointmentDate} {apt.appointmentTime}</td>
                      <td className="px-4 py-3 text-muted-foreground max-w-xs truncate">{apt.symptoms ?? "—"}</td>
                      <td className="px-4 py-3"><StatusBadge status={apt.isEmergency ? "rejected" : "approved"} /></td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}
    </PageLayout>
  );
}

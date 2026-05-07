import { useGetAdminStats, getGetAdminStatsQueryKey } from "@workspace/api-client-react";
import PageLayout from "@/components/layout/page-layout";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { StatusBadge } from "@/components/status-badge";
import { Stethoscope, Users, Calendar, DollarSign, Clock, CheckCircle } from "lucide-react";

export default function AdminDashboard() {
  const { data: stats, isLoading } = useGetAdminStats({ query: { queryKey: getGetAdminStatsQueryKey() } });

  const statCards = [
    { label: "Total Doctors", value: stats?.totalDoctors ?? 0, icon: Stethoscope, color: "text-blue-600" },
    { label: "Total Patients", value: stats?.totalPatients ?? 0, icon: Users, color: "text-teal-600" },
    { label: "Today's Appointments", value: stats?.todayAppointments ?? 0, icon: Calendar, color: "text-purple-600" },
    { label: "Total Revenue", value: stats ? `$${stats.totalRevenue.toFixed(2)}` : "$0.00", icon: DollarSign, color: "text-green-600" },
    { label: "Pending", value: stats?.pendingAppointments ?? 0, icon: Clock, color: "text-yellow-600" },
    { label: "Completed", value: stats?.completedAppointments ?? 0, icon: CheckCircle, color: "text-emerald-600" },
  ];

  return (
    <PageLayout title="Admin Dashboard" description="Overview of hospital activity">
      {isLoading ? (
        <div className="grid grid-cols-3 gap-4">
          {Array.from({ length: 6 }).map((_, i) => (
            <div key={i} className="h-28 rounded-lg bg-muted animate-pulse" />
          ))}
        </div>
      ) : (
        <div className="space-y-8">
          <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-3 gap-4">
            {statCards.map(({ label, value, icon: Icon, color }) => (
              <Card key={label}>
                <CardContent className="flex items-center gap-4 p-5">
                  <div className={`p-3 rounded-xl bg-muted ${color}`}>
                    <Icon className="h-5 w-5" />
                  </div>
                  <div>
                    <p className="text-2xl font-bold">{value}</p>
                    <p className="text-sm text-muted-foreground">{label}</p>
                  </div>
                </CardContent>
              </Card>
            ))}
          </div>

          <div>
            <h2 className="text-base font-semibold mb-4">Recent Appointments</h2>
            <div className="border border-border rounded-lg overflow-hidden">
              <table className="w-full text-sm">
                <thead className="bg-muted/50">
                  <tr>
                    <th className="text-left px-4 py-3 font-medium text-muted-foreground">Patient</th>
                    <th className="text-left px-4 py-3 font-medium text-muted-foreground">Doctor</th>
                    <th className="text-left px-4 py-3 font-medium text-muted-foreground">Date</th>
                    <th className="text-left px-4 py-3 font-medium text-muted-foreground">Status</th>
                    <th className="text-right px-4 py-3 font-medium text-muted-foreground">Fee</th>
                  </tr>
                </thead>
                <tbody>
                  {(stats?.recentAppointments ?? []).length === 0 ? (
                    <tr>
                      <td colSpan={5} className="text-center py-8 text-muted-foreground">No appointments yet</td>
                    </tr>
                  ) : (
                    (stats?.recentAppointments ?? []).map((apt) => (
                      <tr key={apt.id} className="border-t border-border hover:bg-muted/30 transition-colors">
                        <td className="px-4 py-3 font-medium">{apt.patientName}</td>
                        <td className="px-4 py-3 text-muted-foreground">{apt.doctorName}</td>
                        <td className="px-4 py-3 text-muted-foreground">{apt.appointmentDate} {apt.appointmentTime}</td>
                        <td className="px-4 py-3"><StatusBadge status={apt.status} /></td>
                        <td className="px-4 py-3 text-right font-medium">${Number(apt.consultationFee).toFixed(2)}</td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}
    </PageLayout>
  );
}

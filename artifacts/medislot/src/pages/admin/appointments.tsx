import { useState } from "react";
import { useListAppointments, getListAppointmentsQueryKey } from "@workspace/api-client-react";
import PageLayout from "@/components/layout/page-layout";
import { StatusBadge } from "@/components/status-badge";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { AlertTriangle } from "lucide-react";

const STATUSES = ["all", "pending", "approved", "rejected", "completed", "cancelled"];

export default function AdminAppointments() {
  const [status, setStatus] = useState("all");

  const { data: appointments = [], isLoading } = useListAppointments(
    { status: status === "all" ? undefined : status },
    { query: { queryKey: getListAppointmentsQueryKey({ status: status === "all" ? undefined : status }) } }
  );

  return (
    <PageLayout title="Appointments" description="All hospital appointments">
      <div className="space-y-4">
        <div className="max-w-xs">
          <Select value={status} onValueChange={setStatus}>
            <SelectTrigger><SelectValue placeholder="Filter by status" /></SelectTrigger>
            <SelectContent>
              {STATUSES.map(s => <SelectItem key={s} value={s}>{s === "all" ? "All Statuses" : s.charAt(0).toUpperCase() + s.slice(1)}</SelectItem>)}
            </SelectContent>
          </Select>
        </div>

        <div className="border border-border rounded-lg overflow-hidden">
          <table className="w-full text-sm">
            <thead className="bg-muted/50">
              <tr>
                <th className="text-left px-4 py-3 font-medium text-muted-foreground">Patient</th>
                <th className="text-left px-4 py-3 font-medium text-muted-foreground">Doctor</th>
                <th className="text-left px-4 py-3 font-medium text-muted-foreground">Date & Time</th>
                <th className="text-left px-4 py-3 font-medium text-muted-foreground">Status</th>
                <th className="text-right px-4 py-3 font-medium text-muted-foreground">Fee</th>
              </tr>
            </thead>
            <tbody>
              {isLoading ? (
                <tr><td colSpan={5} className="text-center py-8 text-muted-foreground">Loading...</td></tr>
              ) : appointments.length === 0 ? (
                <tr><td colSpan={5} className="text-center py-8 text-muted-foreground">No appointments</td></tr>
              ) : appointments.map((apt) => (
                <tr key={apt.id} className="border-t border-border hover:bg-muted/20 transition-colors">
                  <td className="px-4 py-3">
                    <div className="flex items-center gap-2">
                      {apt.isEmergency && <AlertTriangle className="h-3.5 w-3.5 text-destructive shrink-0" />}
                      <span className="font-medium">{apt.patientName}</span>
                    </div>
                  </td>
                  <td className="px-4 py-3">
                    <div>{apt.doctorName}</div>
                    <div className="text-xs text-muted-foreground">{apt.specialization}</div>
                  </td>
                  <td className="px-4 py-3 text-muted-foreground">{apt.appointmentDate}<br /><span className="text-xs">{apt.appointmentTime}</span></td>
                  <td className="px-4 py-3"><StatusBadge status={apt.status} /></td>
                  <td className="px-4 py-3 text-right font-medium">${Number(apt.consultationFee).toFixed(2)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </PageLayout>
  );
}
